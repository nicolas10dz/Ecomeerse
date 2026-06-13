package com.taller.Ecoomerse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.taller.Ecoomerse.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
