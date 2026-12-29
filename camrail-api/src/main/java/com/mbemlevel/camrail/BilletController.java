package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class BilletController {

    private static final int PLACES = 40;
    private static final int PRIX = 6000;

    public record Voyage(Long id, String numero, String depart, String arrivee,
            LocalDateTime heure, int prix, List<Integer> occupes, int places) {}
    public record Reservation(Long trajetId, int siege) {}
    public record Ticket(String code, String numero, String depart, String arrivee,
            LocalDateTime heure, int siege, int prix) {}

    private final TrajetRepository trajets;
    private final BilletRepository billets;
    private final UtilisateurRepository utilisateurs;

    public BilletController(TrajetRepository trajets, BilletRepository billets,
            UtilisateurRepository utilisateurs) {
        this.trajets = trajets;
        this.billets = billets;
        this.utilisateurs = utilisateurs;
    }

    // Heure du Cameroun
    private LocalDateTime maintenant() { return LocalDateTime.now(ZoneId.of("Africa/Douala")); }

    private String depart(Trajet t) {
        return (t.retour ? t.ligne.getArrivee() : t.ligne.getDepart()).getNom();
    }

    private String arrivee(Trajet t) {
        return (t.retour ? t.ligne.getDepart() : t.ligne.getArrivee()).getNom();
    }

    // Trains a venir et sieges deja pris
    @GetMapping("/voyages")
    public List<Voyage> voyages() {
        return trajets.findAll().stream()
            .filter(t -> t.debut().isAfter(maintenant()))
            .map(t -> new Voyage(t.id, t.numero, depart(t), arrivee(t), t.debut(), PRIX,
                    billets.findByTrajetId(t.id).stream().map(b -> b.siege).toList(), PLACES))
            .toList();
    }

    // Reserver : la base refuse un siege deja vendu (erreur 409)
    @PostMapping("/billets")
    public Ticket reserver(@RequestBody Reservation r, Authentication auth) {
        Trajet t = trajets.findById(r.trajetId()).orElseThrow();
        if (r.siege() < 1 || r.siege() > PLACES || !t.debut().isAfter(maintenant())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Billet b = new Billet();
        b.trajet = t;
        b.voyageur = utilisateurs.findByEmail(auth.getName()).orElseThrow();
        b.siege = r.siege();
        b.prix = PRIX;
        b.code = UUID.randomUUID().toString();
        return ticket(billets.saveAndFlush(b));
    }

    // Mes billets
    @GetMapping("/billets/mes")
    public List<Ticket> mes(Authentication auth) {
        return billets.findByVoyageurEmail(auth.getName()).stream().map(this::ticket).toList();
    }

    private Ticket ticket(Billet b) {
        Trajet t = b.trajet;
        return new Ticket(b.code, t.numero, depart(t), arrivee(t), t.debut(), b.siege, b.prix);
    }
}
