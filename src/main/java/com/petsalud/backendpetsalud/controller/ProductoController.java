package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


import org.springframework.hateoas.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.petsalud.backendpetsalud.Enlaces.*;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Agregar producto", description = "", operationId = "agregarProducto")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        return ResponseEntity.status(201).body(modelo(nuevoProducto));
    }

    @Operation(summary = "Obtener producto por ID", description = "Incluye enlaces de navegación HAL.", operationId = "obtenerProductoPorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@Parameter(example = "1") @PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(x -> ResponseEntity.ok(modelo(x)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar producto", description = "Incluye enlaces de navegación HAL.", operationId = "actualizarProducto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@Parameter(example = "1") @PathVariable Long id, @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(modelo(productoActualizado));
    }

    @Operation(summary = "Eliminar producto", description = "", operationId = "eliminarProducto")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "403", description = "Token CSRF inválido o acceso denegado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "409", description = "Conflicto de integridad", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@Parameter(example = "1") @PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar productos", description = "Colección HAL con enlaces por elemento.", operationId = "listarProductos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(lista(productos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar productos por categoria", description = "Colección HAL con enlaces por elemento.", operationId = "listarProductosPorCategoria")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(@Parameter(example = "Higiene") @RequestParam String categoria) {
        List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
        return ResponseEntity.ok(lista(productos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }

    @Operation(summary = "Listar productos con stock bajo", description = "Colección HAL con enlaces por elemento.", operationId = "listarProductosConStockBajo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta o actualización correcta", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos o formato inválidos", content = @io.swagger.v3.oas.annotations.media.Content),
        @ApiResponse(responseCode = "401", description = "Se requiere HTTP Basic", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(@Parameter(example = "10") @RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        return ResponseEntity.ok(lista(productos, com.petsalud.backendpetsalud.Enlaces::modelo));
    }
}

