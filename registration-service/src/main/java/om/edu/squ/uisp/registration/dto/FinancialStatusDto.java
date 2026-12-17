package om.edu.squ.uisp.registration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Mirror of Finance Service's GET /api/finance/students/{id}/status (see docs/CONTRACTS.md). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FinancialStatusDto(
        String studentId,
        BigDecimal outstandingBalance,
        Boolean financialHold) {

    public boolean blocksRegistration() {
        boolean hold = Boolean.TRUE.equals(financialHold);
        boolean owes = outstandingBalance != null && outstandingBalance.signum() > 0;
        return hold || owes;
    }
}
