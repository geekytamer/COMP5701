package om.edu.squ.uisp.course.repository;

import om.edu.squ.uisp.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCourseCodeIgnoreCase(String courseCode);

    boolean existsByCourseCodeIgnoreCase(String courseCode);

    List<Course> findAllByOrderByCourseCodeAsc();

    List<Course> findByDepartmentIgnoreCaseOrderByCourseCodeAsc(String department);

    /**
     * Atomically reserves one seat. The condition is evaluated by the database
     * as part of the update, so concurrent requests cannot overbook the course.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Course c set c.enrolledCount = c.enrolledCount + 1 " +
            "where upper(c.courseCode) = upper(:courseCode) " +
            "and c.active = true and c.enrolledCount < c.maxCapacity")
    int reserveSeatIfAvailable(@Param("courseCode") String courseCode);

    /** Atomically releases one seat without allowing the count to become negative. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Course c set c.enrolledCount = c.enrolledCount - 1 " +
            "where upper(c.courseCode) = upper(:courseCode) and c.enrolledCount > 0")
    int releaseSeatIfEnrolled(@Param("courseCode") String courseCode);
}
