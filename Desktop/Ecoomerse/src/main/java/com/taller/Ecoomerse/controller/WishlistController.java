package com.taller.Ecoomerse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taller.Ecoomerse.dto.HttpGlobalResponseDTO;
import com.taller.Ecoomerse.dto.MessageResponseDTO;
import com.taller.Ecoomerse.dto.WishlistRequestDTO;
import com.taller.Ecoomerse.dto.WishlistResponseDTO;
import com.taller.Ecoomerse.entity.WishlistHistory;
import com.taller.Ecoomerse.enums.RolEnum;
import com.taller.Ecoomerse.security.RequiresRole;
import com.taller.Ecoomerse.service.WishlistService;

import lombok.RequiredArgsConstructor;

/**
 * Controlador REST para operaciones de la lista de deseos.
 * Restringido en su totalidad para uso exclusivo de clientes.
 */
@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor



public class WishlistController {

    private final WishlistService wishlistService;

    /**
     * Obtiene la lista de deseos del cliente conectado.
     */
    @RequiresRole(RolEnum.CLIENTE)
    @GetMapping("/user/{userId}")
    public ResponseEntity<HttpGlobalResponseDTO<List<WishlistResponseDTO>>> getWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlist(userId));
    }

    /**
     * Agrega un nuevo producto a la lista de deseos del cliente.
     */
    @RequiresRole(RolEnum.CLIENTE)
    @PostMapping("/user/{userId}")
    public ResponseEntity<HttpGlobalResponseDTO<WishlistResponseDTO>> addProduct(@PathVariable Long userId, @RequestBody WishlistRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.addProductToWishlist(userId, request));
    }

    /**
     * Elimina un producto específico de la lista de deseos del cliente.
     */
    @RequiresRole(RolEnum.CLIENTE)
    @DeleteMapping("/{id}/user/{userId}")
    public ResponseEntity<HttpGlobalResponseDTO<MessageResponseDTO>> removeProduct(@PathVariable Long id, @PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.removeProductFromWishlist(userId, id)); 
    }
}