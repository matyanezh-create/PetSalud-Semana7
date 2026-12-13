package com.petsalud.backendpetsalud.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.time.format.DateTimeParseException;

@RestControllerAdvice(assignableTypes={CitaController.class, MascotaController.class})
class Errores {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    void ausente() {}

    @ExceptionHandler(DateTimeParseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void fecha() {}
}
