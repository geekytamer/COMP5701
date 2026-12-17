package om.edu.squ.uisp.finance.repository;

import om.edu.squ.uisp.finance.model.TuitionAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TuitionAccountRepository extends JpaRepository<TuitionAccount, Long> {
    Optional<TuitionAccount> findByStudentId(Long studentId);
    List<TuitionAccount> findByOutstandingBalanceGreaterThan(double balance);
}
