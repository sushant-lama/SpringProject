package com.quickplants.quickplants.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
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
import com.quickplants.quickplants.model.Review;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.model.WishlistItem;
import com.quickplants.quickplants.service.OrderService;
import com.quickplants.quickplants.service.PlantService;
import com.quickplants.quickplants.service.ReviewService;
import com.quickplants.quickplants.service.UserService;
import com.quickplants.quickplants.service.WishlistService;

@Controller
@RequestMapping("/customer")
@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
public class CustomerController {
    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private PlantService plantService;

    // Get current authenticated user
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    // Customer dashboard
    @GetMapping("/dashboard")
    public String customerDashboard(Model model) {
        User currentUser = getCurrentUser();

        // Basic counts
        int recentOrdersCount = orderService.findOrdersByUser(currentUser).size();
        int wishlistCount = wishlistService.getWishlistByUser(currentUser).size();
        List<Order> userOrders = orderService.findOrdersByUser(currentUser);
        
        // Add user info to model
        model.addAttribute("orders", userOrders);
        model.addAttribute("user", currentUser);
        model.addAttribute("recentOrdersCount", recentOrdersCount);
        model.addAttribute("wishlistCount", wishlistCount);
        
        return "customer/dashboard";
    }

    @GetMapping("dashboard/viewDetails/{orderId}")
    public String showOrderDetails(@PathVariable String orderId, Model model) {
        // try {
            // User currentUser = getCurrentUser();
            Optional<Order> orderOpt = orderService.findByOrderId(orderId);
            Order order = orderOpt.get();
            
            // if (order == null || !order.getUser().getId().equals(currentUser.getId())) {
            //     return "redirect:/orders?error=Order not found";
            // }
            
            model.addAttribute("order", order);
            return "view-order-details";
            
        // } catch (Exception e) {
        //     return "redirect:/orders?error=Error loading order";
        // }
    }

    // Customer profile page
    @GetMapping("/profile")
    public String viewProfile(Model model) {
        User currentUser = getCurrentUser();
        model.addAttribute("user", currentUser);
        return "customer/profile";
    }

    // Edit profile form
    @GetMapping("/profile/edit")
    public String editProfileForm(Model model) {
        User currentUser = getCurrentUser();
        model.addAttribute("user", currentUser);
        return "customer/edit-profile";
    }

    // Update profile
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName, @RequestParam("email") String email, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser();
            User user = userService.updateUserProfile(currentUser.getId(), firstName, lastName, email);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails updatedUserDetails = userService.loadUserByUsername(user.getUsername());

            UsernamePasswordAuthenticationToken newAuth =
                    new UsernamePasswordAuthenticationToken(
                            updatedUserDetails,
                            authentication.getCredentials(),
                            updatedUserDetails.getAuthorities()
                    );

            SecurityContextHolder.getContext().setAuthentication(newAuth);
            
            redirectAttributes.addFlashAttribute("successMsg", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating profile: " + e.getMessage());
        }
        
        return "redirect:/customer/profile";
    }

    // Change password form
    @GetMapping("/change-password")
    public String changePasswordForm() {
        return "customer/change-password";
    }

    // Process password change
    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword, @RequestParam("newPassword") String newPassword, @RequestParam("confirmPassword") String confirmPassword, RedirectAttributes redirectAttributes) {
        
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMsg", "New passwords do not match!");
            return "redirect:/customer/change-password";
        }
        
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMsg", "Password must be at least 6 characters long!");
            return "redirect:/customer/change-password";
        }
        
        User currentUser = getCurrentUser();
        boolean success = userService.changePassword(currentUser.getUsername(), currentPassword, newPassword);
        
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Password changed successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Current password is incorrect!");
        }
        
        return "redirect:/customer/change-password";
    }

    // Customer orders page
    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String viewOrders(Model model) {
        User currentUser = getCurrentUser();
        List<Order> orders = orderService.findOrdersByUser(currentUser);
        
        model.addAttribute("user", currentUser);
        model.addAttribute("orders",orders != null ? orders : java.util.Collections.emptyList());
        
        return "customer/orders";
    }

    // View specific order
    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String viewOrder(@PathVariable Long orderId, Model model, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();

        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
            return "redirect:/customer/orders";
        }

        Order order = orderOpt.get();
        
        // Here you would check if the order belongs to the current user
        // If currentUser is not owner and not ADMIN, deny access
        boolean isAdmin = currentUser.getRole() != null && currentUser.getRole().toString().equals("ADMINISTRATOR");
        if (!order.getUser().getId().equals(currentUser.getId()) && !isAdmin) {
            redirectAttributes.addFlashAttribute("errorMsg", "You are not authorized to view this order.");
            return "redirect:/customer/orders";
        }

        model.addAttribute("orderId", orderId);
        model.addAttribute("order", order);
        model.addAttribute("user", currentUser);
        
        return "customer/order-details";
    }

    // Customer wishlist
    @GetMapping("/wishlist")
    public String viewWishlist(Model model) {
        User currentUser = getCurrentUser();
        List<WishlistItem> wishlistItems = wishlistService.getWishlistByUser(currentUser);
        
        model.addAttribute("user", currentUser);
        model.addAttribute("wishlistItems", wishlistItems != null ? wishlistItems : java.util.Collections.emptyList());
        
        return "customer/wishlist";
    }

    // Add plant to wishlist (simple POST endpoint)
    @PostMapping("/wishlist/add")
    public String addToWishlist(@RequestParam("plantId") Long plantId, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        try {
            wishlistService.addToWishlist(currentUser, plantId);
            redirectAttributes.addFlashAttribute("successMsg", "Added to wishlist.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Could not add to wishlist: " + e.getMessage());
        }
        return "redirect:/customer/wishlist";
    }

    // Remove wishlist item
    @PostMapping("/wishlist/remove")
    public String removeFromWishlist(@RequestParam("wishlistItemId") Long wishlistItemId, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        try {
            wishlistService.removeFromWishlist(currentUser, wishlistItemId);
            redirectAttributes.addFlashAttribute("successMsg", "Removed from wishlist.");
        } catch (SecurityException se) {
            redirectAttributes.addFlashAttribute("errorMsg", "Not authorized to remove this item.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Could not remove wishlist item: " + e.getMessage());
        }
        return "redirect:/customer/wishlist";
    }

    // Customer reviews
    @GetMapping("/reviews/{plantId}")
    public String viewReviews(Model model, @PathVariable Long plantId) {
        User currentUser = getCurrentUser();
        List<Review> reviews = reviewService.getReviewsByPlant(plantId);
        
        model.addAttribute("user", currentUser);
        model.addAttribute("reviews", reviews != null ? reviews : java.util.Collections.emptyList());
        
        return "plants/reviews";
    }

    // Write a review (customers only - not admins)
    @GetMapping("/reviews/write/{plantId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String writeReviewForm(@PathVariable Long plantId, Model model) {
        model.addAttribute("plantId", plantId);
        return "customer/write-review";
    }
    
    // Submit review
    @PostMapping("/reviews/submit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String submitReview(@RequestParam("plantId") Long plantId, @RequestParam("rating") int rating, @RequestParam("comment") String comment, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();

        try {
            reviewService.saveReview(currentUser, plantId, rating, comment);
            redirectAttributes.addFlashAttribute("successMsg", "Review submitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Could not submit review: " + e.getMessage());
        }
        
        return "redirect:/customer/reviews";
    }

    @GetMapping("/view/{plantId}")
    public String viewPlant(@PathVariable Long plantId, Model model) {
        Optional<Plant> plantOpt = plantService.getPlantById(plantId);
        Plant plant = null;
        if(!plantOpt.isEmpty()) {
            plant = plantOpt.get();
        }
        model.addAttribute("plant", plant);
        return "plants/plantsdetail";
    }
}