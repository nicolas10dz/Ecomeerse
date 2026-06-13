package com.taller.Ecoomerse.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.taller.Ecoomerse.dto.HttpGlobalResponseDTO;
import com.taller.Ecoomerse.dto.ProductRequestDTO;
import com.taller.Ecoomerse.dto.ProductResponseDTO;
import com.taller.Ecoomerse.entity.Product;
import com.taller.Ecoomerse.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Crea y almacena un nuevo producto.
     */
    public HttpGlobalResponseDTO<ProductResponseDTO> create(ProductRequestDTO request) {
        HttpGlobalResponseDTO<ProductResponseDTO> response = new HttpGlobalResponseDTO<>();
        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice() != null ? request.getPrice().doubleValue() : 0.0);
        product.setStock(request.getStock());

        Product savedProduct = this.productRepository.save(product);
        
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(savedProduct.getId());
        dto.setName(savedProduct.getName());
        dto.setDescription(savedProduct.getDescription());
        dto.setPrice(savedProduct.getPrice());
        dto.setStock(savedProduct.getStock());

        response.setData(dto);
        response.setMessage("Producto creado correctamente");
        response.setSuccess(true);

        return response;
    }

    /**
     * Recupera todos los productos del catálogo.
     */
    public HttpGlobalResponseDTO<List<ProductResponseDTO>> findAll() {
        List<ProductResponseDTO> listaDTOs = new ArrayList<>();
        HttpGlobalResponseDTO<List<ProductResponseDTO>> response = new HttpGlobalResponseDTO<>();
        List<Product> products = this.productRepository.findAll();

        if (products.isEmpty()) {
            throw new RuntimeException("No hay productos para mostrar");
        }

        for (Product product : products) {
            ProductResponseDTO dto = new ProductResponseDTO();
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setStock(product.getStock());
            listaDTOs.add(dto);
        }

        response.setData(listaDTOs);
        response.setMessage("Productos obtenidos correctamente");
        response.setSuccess(true);

        return response;
    }

    /**
     * Actualiza un producto existente por su ID.
     */
    public HttpGlobalResponseDTO<ProductResponseDTO> update(Long id, ProductRequestDTO request) {
        HttpGlobalResponseDTO<ProductResponseDTO> response = new HttpGlobalResponseDTO<>();
        Optional<Product> optionalProduct = this.productRepository.findById(id);

        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            product.setName(request.getName());
            product.setDescription(request.getDescription());
            if (request.getPrice() != null) {
                product.setPrice(request.getPrice().doubleValue());
            }
            product.setStock(request.getStock());

            Product updatedProduct = this.productRepository.save(product);

            ProductResponseDTO dto = new ProductResponseDTO();
            dto.setId(updatedProduct.getId());
            dto.setName(updatedProduct.getName());
            dto.setDescription(updatedProduct.getDescription());
            dto.setPrice(updatedProduct.getPrice());
            dto.setStock(updatedProduct.getStock());

            response.setData(dto);
            response.setMessage("Producto actualizado correctamente");
            response.setSuccess(true);

            return response;
        } else {
            throw new RuntimeException("Producto no encontrado con el ID: " + id);
        }
    }

    /**
     * Elimina un producto por su ID.
     */
    public void delete(Long id) {
        Optional<Product> optionalProduct = this.productRepository.findById(id);
        if (optionalProduct.isPresent()) {
            this.productRepository.deleteById(id);
        } else {
            throw new RuntimeException("Producto no encontrado con el ID: " + id);
        }
    }
}