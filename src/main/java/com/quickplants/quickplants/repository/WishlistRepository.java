package com.quickplants.quickplants.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.model.WishlistItem;

@Repository
public interface WishlistRepository extends JpaRepository<WishlistItem, Long>{
    List<WishlistItem> findByUser(User user);
    Optional<WishlistItem> findByUserAndPlantId(User user, Long plantId);    
}