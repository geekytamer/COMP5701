package om.edu.squ.uisp.course;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "eureka.client.enabled=false")
class CourseServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
