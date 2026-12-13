package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


import org.springframework.hateoas.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.petsalud.backendpetsalud.Enlaces.*;

@Tag(name = "Citas")
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Agendar cita", description = "Usa fecha y hora local ISO 8601. La cita queda agendada y enlaza al historial de la mascota.", operationId = "agendarCita")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(example = "1") @RequestParam Long mascotaId,
            @Parameter(example = "2") @RequestParam Long veterinarioId,
            @Parameter(example = "2027-03-12T10:30:00") @RequestParam String fechaHora, // Formato ISO 8601
            @Parameter(example = "Control") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.status(201).body(modelo(nuevaCita));
    }

    @Operation(summary = "Obtener cita por ID", description = "Incluye enlaces de navegación HAL.", operationId = "obtenerCitaPorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@Parameter(example = "1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(x -> ResponseEntity.ok(modelo(x)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar estado cita", description = "Incluye enlaces de navegación HAL.", operationId = "actualizarEstadoCita")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(@Parameter(example = "1") @PathVariable Long id, @Parameter(example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(modelo(citaActualizada));
    }

    @Operation(summary = "Cancelar cita", description = "", operationId = "cancelarCita")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@Parameter(example = "1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar citas por mascota", description = "Colección HAL con enlaces por elemento.", operationId = "listarCitasPorMascota")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(@Parameter(example = "1") @PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(lista(citas, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar citas por veterinario", description = "Colección HAL con enlaces por elemento.", operationId = "listarCitasPorVeterinario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(@Parameter(example = "2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(lista(citas, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar citas entre fechas", description = "Colección HAL con enlaces por elemento.", operationId = "listarCitasEntreFechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(example = "2027-01-01T00:00:00") @RequestParam String inicio,
            @Parameter(example = "2027-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(lista(citas, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar citas", description = "Colección HAL con enlaces por elemento.", operationId = "listarCitas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitas() {
        List<Cita> datos = citaService.listarTodos();
        return ResponseEntity.ok(lista(datos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }
}

