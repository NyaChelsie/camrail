package com.mbemlevel.camrail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ComptesDemo implements CommandLineRunner {

    private final UtilisateurRepository repo;
    private final PasswordEncoder encodeur;
    private final String motDePasse;

    public ComptesDemo(UtilisateurRepository repo, PasswordEncoder encodeur,
            @Value("${DEMO_PASSWORD:}") String motDePasse) {
        this.repo = repo;
        this.encodeur = encodeur;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(String... args) {
        if (motDePasse.isBlank()) return;      // rien sans mot de passe
        for (Role r : Role.values()) {
            String email = r.name().toLowerCase() + "@camrail.test";
            if (repo.findByEmail(email).isEmpty()) {
                repo.save(new Utilisateur("Demo " + r, email,
                        encodeur.encode(motDePasse), r));
            }
        }
    }
}
