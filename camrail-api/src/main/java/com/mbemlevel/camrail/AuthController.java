package com.mbemlevel.camrail;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Donnees recues et renvoyees
    public record Inscription(@NotBlank String nom, @NotBlank @Email String email,
                              @NotBlank @Size(min = 8, max = 60) String motDePasse) {}
    public record Connexion(String email, String motDePasse) {}
    public record Profil(String nom, String email, Role role) {}

    private final UtilisateurRepository repo;
    private final PasswordEncoder encodeur;
    private final AuthenticationManager gestionnaire;
    private final SecurityContextRepository contexte;

    public AuthController(UtilisateurRepository repo, PasswordEncoder encodeur,
            AuthenticationManager gestionnaire, SecurityContextRepository contexte) {
        this.repo = repo;
        this.encodeur = encodeur;
        this.gestionnaire = gestionnaire;
        this.contexte = contexte;
    }

    // Inscription : toujours un VOYAGEUR
    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public void inscription(@Valid @RequestBody Inscription d) {
        String email = d.email().toLowerCase();
        if (repo.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        repo.save(new Utilisateur(d.nom(), email,
                encodeur.encode(d.motDePasse()), Role.VOYAGEUR));
    }

    // Connexion : verifie puis ouvre la session
    @PostMapping("/connexion")
    public Profil connexion(@RequestBody Connexion d,
            HttpServletRequest req, HttpServletResponse res) {
        Authentication auth = gestionnaire.authenticate(
            new UsernamePasswordAuthenticationToken(d.email().toLowerCase(), d.motDePasse()));
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        req.getSession();
        req.changeSessionId();                 // nouvel identifiant de session
        contexte.saveContext(ctx, req, res);
        return moi(auth);
    }

    // Qui est connecte ?
    @GetMapping("/moi")
    public Profil moi(Authentication auth) {
        Utilisateur u = repo.findByEmail(auth.getName()).orElseThrow();
        return new Profil(u.getNom(), u.getEmail(), u.getRole());
    }
}
