package om.edu.squ.uisp.registration.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "enrollments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"studentId", "courseCode", "semester"}))
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentId;

    @Column(nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private String semester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status;

    @Column(nullable = false)
    private Instant enrolledAt;

    private Instant droppedAt;

    protected Enrollment() {
        // for JPA
    }

    public Enrollment(String studentId, String courseCode, String semester) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.semester = semester;
        this.status = EnrollmentStatus.ENROLLED;
        this.enrolledAt = Instant.now();
    }

    /** Re-activates a previously dropped enrollment for the same course and semester. */
    public void reEnroll() {
        this.status = EnrollmentStatus.ENROLLED;
        this.enrolledAt = Instant.now();
        this.droppedAt = null;
    }

    public void drop() {
        this.status = EnrollmentStatus.DROPPED;
        this.droppedAt = Instant.now();
    }

    public boolean isActive() {
        return status == EnrollmentStatus.ENROLLED;
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getCourseCode() { return courseCode; }
    public String getSemester() { return semester; }
    public EnrollmentStatus getStatus() { return status; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Instant getDroppedAt() { return droppedAt; }
}
