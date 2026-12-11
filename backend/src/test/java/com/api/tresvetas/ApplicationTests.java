package com.api.tresvetas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(properties = "spring.jmx.enabled=true")
@DirtiesContext
class ApplicationTests {

    @Test
    void contextLoads() {
    }

}