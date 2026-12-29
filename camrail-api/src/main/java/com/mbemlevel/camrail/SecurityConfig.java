package com.mbemlevel.camrail;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtre(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.spa())   // protection adaptee a Angular
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/sante", "/api/auth/inscription",
                                 "/api/auth/connexion", "/error", "/api/v3/api-docs/**", "/api/swagger-ui/**").permitAll()
                .requestMatchers("/api/circulation/**").hasRole("CIRCULATION")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            // 401 si on n'est pas connecte
            .exceptionHandling(e -> e.authenticationEntryPoint(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .logout(l -> l.logoutUrl("/api/auth/deconnexion")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }

    // Chiffrement des mots de passe
    @Bean
    PasswordEncoder encodeur() { return new BCryptPasswordEncoder(); }

    // Ou chercher un utilisateur
    @Bean
    UserDetailsService utilisateurs(UtilisateurRepository repo) {
        return email -> repo.findByEmail(email)
            .map(u -> User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Inconnu"));
    }

    @Bean
    AuthenticationManager gestionnaire(AuthenticationConfiguration c) throws Exception {
        return c.getAuthenticationManager();
    }

    // Garde l'utilisateur connecte dans la session
    @Bean
    SecurityContextRepository contexte() { return new HttpSessionSecurityContextRepository(); }
}


