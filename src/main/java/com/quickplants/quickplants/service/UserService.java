package com.quickplants.quickplants.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.quickplants.quickplants.model.Role;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.repository.UserRepository;

@Service
public class UserService implements UserDetailsService{
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Load user by username for Spring Security
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return user;
    }

    //Register new user
    public User registerUser(String username, String email, String password, String firstName, String lastName, String phone) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists: " + username);
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        // Create new user with encrypted password
        User user = new User(username, email, passwordEncoder.encode(password), firstName, lastName, phone);
        // Default role is customer
        user.setRole(Role.CUSTOMER); 
        
        return userRepository.save(user);
    }

    // Create an admin user (only accessible by existing admins)
    public User createAdmin(String username, String email, String password, String firstName, String lastName, String phone) {
        User user = registerUser(username, email, password, firstName, lastName, phone);
        user.setRole(Role.ADMIN);
        return userRepository.save(user);
    }

    // Find user by username
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    // Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    // Find user by ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    // Get all users (admin only)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    // Get all customers
    public List<User> getAllCustomers() {
        return userRepository.findAllCustomers();
    }
    
    // Get all admins
    public List<User> getAllAdmins() {
        return userRepository.findAllAdmins();
    }

    // Update user role (admin only)
    public User updateUserRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.setRole(role);
        return userRepository.save(user);
    }
    
    // Enable/disable user (admin only)
    public User updateUserStatus(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    // Update user profile
    public User updateUserProfile(Long userId, String firstName, String lastName, String email) {
        Optional<User> userOpt = userRepository.findById(userId);
        if(userOpt.isEmpty()) {
            throw new RuntimeException("User not found with ID: " + userId);
        }
        User user = userOpt.get();
        
        // Check if new email is already taken by another user
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
            throw new RuntimeException("Email already exists: " + email);
        }
        
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        
        return userRepository.save(user);
    }
    
    // Change password
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false; // Old password is incorrect
        }
        
        // Update with new encrypted password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    public long getTotalCustomers() {
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        return totalCustomers;
    }

    // Get user statistics (admin only)
    public UserStats getUserStats() {
        long totalUsers = userRepository.count();
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalAdmins = userRepository.countByRole(Role.ADMIN);
        
        return new UserStats(totalUsers, totalCustomers, totalAdmins);
    }
    
    // Inner class for user statistics
    public static class UserStats {
        private final long totalUsers;
        private final long totalCustomers;
        private final long totalAdmins;
        
        public UserStats(long totalUsers, long totalCustomers, long totalAdmins) {
            this.totalUsers = totalUsers;
            this.totalCustomers = totalCustomers;
            this.totalAdmins = totalAdmins;
        }
        
        public long getTotalUsers() { return totalUsers; }
        public long getTotalCustomers() { return totalCustomers; }
        public long getTotalAdmins() { return totalAdmins; }
    }

}