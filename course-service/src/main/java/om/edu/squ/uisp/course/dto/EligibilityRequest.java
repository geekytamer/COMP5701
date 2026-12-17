package om.edu.squ.uisp.course.dto;

import java.util.List;

public record EligibilityRequest(String studentId, List<String> completedCourses) {
    public List<String> completedCoursesOrEmpty() {
        return completedCourses == null ? List.of() : completedCourses;
    }
}
