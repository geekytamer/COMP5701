package om.edu.squ.uisp.course.dto;

import om.edu.squ.uisp.course.model.Course;

import java.util.List;

/** Public course representation. Field names are part of docs/CONTRACTS.md. */
public record CourseResponse(
        String courseCode,
        String title,
        String department,
        Integer credits,
        Integer capacity,
        Integer availableSeats,
        Boolean offered,
        List<String> prerequisites
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getCourseCode(),
                course.getTitle(),
                course.getDepartment(),
                course.getCredits(),
                course.getMaxCapacity(),
                course.getRemainingSeats(),
                course.isActive(),
                course.getPrerequisites()
        );
    }
}
