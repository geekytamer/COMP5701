package om.edu.squ.uisp.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "eureka.client.register-with-eureka=false")
class RegistryServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
