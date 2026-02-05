package com.example.springusermanagement.repository;

import com.example.springusermanagement.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour gérer les rôles
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Rechercher un rôle par nom
     */
    Optional<Role> findByName(String name);
    
    /**
     * Vérifier si un rôle existe
     */
    boolean existsByName(String name);
}
