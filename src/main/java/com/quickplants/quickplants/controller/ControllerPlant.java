package com.quickplants.quickplants.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.service.CartService;
import com.quickplants.quickplants.service.PlantService;

import jakarta.servlet.http.HttpSession;

@Controller
// @RequestMapping("/admin")
public class ControllerPlant {
    @Autowired
    PlantService plantService;

    @Autowired
    private CartService cartSevice;

    @GetMapping("/buytest")
    public String getAllPlants(Model model, HttpSession session) {
        List<Plant> plants = plantService.getAllPlants();
        model.addAttribute("plants", plants);
        model.addAttribute("cartItemCount", cartSevice.getCartItemCount(session));
        return "customer/BuySection";
    }
}