package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @io.swagger.v3.oas.annotations.media.Schema(example="1")
    private Long id;

    @io.swagger.v3.oas.annotations.media.Schema(example="2030-05-10T10:00:00")
    private LocalDateTime fechaHora;

    @io.swagger.v3.oas.annotations.media.Schema(example="Agendada")
    private String estado; // Ejemplos: "Agendada", "Cancelada", "Completada"

    @io.swagger.v3.oas.annotations.media.Schema(example="Control")
    private String motivo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @io.swagger.v3.oas.annotations.media.Schema(implementation=UsuarioResumen.class, accessMode=io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    @com.fasterxml.jackson.annotation.JsonIncludeProperties({"id","rol"})
    private Usuario veterinario;
}

