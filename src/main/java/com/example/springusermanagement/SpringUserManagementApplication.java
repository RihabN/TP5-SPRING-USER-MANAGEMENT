package com.example.springusermanagement;

import com.example.springusermanagement.entity.Role;
import com.example.springusermanagement.entity.User;
import com.example.springusermanagement.repository.RoleRepository;
import com.example.springusermanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Classe principale de l'application Spring Boot
 * @SpringBootApplication active :
 * - @Configuration : Classe de configuration
 * - @EnableAutoConfiguration : Configuration automatique
 * - @ComponentScan : Scan des composants Spring
 */
@SpringBootApplication
public class SpringUserManagementApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SpringUserManagementApplication.class, args);
    }
    
    /**
     * CommandLineRunner pour initialiser des données de test au démarrage
     */
    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                       RoleRepository roleRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            // Créer les rôles s'ils n'existent pas
            if (!roleRepository.existsByName("ROLE_USER")) {
                roleRepository.save(new Role("ROLE_USER"));
            }
            if (!roleRepository.existsByName("ROLE_ADMIN")) {
                roleRepository.save(new Role("ROLE_ADMIN"));
            }
            
            // Créer des utilisateurs de test s'ils n'existent pas
            if (!userRepository.existsByEmail("admin@example.com")) {
                User admin = new User("Admin User", "admin@example.com",
                        passwordEncoder.encode("admin123"));
                admin.setEnabled(true);
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();
                Role userRole = roleRepository.findByName("ROLE_USER").get();
                admin.addRole(adminRole);
                admin.addRole(userRole);
                userRepository.save(admin);
                System.out.println("✅ Utilisateur admin créé : admin@example.com / admin123");
            }
            
            if (!userRepository.existsByEmail("user@example.com")) {
                User user = new User("Regular User", "user@example.com",
                        passwordEncoder.encode("user123"));
                user.setEnabled(true);
                Role userRole = roleRepository.findByName("ROLE_USER").get();
                user.addRole(userRole);
                userRepository.save(user);
                System.out.println("✅ Utilisateur créé : user@example.com / user123");
            }
            
            System.out.println("🚀 Application démarrée avec succès!");
            System.out.println("📍 Accédez à : http://localhost:8080");
        };
    }
}
