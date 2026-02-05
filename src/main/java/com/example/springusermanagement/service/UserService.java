package com.example.springusermanagement.service;

import com.example.springusermanagement.entity.Role;
import com.example.springusermanagement.entity.User;
import com.example.springusermanagement.repository.RoleRepository;
import com.example.springusermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service pour gérer la logique métier des utilisateurs
 * Utilise @Service pour indiquer que c'est un composant de service Spring
 */
@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Sauvegarder un utilisateur
     */
    public User saveUser(User user) {
        // Encoder le mot de passe avant de sauvegarder
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(user);
    }
    
    /**
     * Enregistrer un nouvel utilisateur avec un rôle par défaut
     */
    public User registerUser(User user, String roleName) {
        // Encoder le mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Assigner le rôle
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role newRole = new Role(roleName);
                    return roleRepository.save(newRole);
                });
        
        user.addRole(role);
        user.setEnabled(true);
        
        return userRepository.save(user);
    }
    
    /**
     * Récupérer tous les utilisateurs
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Récupérer un utilisateur par ID
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Récupérer un utilisateur par email
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * Rechercher des utilisateurs par nom
     */
    public List<User> searchUsersByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Mettre à jour un utilisateur
     */
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        
        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        
        // Ne mettre à jour le mot de passe que s'il est fourni
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        
        if (userDetails.getEnabled() != null) {
            user.setEnabled(userDetails.getEnabled());
        }
        
        return userRepository.save(user);
    }
    
    /**
     * Supprimer un utilisateur
     */
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        userRepository.delete(user);
    }
    
    /**
     * Vérifier si un email existe déjà
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * Activer/Désactiver un utilisateur
     */
    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        user.setEnabled(!user.getEnabled());
        return userRepository.save(user);
    }
    
    /**
     * Ajouter un rôle à un utilisateur
     */
    public User addRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role newRole = new Role(roleName);
                    return roleRepository.save(newRole);
                });
        
        user.addRole(role);
        return userRepository.save(user);
    }
    
    /**
     * Compter le nombre total d'utilisateurs
     */
    public long countUsers() {
        return userRepository.count();
    }
    
    /**
     * Compter les utilisateurs actifs
     */
    public long countActiveUsers() {
        return userRepository.countByEnabledTrue();
    }
    
    /**
     * Obtenir les utilisateurs actifs
     */
    public List<User> getActiveUsers() {
        return userRepository.findByEnabled(true);
    }
    
    /**
     * Obtenir les utilisateurs inactifs
     */
    public List<User> getInactiveUsers() {
        return userRepository.findByEnabled(false);
    }
}
