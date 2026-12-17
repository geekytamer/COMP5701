package om.edu.squ.uisp.course;

import om.edu.squ.uisp.course.model.Course;
import om.edu.squ.uisp.course.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }

    /**
     * Insert the sample catalogue only when individual records are missing.
     * Existing course records and seat counts are never overwritten on restart.
     */
    @Bean
    CommandLineRunner seedCourses(CourseRepository repository) {
        return args -> {
            seedIfMissing(repository, new Course(
                    "COMP2101", "Introduction to Computer Science", "CS", 3, 40, 25, List.of()));
            seedIfMissing(repository, new Course(
                    "COMP3501", "Database Systems", "CS", 3, 35, 30, List.of("COMP2101")));
            seedIfMissing(repository, new Course(
                    "COMP5701", "Web Services and SOA", "CS", 3, 30, 29,
                    List.of("COMP2101", "COMP3501")));
            seedIfMissing(repository, new Course(
                    "COMP4900", "Full Seminar Course", "CS", 3, 2, 2, List.of("COMP2101")));
        };
    }

    private static void seedIfMissing(CourseRepository repository, Course course) {
        if (!repository.existsByCourseCodeIgnoreCase(course.getCourseCode())) {
            repository.save(course);
        }
    }
}
