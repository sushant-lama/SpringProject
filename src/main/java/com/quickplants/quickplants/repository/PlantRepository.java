package com.quickplants.quickplants.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.quickplants.quickplants.model.Plant;

@Repository
public interface PlantRepository extends JpaRepository<Plant, Long> {
    @Query("SELECT p FROM Plant p WHERE " + 
    "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
    "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")

    List<Plant> searchByNameOrDescription(@Param("searchTerm") String searchTerm);

}