package om.edu.squ.uisp.registration.repository;

import om.edu.squ.uisp.registration.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentIdAndCourseCodeAndSemester(String studentId, String courseCode, String semester);

    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(String studentId);

    List<Enrollment> findByStudentIdAndSemesterOrderByEnrolledAtDesc(String studentId, String semester);
}
