package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mascota {

    @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @io.swagger.v3.oas.annotations.media.Schema(example="1")
    private Long id;

    @io.swagger.v3.oas.annotations.media.Schema(example="Luna")
    private String nombre;

    @io.swagger.v3.oas.annotations.media.Schema(example="Felina")
    private String especie;

    @io.swagger.v3.oas.annotations.media.Schema(example="Mestiza")
    private String raza;

    @io.swagger.v3.oas.annotations.media.Schema(example="2022-04-15")
    private LocalDate fechaNacimiento;

    @io.swagger.v3.oas.annotations.media.Schema(example="Hembra")
    private String sexo;

    // Relaciones
    @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @io.swagger.v3.oas.annotations.media.Schema(implementation=UsuarioResumen.class, accessMode=io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    @com.fasterxml.jackson.annotation.JsonIncludeProperties({"id","rol"})
    private Usuario propietario;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    private List<Cita> citas;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    private List<ExpedienteMedico> expedientesMedicos;
}

