package org.example.commonwealth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.demo.enabled=false") // bez przykładowego osiedla w bazie
class CommonwealthApplicationTests {

    @Test
    void contextLoads() {
    }

}
