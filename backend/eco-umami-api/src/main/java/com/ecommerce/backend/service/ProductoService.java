package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductoUpdateRequest;
import com.ecommerce.backend.entity.Categoria;
import com.ecommerce.backend.entity.Producto;
import com.ecommerce.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // 🔹 LISTAR TODOS (solo para admin/debug)
    public List<Producto> listarTodos(){
        return productoRepository.findAll();
    }

    // 🔹 LISTAR SOLO PRODUCTOS VÁLIDOS (LO IMPORTANTE)
    public List<Producto> listarActivos(){
        return productoRepository
                .findByEstadoTrueAndStockGreaterThanAndFechaVencimientoAfter(
                        0, LocalDate.now()
                );
    }

    // 🔹 LISTAR POR ESTADO
    public List<Producto> listarPorEstado(Boolean estado){
        return productoRepository.findByEstado(estado);
    }

    // 🔹 LISTAR POR VENDEDOR
    public List<Producto> listarPorVendedor(Integer idVendedor) {
        return productoRepository.findByVendedor_Id(idVendedor);
    }

    // 🔹 BUSCAR POR ID
    public Optional<Producto> buscarPorId(Integer id){
        return productoRepository.findById(id);
    }

    // CREAR
    public Producto guardar(Producto producto) {

        // VALIDAR CÓDIGO ÚNICO
        if (productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException(
                    "Ya existe un producto con ese código");
        }

        // VALIDAR PRECIOS
        if (producto.getPrecioReducido().compareTo(
                producto.getPrecioOriginal()) >= 0) {
            throw new IllegalArgumentException(
                    "El precio reducido debe ser menor al original");
        }

        // VALIDAR STOCK
        if (producto.getStock() < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo");
        }

        // VALIDAR FECHA
        if (producto.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento debe ser igual o posterior a hoy");
        }

        // ESTADO POR DEFECTO
        if (producto.getEstado() == null) {
            producto.setEstado(true);
        }

        return productoRepository.save(producto);
    }

    // 🔹 MODIFICAR
    public Producto modificarDesdeRequest(Integer id, ProductoUpdateRequest request) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        if (request.getCodigo() == null || request.getCodigo().isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio");
        }

        if (!existente.getCodigo().equals(request.getCodigo())
                && productoRepository.existsByCodigo(request.getCodigo())) {
            throw new IllegalArgumentException("El código ya existe");
        }

        if (request.getPrecioReducido() == null || request.getPrecioOriginal() == null
                || request.getPrecioReducido().compareTo(request.getPrecioOriginal()) >= 0) {
            throw new IllegalArgumentException("El precio reducido debe ser menor al original");
        }

        if (request.getStock() == null || request.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        if (request.getFechaVencimiento() == null
                || request.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser igual o posterior a hoy");
        }

        existente.setCodigo(request.getCodigo());
        existente.setNombre(request.getNombre());
        existente.setDescripcion(request.getDescripcion());
        existente.setPrecioOriginal(request.getPrecioOriginal());
        existente.setPrecioReducido(request.getPrecioReducido());
        existente.setFechaVencimiento(request.getFechaVencimiento());
        existente.setStock(request.getStock());
        existente.setUnidadVenta(request.getUnidadVenta());

        if (request.getCategoriaId() != null) {
            Categoria categoria = new Categoria();
            categoria.setId(request.getCategoriaId());
            existente.setCategoria(categoria);
        }

        return productoRepository.save(existente);
    }

    // 🔹 ELIMINACIÓN LÓGICA
    public void eliminar(Integer id){
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setEstado(false);
        productoRepository.save(producto);
    }

    // 🔹 REACTIVAR
    public void reactivar(Integer id){
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setEstado(true);
        productoRepository.save(producto);
    }

    // 🔹 BUSCAR POR NOMBRE
    public List<Producto> buscarPorNombre(String nombre){
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // 🔹 BUSCAR POR CATEGORÍA
    public List<Producto> buscarPorCategoria(Integer idCategoria){
        return productoRepository.findByCategoriaId(idCategoria);
    }

    // 🔹 BUSCAR POR CÓDIGO
    public Optional<Producto> buscarPorCodigo(String codigo){
        return productoRepository.findByCodigo(codigo);
    }
}