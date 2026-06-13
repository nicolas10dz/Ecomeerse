package com.taller.Ecoomerse.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.taller.Ecoomerse.dto.HttpGlobalResponseDTO;
import com.taller.Ecoomerse.dto.MessageResponseDTO;
import com.taller.Ecoomerse.dto.ProductRequestDTO;
import com.taller.Ecoomerse.dto.ProductResponseDTO;
import com.taller.Ecoomerse.service.ProductService;
import com.taller.Ecoomerse.enums.RolEnum;
import com.taller.Ecoomerse.security.RequiresRole;
import lombok.RequiredArgsConstructor;

/**
 * Controlador REST para la gestión del catálogo de productos.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    /**
     * Permite al administrador crear un nuevo producto.
     */
    @PostMapping
    @RequiresRole(RolEnum.ADMIN)
    public ResponseEntity<HttpGlobalResponseDTO<ProductResponseDTO>> createProduct(@RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    /**
     * Permite a los clientes visualizar el catálogo de productos y su stock.
     */
    @GetMapping
    @RequiresRole(RolEnum.CLIENTE)
    public ResponseEntity<HttpGlobalResponseDTO<List<ProductResponseDTO>>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    /**
     * Permite al administrador actualizar datos de un producto.
     */
    @PutMapping("/{id}")
    @RequiresRole(RolEnum.ADMIN)
    public ResponseEntity<HttpGlobalResponseDTO<ProductResponseDTO>> update(@PathVariable("id") Long id, @RequestBody ProductRequestDTO request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Permite al administrador eliminar un producto del sistema.
     */
    @DeleteMapping("/{id}")
    @RequiresRole(RolEnum.ADMIN)
    public ResponseEntity<MessageResponseDTO> delete(@PathVariable Long id) {
        MessageResponseDTO response = new MessageResponseDTO();
        service.delete(id);
        response.setMessage("Producto eliminado correctamente");
        return ResponseEntity.ok(response);
    }
}
