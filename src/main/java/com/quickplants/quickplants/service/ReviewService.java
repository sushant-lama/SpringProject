package com.quickplants.quickplants.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.model.Review;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.repository.PlantRepository;
import com.quickplants.quickplants.repository.ReviewRepository;

import jakarta.transaction.Transactional;

@Service
public class ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private PlantRepository plantRepository;

    public List<Review> getReviewsByUser(User user) {
        return reviewRepository.findByUser(user);
    }

    public List<Review> getReviewsByPlant(Long plantId) {
        return reviewRepository.findByPlantId(plantId);
    }

    @Transactional
    public Review saveReview(User user, Long plantId, int rating, String comment) {
        Optional<Plant> plantOpt = plantRepository.findById(plantId);
        if (plantOpt.isEmpty()) {
            throw new IllegalArgumentException("Plant not found");
        }
        Review review = new Review();
        review.setUser(user);
        review.setPlant(plantOpt.get());
        review.setRating(rating);
        review.setComment(comment);
        return reviewRepository.save(review);
    }
}