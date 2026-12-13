package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


import org.springframework.hateoas.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.petsalud.backendpetsalud.Enlaces.*;

@Tag(name = "Mascotas")
@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary = "Registrar mascota", description = "", operationId = "registrarMascota")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(@Parameter(example = "1") @PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.status(201).body(modelo(nuevaMascota));
    }

    @Operation(summary = "Obtener mascota por ID", description = "Incluye enlaces de navegación HAL.", operationId = "obtenerMascotaPorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@Parameter(example = "1") @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(x -> ResponseEntity.ok(modelo(x)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar mascota", description = "Incluye enlaces de navegación HAL.", operationId = "actualizarMascota")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(@Parameter(example = "1") @PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(modelo(mascotaActualizada));
    }

    @Operation(summary = "Eliminar mascota", description = "", operationId = "eliminarMascota")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(@Parameter(example = "1") @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar mascotas por propietario", description = "Colección HAL con enlaces por elemento.", operationId = "listarMascotasPorPropietario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(@Parameter(example = "1") @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(lista(mascotas, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar mascotas", description = "Colección HAL con enlaces por elemento.", operationId = "listarMascotas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotas() {
        List<Mascota> datos = mascotaService.listarTodos();
        return ResponseEntity.ok(lista(datos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }
}

