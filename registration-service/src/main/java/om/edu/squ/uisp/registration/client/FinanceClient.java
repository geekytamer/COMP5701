package om.edu.squ.uisp.registration.client;

import om.edu.squ.uisp.registration.dto.FinancialStatusDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "finance-service")
public interface FinanceClient {

    @GetMapping("/api/finance/accounts/{studentId}/obligations")
    FinancialStatusDto getFinancialStatus(@PathVariable("studentId") String studentId);
}
