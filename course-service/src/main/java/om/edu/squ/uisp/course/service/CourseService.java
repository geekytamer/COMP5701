package om.edu.squ.uisp.course.service;

import om.edu.squ.uisp.course.dto.CourseRequest;
import om.edu.squ.uisp.course.dto.CourseResponse;
import om.edu.squ.uisp.course.dto.EligibilityResponse;
import om.edu.squ.uisp.course.model.Course;
import om.edu.squ.uisp.course.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllByOrderByCourseCodeAsc().stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByDepartment(String department) {
        return courseRepository.findByDepartmentIgnoreCaseOrderByCourseCodeAsc(department).stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseByCode(String courseCode) {
        return CourseResponse.from(findCourse(courseCode));
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        String code = normalizeRequired(request.courseCode(), "courseCode");
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new CourseConflictException("Course already exists: " + code);
        }

        int capacity = request.capacity();
        int enrolled = request.enrolledCount() == null ? 0 : request.enrolledCount();
        if (enrolled > capacity) {
            throw new IllegalArgumentException("enrolledCount cannot exceed capacity");
        }

        Course course = new Course(
                code,
                request.title().trim(),
                request.department().trim(),
                request.credits(),
                capacity,
                enrolled,
                request.prerequisites()
        );
        course.setActive(request.offered() == null || request.offered());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse updateCourse(String pathCourseCode, CourseRequest request) {
        String code = normalizeRequired(pathCourseCode, "courseCode");
        if (request.courseCode() != null && !request.courseCode().isBlank()
                && !code.equals(normalizeCode(request.courseCode()))) {
            throw new IllegalArgumentException("courseCode in the request body must match the URL");
        }

        Course existing = findCourse(code);
        if (request.capacity() < existing.getEnrolledCount()) {
            throw new CourseConflictException(
                    "capacity cannot be lower than the current enrolledCount (" + existing.getEnrolledCount() + ")");
        }

        existing.setTitle(request.title().trim());
        existing.setDepartment(request.department().trim());
        existing.setCredits(request.credits());
        existing.setMaxCapacity(request.capacity());
        existing.setActive(request.offered() == null || request.offered());
        existing.setPrerequisites(request.prerequisites());
        return CourseResponse.from(courseRepository.save(existing));
    }

    @Transactional
    public void deleteCourse(String courseCode) {
        courseRepository.delete(findCourse(courseCode));
    }

    /**
     * This operation is backed by a single conditional UPDATE statement.
     * The database, not application-side read/modify/write logic, decides
     * which concurrent caller gets the final seat.
     */
    @Transactional
    public CourseResponse reserveSeat(String courseCode) {
        String code = normalizeRequired(courseCode, "courseCode");
        int updated = courseRepository.reserveSeatIfAvailable(code);
        if (updated == 0) {
            Course course = findCourse(code);
            if (!course.isActive()) {
                throw new CourseConflictException("Cannot reserve a seat: course " + code + " is not offered");
            }
            throw new CourseConflictException("No seats available in course " + code);
        }
        return CourseResponse.from(findCourse(code));
    }

    /** Idempotently releases at most one occupied seat. */
    @Transactional
    public CourseResponse releaseSeat(String courseCode) {
        String code = normalizeRequired(courseCode, "courseCode");
        courseRepository.releaseSeatIfEnrolled(code);
        return CourseResponse.from(findCourse(code));
    }

    @Transactional(readOnly = true)
    public EligibilityResponse checkEligibility(String courseCode, List<String> completedCourses) {
        String code = normalizeRequired(courseCode, "courseCode");
        Course course = courseRepository.findByCourseCodeIgnoreCase(code).orElse(null);
        if (course == null) {
            return new EligibilityResponse(false, code, 0, List.of(),
                    "Course " + code + " does not exist.");
        }
        if (!course.isActive()) {
            return new EligibilityResponse(false, course.getCourseCode(), course.getRemainingSeats(), List.of(),
                    "Course " + course.getCourseCode() + " is not currently offered.");
        }
        if (course.getRemainingSeats() <= 0) {
            return new EligibilityResponse(false, course.getCourseCode(), 0, List.of(),
                    "Course " + course.getCourseCode() + " has no remaining seats.");
        }

        Set<String> completed = (completedCourses == null ? List.<String>of() : completedCourses).stream()
                .filter(value -> value != null && !value.isBlank())
                .map(CourseService::normalizeCode)
                .collect(Collectors.toSet());

        List<String> missing = course.getPrerequisites().stream()
                .filter(prerequisite -> !completed.contains(prerequisite))
                .toList();

        if (!missing.isEmpty()) {
            return new EligibilityResponse(false, course.getCourseCode(), course.getRemainingSeats(), missing,
                    "Missing required prerequisites: " + String.join(", ", missing));
        }

        return new EligibilityResponse(true, course.getCourseCode(), course.getRemainingSeats(), List.of(),
                "Course is available and all prerequisites are satisfied.");
    }

    private Course findCourse(String courseCode) {
        String code = normalizeRequired(courseCode, "courseCode");
        return courseRepository.findByCourseCodeIgnoreCase(code)
                .orElseThrow(() -> new CourseNotFoundException(code));
    }

    private static String normalizeRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return normalizeCode(value);
    }

    private static String normalizeCode(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
