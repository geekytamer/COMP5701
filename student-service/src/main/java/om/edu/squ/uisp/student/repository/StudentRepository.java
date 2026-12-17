package om.edu.squ.uisp.student.repository;

import om.edu.squ.uisp.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student, Long> {
}
