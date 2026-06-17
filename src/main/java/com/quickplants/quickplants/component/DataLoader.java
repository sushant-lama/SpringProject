package com.quickplants.quickplants.component;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.model.Role;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.repository.PlantRepository;
import com.quickplants.quickplants.repository.UserRepository;

import jakarta.annotation.PostConstruct;

@Component
public class DataLoader implements CommandLineRunner{
    @Autowired
    private UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if it doesn't exist
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@plantecommerce.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            admin.setPhone("1234323422");
            
            userRepository.save(admin);
            System.out.println("Default admin user created:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
        }
        
        // Create default customer user if it doesn't exist
        if (!userRepository.existsByUsername("customer")) {
            User customer = new User();
            customer.setUsername("customer");
            customer.setEmail("customer@example.com");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setFirstName("John");
            customer.setLastName("Doe");
            customer.setRole(Role.CUSTOMER);
            customer.setEnabled(true);
            customer.setPhone("14323535322");
            
            userRepository.save(customer);
            System.out.println("Default customer user created:");
            System.out.println("Username: customer");
            System.out.println("Password: customer123");
        }
        
        // Create a few more test users
        createTestUserIfNotExists("alice", "alice@example.com", "Alice", "Smith", Role.CUSTOMER, "1313414231314");
        createTestUserIfNotExists("bob", "bob@example.com", "Bob", "Johnson", Role.CUSTOMER, "234234235236");
        createTestUserIfNotExists("manager", "manager@plantecommerce.com", "Plant", "Manager", Role.ADMIN, "13244266655");
        
        System.out.println("Data initialization completed!");
    }


    private void createTestUserIfNotExists(String username, String email, String firstName, String lastName, Role role, String phone) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode("password123"));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(role);
            user.setEnabled(true);
            user.setPhone(phone);
            
            userRepository.save(user);
            System.out.println("Test user created - Username: " + username + ", Password: password123");
        }
    }
    // private final PlantRepository plantRepository;    

    // public DataLoader(PlantRepository plantRepository) {
    //     this.plantRepository = plantRepository;
    // }

    // @PostConstruct
    // public void loadSampleData() {
        //Intresting -> like whenever we restart the application or start a new spring application, this will prevent from duplicating the values || kind of ass to be honest
        // if(plantRepository.count() == 0) {
        //     plantRepository.save(new Plant("Rose", 7));
        //     plantRepository.save(new Plant("Sunflower", 10));
        //     plantRepository.save(new Plant("Orchid", 3));
            
        //     System.out.println("Sample data loaded!");
        // }
    // }


    
}

