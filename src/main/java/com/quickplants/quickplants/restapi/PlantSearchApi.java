package com.quickplants.quickplants.restapi;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.service.SimpleSearchService;

@RestController
@RequestMapping("/api/plants")
public class PlantSearchApi {
    @Autowired
    private SimpleSearchService searchService;

    @GetMapping("/search")
    public ResponseEntity<List<Plant>> searchByNameOrDiscription (@RequestParam("query") String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query cannot be empty");
        }
        // System.out.println("search has reached here");

        List<Plant> searchResults = searchService.searchInNameOrDescription(query);
        return ResponseEntity.ok(searchResults);
    }
}