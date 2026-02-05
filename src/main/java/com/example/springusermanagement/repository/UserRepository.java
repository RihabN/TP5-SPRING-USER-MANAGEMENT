package com.example.springusermanagement.repository;

import com.example.springusermanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour gérer les opérations CRUD sur les utilisateurs
 * Spring Data JPA génère automatiquement l'implémentation
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Rechercher un utilisateur par email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Rechercher des utilisateurs par nom (contient)
     */
    List<User> findByNameContainingIgnoreCase(String name);
    
    /**
     * Rechercher un utilisateur par nom exact
     */
    List<User> findByName(String name);
    
    /**
     * Vérifier si un email existe
     */
    boolean existsByEmail(String email);
    
    /**
     * Compter les utilisateurs actifs
     */
    long countByEnabledTrue();
    
    /**
     * Trouver les utilisateurs par statut
     */
    List<User> findByEnabled(Boolean enabled);
    
    /**
     * Recherche personnalisée avec JPQL
     */
    @Query("SELECT u FROM User u WHERE u.email = ?1")
    Optional<User> findUserByEmail(String email);
    
    /**
     * Recherche avec JOIN FETCH pour charger les rôles
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = ?1")
    Optional<User> findByIdWithRoles(Long id);
}
