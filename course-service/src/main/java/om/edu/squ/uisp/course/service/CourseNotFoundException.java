package om.edu.squ.uisp.course.service;

public class CourseNotFoundException extends RuntimeException {
    public CourseNotFoundException(String courseCode) {
        super("Course not found: " + courseCode);
    }
}
