package com.quickplants.quickplants.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.repository.PlantRepository;

@Service
public class SimpleSearchService {
    @Autowired
    private PlantRepository plantRepository;

    //Helper method to get all products
    public List<Plant> getAllProducts() {
        return plantRepository.findAll();
    }


    public List<Plant> searchInNameOrDescription(String searchTerm) {
        if(searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllProducts();
        }
        return plantRepository.searchByNameOrDescription(searchTerm);
    }

}