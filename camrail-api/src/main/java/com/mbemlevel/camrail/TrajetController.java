package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/circulation/trajets")
public class TrajetController {

    public record Creneau(Long tronconId, LocalDateTime entree, LocalDateTime sortie) {}
    public record Demande(String numero, Long ligneId, boolean retour, Long locomotiveId,
            Long conducteurId, Long quaiDepartId, Long quaiArriveeId, List<Creneau> passages) {}

    private final TrajetRepository trajets;
    private final LigneRepository lignes;
    private final LocomotiveRepository locos;
    private final ConducteurRepository conducteurs;
    private final QuaiRepository quais;
    private final TronconRepository troncons;
    private final ControleConflits controle;

    public TrajetController(TrajetRepository trajets, LigneRepository lignes,
            LocomotiveRepository locos, ConducteurRepository conducteurs,
            QuaiRepository quais, TronconRepository troncons, ControleConflits controle) {
        this.trajets = trajets;
        this.lignes = lignes;
        this.locos = locos;
        this.conducteurs = conducteurs;
        this.quais = quais;
        this.troncons = troncons;
        this.controle = controle;
    }

    @GetMapping
    public List<Trajet> liste() { return trajets.findAll(); }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) { trajets.deleteById(id); }

    // synchronized : deux planifications ne passent pas en meme temps
    @PostMapping
    public synchronized ResponseEntity<?> planifier(@RequestBody Demande d) {
        Trajet n = new Trajet();
        n.numero = d.numero().trim().toUpperCase();
        n.retour = d.retour();
        n.ligne = lignes.findById(d.ligneId()).orElseThrow();
        n.locomotive = locos.findById(d.locomotiveId()).orElseThrow();
        n.conducteur = conducteurs.findById(d.conducteurId()).orElseThrow();
        n.quaiDepart = quais.findById(d.quaiDepartId()).orElseThrow();
        n.quaiArrivee = quais.findById(d.quaiArriveeId()).orElseThrow();

        // Verifier les heures, dans l'ordre du voyage
        LocalDateTime precedente = null;
        for (Creneau cr : d.passages()) {
            if (cr.entree() == null || cr.sortie() == null || !cr.sortie().isAfter(cr.entree())
                    || (precedente != null && cr.entree().isBefore(precedente))) {
                return refus(List.of("Heures incoh\u00e9rentes : chaque sortie doit suivre l'entr\u00e9e."), "");
            }
            precedente = cr.sortie();
            n.passages.add(new Passage(troncons.findById(cr.tronconId()).orElseThrow(),
                    cr.entree(), cr.sortie()));
        }
        if (n.numero.isBlank() || n.passages.isEmpty()) {
            return refus(List.of("Num\u00e9ro manquant ou ligne sans tron\u00e7on."), "");
        }

        List<Trajet> autres = trajets.findAll();
        List<String> c = new ArrayList<>(controle.verifier(n, autres));
        if (autres.stream().anyMatch(a -> a.numero.equals(n.numero))) {
            c.add("Le num\u00e9ro " + n.numero + " existe d\u00e9j\u00e0.");
        }
        if (!c.isEmpty()) return refus(c, proposer(n, autres));

        trajets.save(n);
        return ResponseEntity.ok(Map.of("message", "Train " + n.numero + " planifi\u00e9."));
    }

    private ResponseEntity<?> refus(List<String> conflits, String proposition) {
        return ResponseEntity.status(409).body(Map.of("conflits", conflits, "proposition", proposition));
    }

    // Cherche le prochain horaire libre, par pas de 15 minutes sur 24 h
    private String proposer(Trajet n, List<Trajet> autres) {
        List<Passage> origine = n.passages;
        for (int k = 1; k <= 96; k++) {
            long minutes = k * 15L;
            n.passages = new ArrayList<>();
            for (Passage p : origine) {
                n.passages.add(new Passage(p.troncon, p.entree.plusMinutes(minutes), p.sortie.plusMinutes(minutes)));
            }
            if (controle.verifier(n, autres).isEmpty()) {
                return "Proposition : partir le "
                        + DateTimeFormatter.ofPattern("dd/MM \u00e0 HH:mm").format(n.debut()) + ".";
            }
        }
        return "Aucun cr\u00e9neau libre en changeant seulement l'heure.";
    }
}
