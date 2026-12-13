package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.context.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.security.*;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;

@RestController
@OpenAPIDefinition(info=@Info(title="PetSalud", version="1.0.0",
    description="Agenda clínica y registro de mascotas. Use Authorize con HTTP Basic. Para escritura obtenga la cookie y el token de GET /csrf y envíe X-XSRF-TOKEN."),
    security=@SecurityRequirement(name="basicAuth"))
@SecurityScheme(name="basicAuth", type=SecuritySchemeType.HTTP, scheme="basic")
public class Contrato {
    @GetMapping("/csrf")
    public CsrfToken token(CsrfToken token) { return token; }

    @Bean @Profile("demo")
    org.springframework.boot.CommandLineRunner datos(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            for (Rol rol : new Rol[]{Rol.CLIENTE, Rol.VETERINARIO}) {
                repo.save(Usuario.builder().email(rol.name().toLowerCase(java.util.Locale.ROOT)+"@demo.test")
                    .password(encoder.encode("Demo-7")).rol(rol).build());
            }
        };
    }
}
