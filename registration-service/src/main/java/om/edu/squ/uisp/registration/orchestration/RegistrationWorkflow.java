package om.edu.squ.uisp.registration.orchestration;

import feign.FeignException;
import om.edu.squ.uisp.registration.client.CourseClient;
import om.edu.squ.uisp.registration.client.FinanceClient;
import om.edu.squ.uisp.registration.client.StudentClient;
import om.edu.squ.uisp.registration.dto.CourseDto;
import om.edu.squ.uisp.registration.dto.FinancialStatusDto;
import om.edu.squ.uisp.registration.dto.StudentDto;
import om.edu.squ.uisp.registration.model.Enrollment;
import om.edu.squ.uisp.registration.repository.EnrollmentRepository;
import om.edu.squ.uisp.registration.service.NotificationPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Orchestrates the course-registration business process across services
 * (Student -> Course -> Finance -> Registration -> Notification).
 * See docs/CONTRACTS.md section 4 for the sequence.
 */
@Service
public class RegistrationWorkflow {

    private static final Logger log = LoggerFactory.getLogger(RegistrationWorkflow.class);
    private static final Set<String> ELIGIBLE_STATUSES = Set.of("ACTIVE", "PROBATION");

    private final StudentClient studentClient;
    private final CourseClient courseClient;
    private final FinanceClient financeClient;
    private final EnrollmentRepository enrollments;
    private final NotificationPublisher notifications;

    public RegistrationWorkflow(StudentClient studentClient,
                                CourseClient courseClient,
                                FinanceClient financeClient,
                                EnrollmentRepository enrollments,
                                NotificationPublisher notifications) {
        this.studentClient = studentClient;
        this.courseClient = courseClient;
        this.financeClient = financeClient;
        this.enrollments = enrollments;
        this.notifications = notifications;
    }

    // ------------------------------------------------------------------ register

    public Enrollment register(String rawStudentId, String rawCourseCode, String rawSemester) {
        String studentId = normalize(rawStudentId);
        String courseCode = normalize(rawCourseCode);
        String semester = normalize(rawSemester);
        StudentDto student = null;

        try {
            // 1. Student Service: identity and academic status
            student = remote("student-service", FailureReason.STUDENT_NOT_FOUND,
                    "Student " + studentId + " does not exist",
                    () -> studentClient.getStudent(studentId));
            if (student.academicStatus() == null
                    || !ELIGIBLE_STATUSES.contains(student.academicStatus().toUpperCase())) {
                throw new RegistrationException(FailureReason.STUDENT_NOT_ELIGIBLE,
                        "Academic status " + student.academicStatus() + " does not allow registration");
            }

            // 2. Course Service: offered and prerequisites (seats are checked atomically in step 5)
            CourseDto course = remote("course-service", FailureReason.COURSE_NOT_FOUND,
                    "Course " + courseCode + " does not exist",
                    () -> courseClient.getCourse(courseCode));
            if (!Boolean.TRUE.equals(course.offered())) {
                throw new RegistrationException(FailureReason.COURSE_NOT_OFFERED,
                        "Course " + courseCode + " is not offered");
            }
            List<String> completed = student.completedCoursesOrEmpty();
            List<String> missing = course.prerequisitesOrEmpty().stream()
                    .filter(p -> !completed.contains(p))
                    .toList();
            if (!missing.isEmpty()) {
                throw new RegistrationException(FailureReason.PREREQUISITES_NOT_MET,
                        "Missing prerequisites: " + String.join(", ", missing));
            }

            // 3. Finance Service: no outstanding obligations
            FinancialStatusDto finance = remote("finance-service", FailureReason.SERVICE_UNAVAILABLE,
                    "No financial record for " + studentId,
                    () -> financeClient.getFinancialStatus(studentId));
            if (finance.blocksRegistration()) {
                throw new RegistrationException(FailureReason.FINANCIAL_HOLD,
                        "Outstanding balance or financial hold: " + finance.outstandingBalance());
            }

            // 4. Registration (local): not already enrolled
            Optional<Enrollment> existing =
                    enrollments.findByStudentIdAndCourseCodeAndSemester(studentId, courseCode, semester);
            if (existing.isPresent() && existing.get().isActive()) {
                throw new RegistrationException(FailureReason.ALREADY_ENROLLED,
                        "Already enrolled in " + courseCode + " for " + semester);
            }

            // 5. Course Service: take a seat (409 = full)
            reserveSeat(courseCode);

            // 6. Registration (local): persist; undo the seat if this fails (compensation)
            Enrollment saved;
            try {
                Enrollment enrollment = existing.orElseGet(() -> new Enrollment(studentId, courseCode, semester));
                enrollment.reEnroll();
                saved = enrollments.save(enrollment);
            } catch (RuntimeException e) {
                log.error("Saving enrollment failed, releasing reserved seat in {}", courseCode, e);
                releaseSeatQuietly(courseCode);
                throw new RegistrationException(FailureReason.SERVICE_UNAVAILABLE,
                        "Could not save the enrollment; the seat was released");
            }

            // 7. Notification Service: confirmation (best effort)
            notifications.publish("REGISTRATION_CONFIRMED", studentId, student.email(), Map.of(
                    "courseCode", courseCode,
                    "semester", semester,
                    "enrollmentId", String.valueOf(saved.getId())));
            return saved;

        } catch (RegistrationException e) {
            notifications.publish("REGISTRATION_REJECTED", studentId,
                    student == null ? null : student.email(), Map.of(
                            "courseCode", courseCode,
                            "semester", semester,
                            "reason", e.getReason().name()));
            throw e;
        }
    }

    // ------------------------------------------------------------------ drop

    public Enrollment drop(String rawStudentId, String rawCourseCode, String rawSemester) {
        String studentId = normalize(rawStudentId);
        String courseCode = normalize(rawCourseCode);
        String semester = normalize(rawSemester);

        Enrollment enrollment = enrollments
                .findByStudentIdAndCourseCodeAndSemester(studentId, courseCode, semester)
                .filter(Enrollment::isActive)
                .orElseThrow(() -> new RegistrationException(FailureReason.NOT_ENROLLED,
                        "Not enrolled in " + courseCode + " for " + semester));

        enrollment.drop();
        Enrollment saved = enrollments.save(enrollment);
        releaseSeatQuietly(courseCode);

        notifications.publish("COURSE_DROPPED", studentId, null, Map.of(
                "courseCode", courseCode,
                "semester", semester,
                "enrollmentId", String.valueOf(saved.getId())));
        return saved;
    }

    // ------------------------------------------------------------------ queries

    public List<Enrollment> enrollmentsOf(String rawStudentId, String rawSemester) {
        String studentId = normalize(rawStudentId);
        if (rawSemester == null || rawSemester.isBlank()) {
            return enrollments.findByStudentIdOrderByEnrolledAtDesc(studentId);
        }
        return enrollments.findByStudentIdAndSemesterOrderByEnrolledAtDesc(studentId, normalize(rawSemester));
    }

    // ------------------------------------------------------------------ helpers

    private void reserveSeat(String courseCode) {
        try {
            courseClient.reserveSeat(courseCode);
        } catch (FeignException.Conflict e) {
            throw new RegistrationException(FailureReason.NO_SEATS_AVAILABLE,
                    "No seats left in " + courseCode);
        } catch (RuntimeException e) {
            throw unavailable("course-service", e);
        }
    }

    private void releaseSeatQuietly(String courseCode) {
        try {
            courseClient.releaseSeat(courseCode);
        } catch (RuntimeException e) {
            // Seat count is now off by one; logged so it can be reconciled manually.
            log.error("COMPENSATION FAILED: could not release seat in {}: {}", courseCode, e.getMessage());
        }
    }

    /** Calls another service, turning 404 into {@code notFound} and any other failure into SERVICE_UNAVAILABLE. */
    private <T> T remote(String service, FailureReason notFound, String notFoundMessage, Supplier<T> call) {
        T result;
        try {
            result = call.get();
        } catch (FeignException.NotFound e) {
            throw new RegistrationException(notFound, notFoundMessage);
        } catch (RuntimeException e) {
            throw unavailable(service, e);
        }
        if (result == null) {
            throw new RegistrationException(notFound, notFoundMessage);
        }
        return result;
    }

    private RegistrationException unavailable(String service, RuntimeException cause) {
        log.warn("{} call failed: {}", service, cause.getMessage());
        return new RegistrationException(FailureReason.SERVICE_UNAVAILABLE,
                service + " is unavailable, please try again later");
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("studentId, courseCode and semester are required");
        }
        return value.trim().toUpperCase();
    }
}
