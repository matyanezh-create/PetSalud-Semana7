package com.petsalud.backendpetsalud.entity;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description="Referencia pública sin datos de contacto ni credenciales")
public record UsuarioResumen(@Schema(example="1") Long id, Rol rol) {}
