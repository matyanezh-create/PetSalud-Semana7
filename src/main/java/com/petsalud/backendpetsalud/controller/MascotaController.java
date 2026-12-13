package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.Content;

@RestController
@io.swagger.v3.oas.annotations.tags.Tag(name="Mascotas")
@RequestMapping("/api/mascotas")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary="Registrar una mascota del propietario", description="Envíe los datos en JSON. El propietario se conserva al actualizar.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Mascota con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<Mascota> registrarMascota(@Parameter(description="ID de propietario", example="1") @PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.ok(nuevaMascota);
    }

    @Operation(summary="Consultar una mascota", description="Utilice los parámetros indicados. La respuesta incluye la referencia al propietario.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Mascota con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Mascota> obtenerMascotaPorId(@Parameter(description="ID de la mascota", example="1") @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary="Reemplazar los cinco datos de la mascota", description="Envíe los datos en JSON. El propietario se conserva al actualizar.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Mascota con sus datos actuales"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content),
        @ApiResponse(responseCode="404", description="Recurso o referencia inexistente", content=@Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Mascota> actualizarMascota(@Parameter(description="ID de la mascota", example="1") @PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(mascotaActualizada);
    }

    @Operation(summary="Eliminar la mascota y sus registros asociados", description="La eliminación es idempotente.")
    @ApiResponses({
        @ApiResponse(responseCode="204", description="Eliminación sin cuerpo", content=@Content),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content),
        @ApiResponse(responseCode="403", description="Token CSRF ausente o inválido", content=@Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(@Parameter(description="ID de la mascota", example="1") @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary="Listar mascotas del propietario", description="Devuelve una lista vacía cuando no hay resultados.")
    @ApiResponses({
        @ApiResponse(responseCode="200", description="Lista de mascotas o [] sin coincidencias"),
        @ApiResponse(responseCode="400", description="Parámetros o formato incorrectos", content=@Content),
        @ApiResponse(responseCode="401", description="Autenticación requerida", content=@Content)
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<List<Mascota>> listarMascotasPorPropietario(@Parameter(description="ID de propietario", example="1") @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(mascotas);
    }
}
