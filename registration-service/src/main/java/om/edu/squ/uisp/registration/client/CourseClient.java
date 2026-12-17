package om.edu.squ.uisp.registration.client;

import om.edu.squ.uisp.registration.dto.CourseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/api/courses/{courseCode}")
    CourseDto getCourse(@PathVariable("courseCode") String courseCode);

    /** 409 Conflict when no seats are left. */
    @PostMapping("/api/courses/{courseCode}/seats/reserve")
    CourseDto reserveSeat(@PathVariable("courseCode") String courseCode);

    @PostMapping("/api/courses/{courseCode}/seats/release")
    CourseDto releaseSeat(@PathVariable("courseCode") String courseCode);
}
