package om.edu.squ.uisp.student.model;

import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    private String fullName;
    private String email;
    private String program;
    private String academicStatus;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> completedCourses = new ArrayList<>();
}
