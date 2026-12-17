package om.edu.squ.uisp.finance.controller;

import om.edu.squ.uisp.finance.service.FinanceService;
import om.edu.squ.uisp.finance.model.PaymentRecord;
import om.edu.squ.uisp.finance.model.TuitionAccount;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @GetMapping("/accounts")
    public List<TuitionAccount> getAllAccounts() {
        return financeService.getAllAccounts();
    }

    @GetMapping("/accounts/{studentId}")
    public TuitionAccount getAccount(@PathVariable Long studentId) {
        return financeService.getAccountByStudentId(studentId);
    }

    @PostMapping("/accounts")
    public ResponseEntity<TuitionAccount> createAccount(@RequestBody TuitionAccount account) {
        TuitionAccount created = financeService.createAccount(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/accounts/{studentId}/tuition")
    public TuitionAccount updateTuition(@PathVariable Long studentId, @RequestBody Map<String, Double> body) {
        Double totalTuition = body.get("totalTuition");
        if (totalTuition == null) {
            throw new IllegalArgumentException("totalTuition is required.");
        }
        return financeService.updateTuition(studentId, totalTuition);
    }

    @GetMapping("/accounts/{studentId}/obligations")
    public Map<String, Object> checkObligation(@PathVariable Long studentId) {
        return financeService.checkObligation(studentId);
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentRecord> recordPayment(@RequestBody PaymentRecord payment) {
        PaymentRecord saved = financeService.recordPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/payments")
    public List<PaymentRecord> getPayments(@RequestParam Long studentId) {
        return financeService.getPaymentsByStudentId(studentId);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<?> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "title", "Resource not found",
                "status", 404,
                "detail", ex.getMessage()
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of(
                "title", "Validation failed",
                "status", 422,
                "detail", ex.getMessage()
        ));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "title", "Conflict",
                "status", 409,
                "detail", ex.getMessage()
        ));
    }
}