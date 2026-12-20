package om.edu.squ.uisp.registration.client;

import feign.auth.BasicAuthRequestInterceptor;
import om.edu.squ.uisp.registration.dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** REST client; "student-service" is resolved through the Eureka registry. */
@FeignClient(name = "student-service", configuration = StudentClient.StudentAuth.class)
public interface StudentClient {

    @GetMapping("/api/students/{studentId}")
    StudentDto getStudent(@PathVariable("studentId") String studentId);

    // Send the existing read-only registration credentials to Student Service.
    // This configuration is specific to this Feign client.
    class StudentAuth {
        @Bean
        public BasicAuthRequestInterceptor studentAuthentication() {
            return new BasicAuthRequestInterceptor("registration", "demo1234");
        }
    }
}
