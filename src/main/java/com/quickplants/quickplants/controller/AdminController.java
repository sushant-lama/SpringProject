package com.quickplants.quickplants.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.model.Role;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.service.OrderService;
import com.quickplants.quickplants.service.PlantService;
import com.quickplants.quickplants.service.UserService;

// import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private PlantService plantService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/dashboard")
    public String adminPage(Model model) {
        // HttpServletResponse response -> put in the parameters
        //To prevent back button from showing stale data/ browser caching issues
        // response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        // response.setHeader("Pragma", "no-cache");
        // response.setHeader("Expires", "0");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();
        // List<Order> userOrders = orderService.findAllOrders();
        int totalOrders = orderService.findAllOrders().size();
        
        // Add user info to model
        // model.addAttribute("orders", userOrders);


        // UserService.UserStats stats = userService.getUserStats();
        long totalCustomers = userService.getTotalCustomers();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("orders", totalOrders);
        // model.addAttribute("totalUsers", stats.getTotalUsers());
        model.addAttribute("totalCustomers", totalCustomers);
        // model.addAttribute("totalAdmins", stats.getTotalAdmins());

        List<Plant> plants = plantService.getAllPlants();
        model.addAttribute("plants", plants);
        long count = plantService.getPlantNumber();
        model.addAttribute("count", count);

        return "admin/dashboard";
    }

    @GetMapping("/dashboard/viewOrders")
    public String viewOrders(Model model) {
        List<Order> userOrders = orderService.findAllOrders();
        
        // Add user info to model
        model.addAttribute("orders", userOrders);

        return "admin/view-orders";
    }

    
    @GetMapping("dashboard/viewDetails/{orderId}")
    public String viewDetails(@PathVariable String orderId, Model model) {
        Optional<Order> orderDetailOpt = orderService.findByOrderId(orderId);
        if(orderDetailOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }
        Order order = orderDetailOpt.get();
        
        model.addAttribute("order", order);
        return "view-order-details";
    }

    // User management page
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageUsers(Model model) {
        List<User> allUsers = userService.getAllUsers();
        model.addAttribute("users", allUsers);
        return "admin/users";
    }

    // View specific user details
    @GetMapping("/users/{userId}")
    public String viewUser(@PathVariable Long userId, Model model) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        return "admin/user-details";
    }

    // Change user role
    @PostMapping("/users/{userId}/change-role")
    public String changeUserRole(@PathVariable Long userId, @RequestParam("role") String roleStr, RedirectAttributes redirectAttributes) {
        try {
            Role role = Role.valueOf(roleStr.toUpperCase());
            User updatedUser = userService.updateUserRole(userId, role);
            
            redirectAttributes.addFlashAttribute("successMsg", 
                "Role updated successfully for " + updatedUser.getUsername());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating role: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    // Enable/disable user
    //don't forget to show the input validations from the redirectAttributes in the html
    @PostMapping("/users/{userId}/toggle-status")
    public String toggleUserStatus(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            boolean newStatus = !user.isEnabled();
            User updatedUser = userService.updateUserStatus(userId, newStatus);
            
            String statusText = newStatus ? "enabled" : "disabled";
            redirectAttributes.addFlashAttribute("successMsg", 
                "User " + updatedUser.getUsername() + " has been " + statusText);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating status: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    // Create new admin user
    @GetMapping("/create-admin")
    public String showCreateAdminForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/create-admin";
    }

    // Process admin creation
    @PostMapping("/create-admin")
    @PreAuthorize("hasRole('ADMIN')") // Method-level security - only admins can create other admins
    public String createAdmin(@RequestParam("username") String username, @RequestParam("email") String email, @RequestParam("password") String password, @RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName, @RequestParam("phone") String phone,RedirectAttributes redirectAttributes) {
        try {
            User newAdmin = userService.createAdmin(username, email, password, firstName, lastName, phone);
            redirectAttributes.addFlashAttribute("successMsg", "Admin user created successfully: " + newAdmin.getUsername());
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error creating admin: " + e.getMessage());
            return "redirect:/admin/create-admin";
        }
    }

    // Adding new plant
    @GetMapping("/addPlant")
    public String addPlantPage() {
        return "admin/AdminAddPlant";
    }

    // Orders management (admin can see all orders)
    @GetMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageOrders(Model model) {
        // This would show all customer orders
        model.addAttribute("section", "Order Management");
        return "admin/orders";
    }

}