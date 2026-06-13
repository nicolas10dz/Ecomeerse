package com.taller.Ecoomerse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.taller.Ecoomerse.entity.WishlistHistory;

@Repository
public interface WishlistHistoryRepository extends JpaRepository<WishlistHistory, Long> {
    List<WishlistHistory> findByUserId(Long userId);
}
