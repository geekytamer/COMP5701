package om.edu.squ.uisp.registration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Mirror of Course Service's GET /api/courses/{code} (see docs/CONTRACTS.md). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CourseDto(
        String courseCode,
        String title,
        Integer credits,
        Integer capacity,
        Integer availableSeats,
        Boolean offered,
        List<String> prerequisites) {

    public List<String> prerequisitesOrEmpty() {
        return prerequisites == null ? List.of() : prerequisites;
    }
}
