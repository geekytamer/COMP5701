package om.edu.squ.uisp.registration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Mirror of Student Service's GET /api/students/{id} (see docs/CONTRACTS.md). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record StudentDto(
        String studentId,
        String fullName,
        String email,
        String academicStatus,
        List<String> completedCourses) {

    public List<String> completedCoursesOrEmpty() {
        return completedCourses == null ? List.of() : completedCourses;
    }
}
