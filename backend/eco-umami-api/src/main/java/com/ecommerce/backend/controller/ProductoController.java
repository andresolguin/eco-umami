package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ProductoCreateRequest;
import com.ecommerce.backend.dto.ProductoResponse;
import com.ecommerce.backend.entity.Categoria;
import com.ecommerce.backend.entity.Producto;
import com.ecommerce.backend.entity.Usuario;
import com.ecommerce.backend.service.ProductoService;
import com.ecommerce.backend.dto.ProductoUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping({"/productos", "/api/productos"})
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // 🔹 LISTAR TODOS para admin
    @GetMapping
    public List<Producto> listarTodos(){
        return productoService.listarTodos();
    }

    // LISTAR PRODUCTOS ACTIVOS PARA CLIENTE
    @GetMapping("/activos")
    public List<ProductoResponse> listarActivos() {
        return productoService.listarActivos()
                .stream()
                .map(producto -> ProductoResponse.builder()
                        .id(producto.getId())
                        .codigo(producto.getCodigo())
                        .nombre(producto.getNombre())
                        .descripcion(producto.getDescripcion())
                        .precioOriginal(producto.getPrecioOriginal())
                        .precioReducido(producto.getPrecioReducido())
                        .fechaVencimiento(producto.getFechaVencimiento())
                        .stock(producto.getStock())
                        .unidadVenta(producto.getUnidadVenta())
                        .estado(producto.getEstado())
                        .categoriaId(producto.getCategoria().getId())
                        .vendedorId(producto.getVendedor().getId())
                        .build())
                .toList();
    }

    // LISTAR PRODUCTOS DE UN VENDEDOR
    @GetMapping("/vendedor/{idVendedor}")
    public List<ProductoResponse> listarPorVendedor(
            @PathVariable Integer idVendedor) {

        return productoService.listarPorVendedor(idVendedor)
                .stream()
                .map(producto -> ProductoResponse.builder()
                        .id(producto.getId())
                        .codigo(producto.getCodigo())
                        .nombre(producto.getNombre())
                        .descripcion(producto.getDescripcion())
                        .precioOriginal(producto.getPrecioOriginal())
                        .precioReducido(producto.getPrecioReducido())
                        .fechaVencimiento(producto.getFechaVencimiento())
                        .stock(producto.getStock())
                        .unidadVenta(producto.getUnidadVenta())
                        .estado(producto.getEstado())
                        .categoriaId(producto.getCategoria().getId())
                        .vendedorId(producto.getVendedor().getId())
                        .build())
                .toList();
    }


    // 🔹 LISTAR POR ESTADO
    @GetMapping("/estado")
    public List<Producto> listarPorEstado(@RequestParam Boolean estado){
        return productoService.listarPorEstado(estado);
    }

    // 🔹 BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id){

        Optional<Producto> optionalProducto = productoService.buscarPorId(id);

        // NO EXISTE
        if(optionalProducto.isEmpty()){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Producto no encontrado");
        }

        Producto producto = optionalProducto.get();

        // PRODUCTO INACTIVO
        if(!producto.getEstado()){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Producto no disponible");
        }

        // SIN STOCK
        if(producto.getStock() <= 0){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Producto sin stock");
        }

        // VENCIDO
        if(producto.getFechaVencimiento().isBefore(java.time.LocalDate.now())){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Producto vencido");
        }

        // RESPONSE DTO
        ProductoResponse response = ProductoResponse.builder()
                .id(producto.getId())
                .codigo(producto.getCodigo())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precioOriginal(producto.getPrecioOriginal())
                .precioReducido(producto.getPrecioReducido())
                .fechaVencimiento(producto.getFechaVencimiento())
                .stock(producto.getStock())
                .unidadVenta(producto.getUnidadVenta())
                .estado(producto.getEstado())
                .categoriaId(producto.getCategoria().getId())
                .vendedorId(producto.getVendedor().getId())
                .build();

        return ResponseEntity.ok(response);
    }

    // 🔹 CREAR
    @PostMapping
    public ResponseEntity<ProductoResponse> guardar(@RequestBody ProductoCreateRequest request) {

        Categoria categoria = new Categoria();
        categoria.setId(request.getCategoriaId());

        Usuario vendedor = new Usuario();
        vendedor.setId(request.getVendedorId());

        Producto producto = Producto.builder()
                .codigo(request.getCodigo())
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precioOriginal(request.getPrecioOriginal())
                .precioReducido(request.getPrecioReducido())
                .fechaVencimiento(request.getFechaVencimiento())
                .stock(request.getStock())
                .unidadVenta(request.getUnidadVenta())
                .estado(true)
                .categoria(categoria)
                .vendedor(vendedor)
                .build();

        Producto productoGuardado = productoService.guardar(producto);

        ProductoResponse response = ProductoResponse.builder()
                .id(productoGuardado.getId())
                .codigo(productoGuardado.getCodigo())
                .nombre(productoGuardado.getNombre())
                .descripcion(productoGuardado.getDescripcion())
                .precioOriginal(productoGuardado.getPrecioOriginal())
                .precioReducido(productoGuardado.getPrecioReducido())
                .fechaVencimiento(productoGuardado.getFechaVencimiento())
                .stock(productoGuardado.getStock())
                .unidadVenta(productoGuardado.getUnidadVenta())
                .estado(productoGuardado.getEstado())
                .categoriaId(productoGuardado.getCategoria().getId())
                .vendedorId(productoGuardado.getVendedor().getId())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 🔹 MODIFICAR
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> modificar(
            @PathVariable Integer id,
            @RequestBody ProductoUpdateRequest request) {

        Producto actualizado = productoService.modificarDesdeRequest(id, request);

        ProductoResponse response = ProductoResponse.builder()
                .id(actualizado.getId())
                .codigo(actualizado.getCodigo())
                .nombre(actualizado.getNombre())
                .descripcion(actualizado.getDescripcion())
                .precioOriginal(actualizado.getPrecioOriginal())
                .precioReducido(actualizado.getPrecioReducido())
                .fechaVencimiento(actualizado.getFechaVencimiento())
                .stock(actualizado.getStock())
                .unidadVenta(actualizado.getUnidadVenta())
                .estado(actualizado.getEstado())
                .categoriaId(actualizado.getCategoria() != null ? actualizado.getCategoria().getId() : null)
                .vendedorId(actualizado.getVendedor() != null ? actualizado.getVendedor().getId() : null)
                .build();

        return ResponseEntity.ok(response);
    }

    // 🔹 ELIMINACIÓN LÓGICA
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id){
        productoService.eliminar(id);
    }

    // 🔹 REACTIVAR
    @PutMapping("/reactivar/{id}")
    public void reactivar(@PathVariable Integer id){
        productoService.reactivar(id);
    }

    // 🔹 BUSCAR POR NOMBRE
    @GetMapping("/buscar")
    public List<Producto> buscarPorNombre(@RequestParam String nombre){
        return productoService.buscarPorNombre(nombre);
    }

    // 🔹 BUSCAR POR CATEGORÍA
    @GetMapping("/categoria/{idCategoria}")
    public List<Producto> buscarPorCategoria(@PathVariable Integer idCategoria){
        return productoService.buscarPorCategoria(idCategoria);
    }

    // 🔹 BUSCAR POR CÓDIGO
    @GetMapping("/codigo")
    public Optional<Producto> buscarPorCodigo(@RequestParam String codigo){
        return productoService.buscarPorCodigo(codigo);
    }
}