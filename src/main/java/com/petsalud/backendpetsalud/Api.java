package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.springframework.context.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import java.time.*;
import java.util.*;

@OpenAPIDefinition(info=@Info(title="PetSalud | API veterinaria", version="1.0.0",
    description="Autenticación HTTP Basic. Para escribir, consulta GET /api/csrf y conserva la cookie XSRF-TOKEN. Envía su valor en X-XSRF-TOKEN. Los recursos incluyen enlaces HAL."))
@SecurityScheme(name="basic",type=SecuritySchemeType.HTTP,scheme="basic")
@RestController
public class Api {
    record Token(String token) {}

    @GetMapping("/api/csrf")
    @Operation(summary="Obtener token CSRF", tags="Seguridad")
    @ApiResponses(@ApiResponse(responseCode="200",description="Token asociado a la cookie"))
    public Token csrf(@Parameter(hidden = true) CsrfToken token) { return new Token(token.getToken()); }

    @Bean
    org.springdoc.core.customizers.OpenApiCustomizer seguridad() {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        Map ejemplos, entradas;
        try {
            ejemplos = mapper.readValue(getClass().getResourceAsStream("/ejemplos.json"), Map.class);
            entradas = mapper.readValue(getClass().getResourceAsStream("/entradas.json"), Map.class);
        } catch (java.io.IOException ex) { throw new IllegalStateException(ex); }
        return api -> {
            var schemas = api.getComponents().getSchemas();
            schemas.get("Links").setAdditionalProperties(new io.swagger.v3.oas.models.media.ComposedSchema()
                .addOneOfItem(new io.swagger.v3.oas.models.media.Schema<>().$ref("#/components/schemas/Link"))
                .addOneOfItem(new io.swagger.v3.oas.models.media.ArraySchema().items(new io.swagger.v3.oas.models.media.Schema<>().$ref("#/components/schemas/Link"))));
            api.getPaths().forEach((ruta, item) -> item.readOperations().forEach(op -> {
            if (!ruta.endsWith("/registro") && !ruta.endsWith("/csrf"))
                op.addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("basic"));
            String grupo = ruta.split("/")[2];
            if (op.getRequestBody() != null)
                op.getRequestBody().getContent().get("application/json").setExample(entradas.get(grupo));
            op.getResponses().forEach((codigo, respuesta) -> {
                var contenido = respuesta.getContent();
                if (contenido == null || !contenido.containsKey("*/*")) return;
                var tipo = contenido.remove("*/*");
                boolean token = ruta.endsWith("/csrf");
                contenido.put(token ? "application/json" : "application/hal+json", tipo);
                if (!token) tipo.setExample(ejemplos.get(item.getGet() == op ? ruta : "/api/" + grupo + "/{id}"));
            });
        }));
        };
    }

    @Bean
    @Profile("demo")
    CommandLineRunner ejemplos(UsuarioRepository usuarios, MascotaRepository mascotas, ProductoRepository productos,
            CitaRepository citas, ExpedienteMedicoRepository expedientes, VentaRepository ventas,
            RecompensaRepository premios, NotificacionRepository avisos, PasswordEncoder encoder) {
        return args -> {
            String clave = encoder.encode("Demo-2026!");
            var cliente = usuarios.save(Usuario.builder().nombre("Ana").email("ana@example.test").password(clave).rol(Rol.CLIENTE).build());
            var vet = usuarios.save(Usuario.builder().nombre("Luis").email("vet@example.test").password(clave).rol(Rol.VETERINARIO).build());
            var luna = mascotas.save(Mascota.builder().nombre("Luna").especie("Canina").propietario(cliente).build());
            var fecha = LocalDateTime.of(2027,3,10,9,30);
            citas.save(Cita.builder().mascota(luna).veterinario(vet).fechaHora(fecha).estado("Completada").motivo("Control").build());
            expedientes.save(ExpedienteMedico.builder().mascota(luna).veterinario(vet).fecha(fecha).diagnostico("Otitis").tratamiento("Control en siete días").descripcion("Revisión de Luna").build());
            var prod = productos.save(Producto.builder().nombre("Champú").precio(new java.math.BigDecimal("5990")).categoria("Higiene").stock(6).build());
            ventas.save(Venta.builder().usuario(cliente).productos(List.of(prod)).total(prod.getPrecio()).fecha(fecha).build());
            premios.save(Recompensa.builder().usuario(cliente).puntos(60).descripcion("Compra").fecha(fecha).build());
            avisos.save(Notificacion.builder().usuario(cliente).mensaje("Control de Luna").leida(false).fecha(fecha).tipo("Recordatorio").build());
        };
    }
}

@RestControllerAdvice
class Errores {
    @ExceptionHandler({IllegalArgumentException.class, java.time.format.DateTimeParseException.class})
    org.springframework.http.ResponseEntity<Void> invalido(Exception e) {
        String msg = String.valueOf(e.getMessage());
        int code = msg.contains("no encontr") || msg.contains("no fueron") ? 404 : msg.contains("ya ") || msg.contains("stock") ? 409 : 400;
        return org.springframework.http.ResponseEntity.status(code).build();
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    void conflicto() {}
}

