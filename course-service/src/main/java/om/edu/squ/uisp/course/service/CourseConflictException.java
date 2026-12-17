package om.edu.squ.uisp.course.service;

public class CourseConflictException extends RuntimeException {
    public CourseConflictException(String message) {
        super(message);
    }
}
