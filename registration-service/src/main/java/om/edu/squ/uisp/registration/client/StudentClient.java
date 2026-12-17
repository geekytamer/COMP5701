package om.edu.squ.uisp.registration.client;

import om.edu.squ.uisp.registration.dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** REST client; "student-service" is resolved through the Eureka registry. */
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/api/students/{studentId}")
    StudentDto getStudent(@PathVariable("studentId") String studentId);
}
