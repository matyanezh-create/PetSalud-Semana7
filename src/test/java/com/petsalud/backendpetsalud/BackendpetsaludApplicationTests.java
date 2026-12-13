package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import static org.junit.jupiter.api.Assertions.*;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

class BackendpetsaludApplicationTests {
    @Test
    void contextLoads() {
        try (var app = new SpringApplicationBuilder(BackendpetsaludApplication.class)
                .profiles("demo").run("--server.port=0")) {
            assertTrue(app.isActive());
            assertEquals(2, app.getBean(UsuarioRepository.class).count());
        }
    }
}
