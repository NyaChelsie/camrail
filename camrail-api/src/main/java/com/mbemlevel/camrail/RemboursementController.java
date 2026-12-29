package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RemboursementController {

    private final BilletRepository billets;
    private final RemboursementRepository demandes;

    public RemboursementController(BilletRepository billets, RemboursementRepository demandes) {
        this.billets = billets;
        this.demandes = demandes;
    }

    private LocalDateTime maintenant() { return LocalDateTime.now(ZoneId.of("Africa/Douala")); }

    // Le voyageur annule SON billet avant le depart
    @PostMapping("/billets/{code}/annuler")
    @Transactional
    public Remboursement annuler(@PathVariable String code, Authentication auth) {
        Billet b = billets.findByCode(code)
            .filter(x -> x.voyageur.getEmail().equals(auth.getName()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!b.trajet.debut().isAfter(maintenant())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var depart = b.trajet.retour ? b.trajet.ligne.getArrivee() : b.trajet.ligne.getDepart();
        var arrivee = b.trajet.retour ? b.trajet.ligne.getDepart() : b.trajet.ligne.getArrivee();

        Remboursement r = new Remboursement();
        r.codeBillet = b.code;
        r.voyageur = auth.getName();
        r.train = b.trajet.numero;
        r.trajet = depart.getNom() + " - " + arrivee.getNom();
        r.depart = b.trajet.debut();
        r.siege = b.siege;
        r.montant = b.prix;
        r.statut = Remboursement.Statut.EN_ATTENTE;
        r.demandeLe = maintenant();
        billets.delete(b);                 // le siege redevient libre
        return demandes.save(r);
    }

    // Suivi par le voyageur
    @GetMapping("/remboursements/mes")
    public List<Remboursement> mes(Authentication auth) {
        return demandes.findByVoyageurOrderByDemandeLeDesc(auth.getName());
    }

    // ----- Administrateur seulement (/api/admin) -----
    @GetMapping("/admin/remboursements")
    public List<Remboursement> toutes() { return demandes.findAllByOrderByDemandeLeDesc(); }

    @PostMapping("/admin/remboursements/{id}/{decision}")
    @Transactional
    public Remboursement traiter(@PathVariable Long id, @PathVariable String decision,
            Authentication auth) {
        Remboursement r = demandes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (r.statut != Remboursement.Statut.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);   // deja traitee
        }
        r.statut = switch (decision) {
            case "accepter" -> Remboursement.Statut.ACCEPTEE;
            case "refuser" -> Remboursement.Statut.REFUSEE;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
        r.traiteLe = maintenant();
        r.traitePar = auth.getName();
        return r;
    }
}
