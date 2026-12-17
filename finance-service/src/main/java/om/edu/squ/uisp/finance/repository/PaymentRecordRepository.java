package om.edu.squ.uisp.finance.repository;

import om.edu.squ.uisp.finance.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    List<PaymentRecord> findByStudentId(Long studentId);
}