package com.quickplants.quickplants.restapi;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.quickplants.quickplants.dto.AddRequest;
import com.quickplants.quickplants.model.Plant;
// import com.quickplants.quickplants.repository.PlantRepository;
import com.quickplants.quickplants.service.PlantService;

@RestController
public class AdminProductController {
    // @Autowired
    // private PlantRepository plantRepository;

    @Autowired
    private PlantService plantService;

    @PostMapping("/admin/add")
    @ResponseBody
    public Map<String, Object> addProduct(@ModelAttribute AddRequest addRequest) {
        String imagePath = "";
        MultipartFile image = addRequest.getImage();
        if (!image.isEmpty()) {
            try {
                String uploadDir = System.getProperty("user.dir") + "uploads/";
                System.out.println("Upload Directory: " + uploadDir);
                File uploadDirFile = new File(uploadDir);
                if (!uploadDirFile.exists()) {
                    uploadDirFile.mkdirs();
                }
                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                File dest = new File(uploadDir + fileName);
                // image.transferTo(dest);
                // safer than transferTo on Windows
                try (InputStream inputStream = image.getInputStream()) {
                    Files.copy(inputStream, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }

                imagePath = "/uploads/" + fileName; // for web access
                // set image path in entity
                // plant.setImage(imagePath);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Convert DTO → Entity
        Plant plant = new Plant();
        plant.setName(addRequest.getName());
        plant.setPrice(addRequest.getPrice());
        plant.setStock(addRequest.getStock());
        plant.setDescription(addRequest.getDescription());
        plant.setImage(imagePath);

        plantService.AddNewPlant(plant);

        // save plant in DB 
        // plantRepository.save(plant);

        Map<String, Object> response = new HashMap<>();
        response.put("isSuccess", true);
        response.put("imagePath", imagePath);
        return response;
    }

    @GetMapping("/plants/{id}")
    public ResponseEntity<Plant> getProductById(@PathVariable Long id) {
        Optional<Plant> plantOpt = plantService.getPlantById(id);
        if(plantOpt.isEmpty()) {
            return null;
        }
        Plant plant = plantOpt.get();
        // return plant;
        return ResponseEntity.ok(plant);
    }

    @PostMapping("/admin/edit")
    @ResponseBody
    public ResponseEntity<Plant> editProduct(@RequestParam("id") Long id, @RequestParam("name") String name, @RequestParam("price") BigDecimal price, @RequestParam("description") String description, @RequestParam(value = "image", required = false) MultipartFile image) {
        Optional<Plant> plantOpt = plantService.getPlantById(id);
        if (plantOpt == null) {
            return ResponseEntity.notFound().build();
        }
        Plant plant = plantOpt.get();

        plant.setName(name);
        plant.setPrice(price);
        plant.setDescription(description);

        if (image != null && !image.isEmpty()) {
            // save image logic here
            try {
                String uploadDir = System.getProperty("user.dir") + "uploads/";
                System.out.println("Upload Directory: " + uploadDir);
                File uploadDirFile = new File(uploadDir);
                if (!uploadDirFile.exists()) {
                    uploadDirFile.mkdirs();
                }
                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                File dest = new File(uploadDir + fileName);
                // image.transferTo(dest);
                // safer than transferTo on Windows
                try (InputStream inputStream = image.getInputStream()) {
                    Files.copy(inputStream, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }

                String imagePath = "/uploads/" + fileName; // for web access
                plant.setImage(imagePath);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        plantService.editProduct(plant);

        return ResponseEntity.ok(plant);
    }

    // Delete REST API
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (!plantService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        plantService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}