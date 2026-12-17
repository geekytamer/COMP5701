package om.edu.squ.uisp.finance.service;

import om.edu.squ.uisp.finance.model.PaymentRecord;
import om.edu.squ.uisp.finance.model.TuitionAccount;
import om.edu.squ.uisp.finance.repository.PaymentRecordRepository;
import om.edu.squ.uisp.finance.repository.TuitionAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class FinanceService {

    private final TuitionAccountRepository accountRepo;
    private final PaymentRecordRepository paymentRepo;

    public FinanceService(TuitionAccountRepository accountRepo, PaymentRecordRepository paymentRepo) {
        this.accountRepo = accountRepo;
        this.paymentRepo = paymentRepo;
    }

    public List<TuitionAccount> getAllAccounts() {
        return accountRepo.findAll();
    }

    public TuitionAccount getAccountByStudentId(Long studentId) {
        return accountRepo.findByStudentId(studentId)
                .orElseThrow(() -> new NoSuchElementException("Tuition account not found for student ID: " + studentId));
    }

    @Transactional
    public TuitionAccount createAccount(TuitionAccount account) {
        if (account.getStudentId() == null || account.getTotalTuition() < 0) {
            throw new IllegalArgumentException("Valid studentId and non-negative totalTuition are required.");
        }
        if (accountRepo.findByStudentId(account.getStudentId()).isPresent()) {
            throw new IllegalStateException("Tuition account already exists for student ID: " + account.getStudentId());
        }
        double paid = Math.max(0.0, account.getAmountPaid());
        account.setAmountPaid(paid);
        account.setOutstandingBalance(Math.max(0.0, account.getTotalTuition() - paid));
        return accountRepo.save(account);
    }

    @Transactional
    public TuitionAccount updateTuition(Long studentId, double totalTuition) {
        if (totalTuition < 0) {
            throw new IllegalArgumentException("totalTuition cannot be negative.");
        }
        TuitionAccount account = getAccountByStudentId(studentId);
        account.setTotalTuition(totalTuition);
        account.setOutstandingBalance(Math.max(0.0, totalTuition - account.getAmountPaid()));
        return accountRepo.save(account);
    }

    public Map<String, Object> checkObligation(Long studentId) {
        TuitionAccount account = getAccountByStudentId(studentId);
        boolean hasOutstandingObligations = account.getOutstandingBalance() > 0.0;
        return Map.of(
                "studentId", studentId,
                "hasOutstandingObligations", hasOutstandingObligations,
                "outstandingBalance", account.getOutstandingBalance()
        );
    }

    @Transactional
    public PaymentRecord recordPayment(PaymentRecord payment) {
        if (payment.getStudentId() == null || payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Valid studentId and positive payment amount are required.");
        }
        TuitionAccount account = getAccountByStudentId(payment.getStudentId());

        double newPaid = account.getAmountPaid() + payment.getAmount();
        double newBalance = Math.max(0.0, account.getTotalTuition() - newPaid);
        account.setAmountPaid(newPaid);
        account.setOutstandingBalance(newBalance);
        accountRepo.save(account);

        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDate.now());
        }
        if (payment.getPaymentMethod() == null || payment.getPaymentMethod().isBlank()) {
            payment.setPaymentMethod("ONLINE");
        }
        payment.setStatus("COMPLETED");
        return paymentRepo.save(payment);
    }

    public List<PaymentRecord> getPaymentsByStudentId(Long studentId) {
        getAccountByStudentId(studentId);
        return paymentRepo.findByStudentId(studentId);
    }
}
