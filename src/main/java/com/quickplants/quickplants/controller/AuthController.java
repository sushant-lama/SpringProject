package com.quickplants.quickplants.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.service.UserService;
import com.quickplants.quickplants.service.WelcomeEmailService;

import jakarta.mail.MessagingException;

@Controller
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private WelcomeEmailService welcomeEmailService;

    // Show login page
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "error", required = false) String error, @RequestParam(value = "logout", required = false) String logout, Model model) {
        
        if (error != null) {
            model.addAttribute("errorMsg", "Invalid username or password!");
        }
        
        if (logout != null) {
            model.addAttribute("msg", "You have been logged out successfully!");
        }
        
        return "auth/login";
    }
    
    // Show registration page
    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }
    
    // Process registration
    @PostMapping("/register")
    public String processRegistration(@RequestParam("username") String username, @RequestParam("email") String email, @RequestParam("password") String password, @RequestParam("confirmPassword") String confirmPassword,@RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName, @RequestParam("phone") String phone, RedirectAttributes redirectAttributes) {
        
        try {
            // Validation
            if (!password.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("errorMsg", "Passwords do not match!");
                return "redirect:/register";
            }
            
            if (password.length() < 6) {
                redirectAttributes.addFlashAttribute("errorMsg", "Password must be at least 6 characters long!");
                return "redirect:/register";
            }
            
            // Register user
            userService.registerUser(username, email, password, firstName, lastName, phone);
            welcomeEmailService.sendWelcomeEmail(username, email);
            
            redirectAttributes.addFlashAttribute("successMsg", "Registration successful! Please login.");
            return "redirect:/login";
            
        } catch (RuntimeException | MessagingException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        }
    }
    
    // Dashboard - redirect based on role
    @GetMapping("/dashboard")
    public String dashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        if (user.isAdmin()) {
            return "redirect:/admin/dashboard";
        } else {
            return "redirect:/customer/dashboard";
        }
    }
    
    // Home page
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Check if user is authenticated
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("user", user);
            model.addAttribute("isLoggedIn", true);
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        return "home";
    }
    
    // Access denied page
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }
}