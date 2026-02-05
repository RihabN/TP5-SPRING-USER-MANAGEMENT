package com.example.springusermanagement.controller;

import com.example.springusermanagement.entity.User;
import com.example.springusermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;

/**
 * Contrôleur Web pour les vues Thymeleaf
 */
@Controller
@RequestMapping("/web")
public class WebController {
    
    @Autowired
    private UserService userService;
    
    /**
     * Page d'accueil - Liste des utilisateurs
     */
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("activeUsers", userService.countActiveUsers());
        return "users/list";
    }
    
    /**
     * Formulaire d'ajout d'utilisateur
     */
    @GetMapping("/users/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        return "users/create";
    }
    
    /**
     * Traiter l'ajout d'un utilisateur
     */
    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("user") User user,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "users/create";
        }
        
        if (userService.emailExists(user.getEmail())) {
            result.rejectValue("email", "error.user", "Cet email est déjà utilisé");
            return "users/create";
        }
        
        userService.registerUser(user, "ROLE_USER");
        redirectAttributes.addFlashAttribute("success", "Utilisateur créé avec succès!");
        return "redirect:/web/users";
    }
    
    /**
     * Formulaire d'édition d'utilisateur
     */
    @GetMapping("/users/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        return userService.getUserById(id)
                .map(user -> {
                    model.addAttribute("user", user);
                    return "users/edit";
                })
                .orElse("redirect:/web/users");
    }
    
    /**
     * Traiter la modification d'un utilisateur
     */
    @PostMapping("/users/update/{id}")
    public String updateUser(@PathVariable Long id,
                            @Valid @ModelAttribute("user") User user,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "users/edit";
        }
        
        try {
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute("success", "Utilisateur modifié avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la modification");
        }
        
        return "redirect:/web/users";
    }
    
    /**
     * Supprimer un utilisateur
     */
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression");
        }
        return "redirect:/web/users";
    }
    
    /**
     * Activer/Désactiver un utilisateur
     */
    @GetMapping("/users/toggle/{id}")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("success", "Statut modifié avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors du changement de statut");
        }
        return "redirect:/web/users";
    }
}
