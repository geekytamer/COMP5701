package om.edu.squ.uisp.registration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Mirror of Finance Service's GET /api/finance/accounts/{id}/obligations. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FinancialStatusDto(
        String studentId,
        BigDecimal outstandingBalance,
        Boolean hasOutstandingObligations) {

    public boolean blocksRegistration() {
        boolean hold = Boolean.TRUE.equals(hasOutstandingObligations);
        boolean owes = outstandingBalance != null && outstandingBalance.signum() > 0;
        return hold || owes;
    }
}
