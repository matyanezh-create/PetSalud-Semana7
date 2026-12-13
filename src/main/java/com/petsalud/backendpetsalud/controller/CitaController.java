package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.Content;

@RestController
@io.swagger.v3.oas.annotations.tags.Tag(name="Citas")
@RequestMapping("/api/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Operation(summary="Agendar una cita en estado Agendada", description="Utilice los parámetros indicados. La respuesta incluye la referencia al veterinario.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Cita con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @PostMapping
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description="ID de mascota", example="1") @RequestParam Long mascotaId,
            @Parameter(description="ID de veterinario", example="2") @RequestParam Long veterinarioId,
            @Parameter(description="fechaHora en hora local ISO 8601", example="2030-05-10T10:00:00") @RequestParam String fechaHora, // Formato ISO 8601
            @Parameter(description="Motivo de consulta", example="Control") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(nuevaCita);
    }

    @Operation(summary="Consultar una cita", description="Utilice los parámetros indicados. La respuesta incluye la referencia al veterinario.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Cita con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cita> obtenerCitaPorId(@Parameter(description="ID de la cita", example="1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary="Cambiar el estado de una cita", description="Utilice los parámetros indicados. La respuesta incluye la referencia al veterinario.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Cita con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<Cita> actualizarEstadoCita(@Parameter(description="ID de la cita", example="1") @PathVariable Long id, @Parameter(description="Nuevo estado de la cita", example="Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaActualizada);
    }

    @Operation(summary="Cancelar y eliminar la cita", description="La eliminación es idempotente.")
    @ApiResponses({
        @ApiResponse(responseCode="204", description="Eliminación sin cuerpo", content=@Content),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@Parameter(description="ID de la cita", example="1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary="Listar citas de una mascota", description="Devuelve una lista vacía cuando no hay resultados.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Lista de citas o [] sin coincidencias"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content)
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<List<Cita>> listarCitasPorMascota(@Parameter(description="ID de mascota", example="1") @PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @Operation(summary="Consultar la agenda del veterinario", description="Devuelve una lista vacía cuando no hay resultados.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Lista de citas o [] sin coincidencias"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content)
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(@Parameter(description="ID de veterinario", example="2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @Operation(summary="Buscar citas entre fechas inclusivas", description="Incluye ambos extremos en hora local.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Lista de citas o [] sin coincidencias"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content)
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description="inicio en hora local ISO 8601", example="2030-05-10T00:00:00") @RequestParam String inicio,
            @Parameter(description="fin en hora local ISO 8601", example="2030-05-11T00:00:00") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citas);
    }
}
