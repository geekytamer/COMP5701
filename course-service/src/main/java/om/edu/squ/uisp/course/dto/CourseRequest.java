package om.edu.squ.uisp.course.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Request DTO for administrative course creation and updates. */
public record CourseRequest(
        @Size(max = 32) String courseCode,
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 80) String department,
        @NotNull @Min(1) Integer credits,
        @JsonAlias("maxCapacity") @NotNull @Min(1) Integer capacity,
        @Min(0) Integer enrolledCount,
        @JsonAlias("active") Boolean offered,
        List<@Size(max = 32) String> prerequisites
) {
}
