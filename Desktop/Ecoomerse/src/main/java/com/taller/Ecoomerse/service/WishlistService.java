package com.taller.Ecoomerse.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.taller.Ecoomerse.dto.HttpGlobalResponseDTO;
import com.taller.Ecoomerse.dto.MessageResponseDTO;
import com.taller.Ecoomerse.dto.WishlistRequestDTO;
import com.taller.Ecoomerse.dto.WishlistResponseDTO;
import com.taller.Ecoomerse.entity.Product;
import com.taller.Ecoomerse.entity.User;
import com.taller.Ecoomerse.entity.WishlistHistory;
import com.taller.Ecoomerse.entity.WishlistItem;
import com.taller.Ecoomerse.repository.ProductRepository;
import com.taller.Ecoomerse.repository.UserRepository;
import com.taller.Ecoomerse.repository.WishlistHistoryRepository;
import com.taller.Ecoomerse.repository.WishlistItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final WishlistHistoryRepository historyRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Obtiene la lista de deseos validando el stock disponible.
     */
    public HttpGlobalResponseDTO<List<WishlistResponseDTO>> getWishlist(Long userId) {
        HttpGlobalResponseDTO<List<WishlistResponseDTO>> response = new HttpGlobalResponseDTO<>();
        List<WishlistItem> items = wishlistRepository.findByUserId(userId);
        List<WishlistResponseDTO> dtos = new ArrayList<>();

        for (WishlistItem item : items) {
            WishlistResponseDTO dto = new WishlistResponseDTO();
            dto.setId(item.getId());
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setProductDescription(item.getProduct().getDescription());
            dto.setProductPrice(item.getProduct().getPrice());
            dto.setStock(item.getProduct().getStock());
            dto.setQuantity(item.getQuantity());

            // Validación de existencias en tiempo real
            if (item.getProduct().getStock() == null || item.getProduct().getStock() <= 0) {
                dto.setInStock(false);
                dto.setMessage("Alerta: El producto '" + item.getProduct().getName() + "' ya no se encuentra en stock.");
            } else {
                dto.setInStock(true);
                dto.setMessage("Disponible");
            }
            dtos.add(dto);
        }

        response.setData(dtos);
        response.setMessage("Lista de deseos obtenida correctamente");
        response.setSuccess(true);
        return response;
    }

    /**
     * Añade o actualiza un producto en la lista y registra el movimiento histórico.
     */
    public HttpGlobalResponseDTO<WishlistResponseDTO> addProductToWishlist(Long userId, WishlistRequestDTO request) {
        HttpGlobalResponseDTO<WishlistResponseDTO> response = new HttpGlobalResponseDTO<>();
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + request.getProductId()));

        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;
        Optional<WishlistItem> existingItemOpt = wishlistRepository.findByUserIdAndProductId(userId, request.getProductId());
        WishlistItem item;
        String action;

        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
            action = "UPDATED";
        } else {
            item = new WishlistItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setAddedAt(LocalDateTime.now());
            action = "ADDED";
        }

        WishlistItem savedItem = wishlistRepository.save(item);
        saveHistory(userId, user.getUsername(), product.getId(), product.getName(), action, quantity);

        WishlistResponseDTO dto = new WishlistResponseDTO();
        dto.setId(savedItem.getId());
        dto.setProductId(savedItem.getProduct().getId());
        dto.setProductName(savedItem.getProduct().getName());
        dto.setQuantity(savedItem.getQuantity());
        
        if (savedItem.getProduct().getStock() == null || savedItem.getProduct().getStock() <= 0) {
            dto.setInStock(false);
            dto.setMessage("Alerta: El producto '" + savedItem.getProduct().getName() + "' ya no se encuentra en stock.");
        } else {
            dto.setInStock(true);
            dto.setMessage("Disponible");
        }

        response.setData(dto);
        response.setMessage("Producto agregado a la lista de deseos");
        response.setSuccess(true);
        return response;
    }

    /**
     * Modifica la cantidad de un ítem de la lista de deseos.
     */
    public HttpGlobalResponseDTO<WishlistResponseDTO> updateWishlistItem(Long userId, Long id, WishlistRequestDTO request) {
        HttpGlobalResponseDTO<WishlistResponseDTO> response = new HttpGlobalResponseDTO<>();
        WishlistItem item = wishlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item no encontrado con ID: " + id));

        if (!item.getUser().getId().equals(userId)) {
            throw new RuntimeException("No tiene permisos sobre este item");
        }

        if (request.getQuantity() != null) {
            item.setQuantity(request.getQuantity());
        }
        WishlistItem savedItem = wishlistRepository.save(item);
        saveHistory(userId, item.getUser().getUsername(), item.getProduct().getId(), item.getProduct().getName(), "UPDATED", request.getQuantity());

        WishlistResponseDTO dto = new WishlistResponseDTO();
        dto.setId(savedItem.getId());
        dto.setProductId(savedItem.getProduct().getId());
        dto.setQuantity(savedItem.getQuantity());

        response.setData(dto);
        response.setMessage("Lista de deseos actualizada correctamente");
        response.setSuccess(true);
        return response;
    }

    /**
     * Remueve un producto de la lista de deseos y registra la eliminación en el histórico.
     */
    public HttpGlobalResponseDTO<MessageResponseDTO> removeProductFromWishlist(Long userId, Long id) {
        HttpGlobalResponseDTO<MessageResponseDTO> response = new HttpGlobalResponseDTO<>();
        WishlistItem item = wishlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item no encontrado con ID: " + id));

        if (!item.getUser().getId().equals(userId)) {
            throw new RuntimeException("No tiene permisos sobre este item");
        }

        wishlistRepository.delete(item);
        saveHistory(userId, item.getUser().getUsername(), item.getProduct().getId(), item.getProduct().getName(), "REMOVED", item.getQuantity());
        
        MessageResponseDTO messageDto = new MessageResponseDTO();
        messageDto.setMessage("Producto eliminado de la lista de deseos correctamente");       
        
        response.setData(messageDto);
        response.setMessage("Operación realizada con éxito");
        response.setSuccess(true);
        return response;
    }

    /**
     * Registra un movimiento inmutable en el repositorio de historial.
     */
    private void saveHistory(Long userId, String username, Long productId, String productName, String action, int quantity) {
        WishlistHistory history = new WishlistHistory();
        history.setUserId(userId);
        history.setUsername(username);
        history.setProductId(productId);
        history.setProductName(productName);
        history.setAction(action);
        history.setQuantity(quantity);
        history.setTimestamp(LocalDateTime.now());
        historyRepository.save(history);
    }
}