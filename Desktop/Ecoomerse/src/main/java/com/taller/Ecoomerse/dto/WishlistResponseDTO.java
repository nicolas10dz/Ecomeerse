package com.taller.Ecoomerse.dto;

import lombok.Data;

@Data
public class WishlistResponseDTO {
    private Long id;
    private Long productId;
    private String productName;
    private String productDescription;
    private Double productPrice;
    private Integer stock;
    private Integer quantity;
    private Boolean inStock;
    private String message;
}
