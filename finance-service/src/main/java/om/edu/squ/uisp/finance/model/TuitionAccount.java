package om.edu.squ.uisp.finance.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tuition_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TuitionAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long studentId;

    @Column(nullable = false)
    private double totalTuition;

    @Column(nullable = false)
    private double amountPaid;

    @Column(nullable = false)
    private double outstandingBalance;
}