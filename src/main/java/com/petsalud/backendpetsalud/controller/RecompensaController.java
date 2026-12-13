package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


import org.springframework.hateoas.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.petsalud.backendpetsalud.Enlaces.*;

@Tag(name = "Recompensas")
@RestController
@RequestMapping("/api/recompensas")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Operation(summary = "Agregar recompensa", description = "", operationId = "agregarRecompensa")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(@Parameter(example = "1") @PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.status(201).body(modelo(nuevaRecompensa));
    }

    @Operation(summary = "Obtener recompensa por ID", description = "Incluye enlaces de navegación HAL.", operationId = "obtenerRecompensaPorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@Parameter(example = "1") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(x -> ResponseEntity.ok(modelo(x)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar recompensas por usuario", description = "Colección HAL con enlaces por elemento.", operationId = "listarRecompensasPorUsuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(@Parameter(example = "1") @PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(lista(recompensas, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Eliminar recompensa", description = "", operationId = "eliminarRecompensa")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(@Parameter(example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar recompensas", description = "Colección HAL con enlaces por elemento.", operationId = "listarRecompensas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensas() {
        List<Recompensa> datos = recompensaService.listarTodos();
        return ResponseEntity.ok(lista(datos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }
}

