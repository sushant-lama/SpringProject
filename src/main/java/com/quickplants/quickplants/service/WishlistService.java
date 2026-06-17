package com.quickplants.quickplants.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.model.WishlistItem;
import com.quickplants.quickplants.repository.PlantRepository;
import com.quickplants.quickplants.repository.WishlistRepository;

@Service
public class WishlistService {
    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private PlantRepository plantRepository;

    public List<WishlistItem> getWishlistByUser(User user) {
        return wishlistRepository.findByUser(user);
    }

    @Transactional
    public WishlistItem addToWishlist(User user, Long plantId) {
        Optional<Plant> plantOpt = plantRepository.findById(plantId);
        if (plantOpt.isEmpty()) {
            throw new IllegalArgumentException("Plant not found");
        }
        // Prevent duplicates
        Optional<WishlistItem> existing = wishlistRepository.findByUserAndPlantId(user, plantId);
        if (existing.isPresent()) {
            return existing.get();
        }
        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setPlant(plantOpt.get());
        return wishlistRepository.save(item);
    }

    @Transactional
    public void removeFromWishlist(User user, Long wishlistItemId) {
        Optional<WishlistItem> opt = wishlistRepository.findById(wishlistItemId);
        opt.ifPresent(item -> {
            if (item.getUser().getId().equals(user.getId())) {
                wishlistRepository.delete(item);
            } else {
                throw new SecurityException("Not authorized to remove this wishlist item");
            }
        });
    }
}