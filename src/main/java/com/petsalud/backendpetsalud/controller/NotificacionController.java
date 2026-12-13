package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


import org.springframework.hateoas.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.petsalud.backendpetsalud.Enlaces.*;

@Tag(name = "Notificaciones")
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Enviar notificación", description = "", operationId = "enviarNotificacion")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(@Parameter(example = "1") @PathVariable Long usuarioId, @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        return ResponseEntity.status(201).body(modelo(nuevaNotificacion));
    }

    @Operation(summary = "Obtener notificación por ID", description = "Incluye enlaces de navegación HAL.", operationId = "obtenerNotificacionPorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(@Parameter(example = "1") @PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(x -> ResponseEntity.ok(modelo(x)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar notificaciones por usuario", description = "Colección HAL con enlaces por elemento.", operationId = "listarNotificacionesPorUsuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(@Parameter(example = "1") @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId);
        return ResponseEntity.ok(lista(notificaciones, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar notificaciones no leidas", description = "Colección HAL con enlaces por elemento.", operationId = "listarNotificacionesNoLeidas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(@Parameter(example = "1") @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId);
        return ResponseEntity.ok(lista(notificaciones, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Marcar como leida", description = "", operationId = "marcarComoLeida")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PutMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(@Parameter(example = "1") @PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Eliminar notificación", description = "", operationId = "eliminarNotificacion")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@Parameter(example = "1") @PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar notificaciones", description = "Colección HAL con enlaces por elemento.", operationId = "listarNotificaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificaciones() {
        List<Notificacion> datos = notificacionService.listarTodos();
        return ResponseEntity.ok(lista(datos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }
}

