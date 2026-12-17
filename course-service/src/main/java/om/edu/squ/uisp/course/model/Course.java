package om.edu.squ.uisp.course.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 32)
    private String courseCode;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(nullable = false)
    private int credits;

    @Column(name = "max_capacity", nullable = false)
    private int maxCapacity;

    @Column(name = "enrolled_count", nullable = false)
    private int enrolledCount;

    @Column(nullable = false)
    private boolean active = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "course_prerequisites",
            joinColumns = @JoinColumn(name = "course_id")
    )
    @Column(name = "prerequisite_code", nullable = false, length = 32)
    private List<String> prerequisites = new ArrayList<>();

    public Course(String courseCode,
                  String title,
                  String department,
                  int credits,
                  int maxCapacity,
                  int enrolledCount,
                  List<String> prerequisites) {
        this.courseCode = normalizeCode(courseCode);
        this.title = title;
        this.department = department;
        this.credits = credits;
        this.maxCapacity = maxCapacity;
        this.enrolledCount = enrolledCount;
        this.prerequisites = normalizePrerequisites(prerequisites);
        this.active = true;
    }

    /** Calculates the number of seats that can still be reserved. */
    public int getRemainingSeats() {
        return Math.max(0, maxCapacity - enrolledCount);
    }


    @PrePersist
    @PreUpdate
    private void normalizeBeforeSave() {
        this.courseCode = normalizeCode(this.courseCode);
        this.prerequisites = normalizePrerequisites(this.prerequisites);
    }

    private static String normalizeCode(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private static List<String> normalizePrerequisites(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .map(String::toUpperCase)
                .distinct()
                .toList());
    }
}
