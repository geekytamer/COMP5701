package om.edu.squ.uisp.course.dto;

import java.util.List;

public record EligibilityResponse(
        boolean eligible,
        String courseCode,
        int remainingSeats,
        List<String> missingPrerequisites,
        String message
) {
    public EligibilityResponse {
        missingPrerequisites = missingPrerequisites == null ? List.of() : List.copyOf(missingPrerequisites);
    }
}
