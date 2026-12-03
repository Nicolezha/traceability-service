package com.pragma.powerup;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "jwt.secret=test-secret-key-with-at-least-32-bytes-length")
class PowerUpApplicationTests {

    @Test
    void contextLoads() {
    }

}
