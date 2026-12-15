package com.fasilkom.pengumpulmbkm;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class PengumpulMbkmApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void main_delegatesToSpringApplication() {
        String[] args = {"--server.port=0"};
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            PengumpulMbkmApplication.main(args);
            spring.verify(() -> SpringApplication.run(PengumpulMbkmApplication.class, args));
        }
    }
}
