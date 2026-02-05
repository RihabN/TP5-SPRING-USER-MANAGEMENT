package com.example.springusermanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration de Spring Security
 * Gère l'authentification et l'autorisation
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    /**
     * Configuration de la sécurité HTTP
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Configuration des autorisations
            .authorizeRequests()
                .antMatchers("/", "/home", "/register", "/api/users/register").permitAll()
                .antMatchers("/css/**", "/js/**", "/images/**").permitAll()
                .antMatchers("/h2-console/**").permitAll() // Pour H2 console en dev
                .antMatchers("/api/**").hasAnyRole("USER", "ADMIN")
                .antMatchers("/web/users/**").hasAnyRole("USER", "ADMIN")
                .antMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            
            // Configuration du formulaire de connexion
            .formLogin()
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/web/users", true)
                .failureUrl("/login?error=true")
                .permitAll()
            .and()
            
            // Configuration de la déconnexion
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()
            
            // Gestion des erreurs d'accès
            .exceptionHandling()
                .accessDeniedPage("/access-denied")
            .and()
            
            // Protection CSRF (désactivée pour H2 console et API en dev)
            .csrf()
                .ignoringAntMatchers("/h2-console/**", "/api/**");
        
        // Pour permettre l'affichage de la console H2 dans un iframe
        http.headers().frameOptions().sameOrigin();
    }
    
    /**
     * Configuration de l'authentification en mémoire (pour démonstration)
     * En production, utiliser UserDetailsService avec la base de données
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            .withUser("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
            .and()
            .withUser("admin")
                .password(passwordEncoder().encode("admin"))
                .roles("USER", "ADMIN");
    }
    
    /**
     * Bean pour l'encodage des mots de passe
     * Utilise BCrypt pour un hachage sécurisé
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
