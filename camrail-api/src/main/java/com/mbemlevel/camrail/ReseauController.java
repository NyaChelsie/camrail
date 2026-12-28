package com.mbemlevel.camrail;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/circulation")
public class ReseauController {

    // Donnees recues des formulaires
    public record NouvelleGare(@NotBlank String code, @NotBlank String nom,
                               @NotBlank String ville, boolean croisement) {}
    public record NouvelleLigne(@NotBlank String nom, @NotNull Long departId,
                                @NotNull Long arriveeId) {}

    private final GareRepository gares;
    private final LigneRepository lignes;

    public ReseauController(GareRepository gares, LigneRepository lignes) {
        this.gares = gares;
        this.lignes = lignes;
    }

    // ----- Gares -----
    @GetMapping("/gares")
    public List<Gare> gares() { return gares.findAll(); }

    @PostMapping("/gares")
    public Gare ajouterGare(@Valid @RequestBody NouvelleGare d) {
        String code = d.code().toUpperCase();
        if (gares.existsByCode(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return gares.save(new Gare(code, d.nom(), d.ville(), d.croisement()));
    }

    @DeleteMapping("/gares/{id}")
    public void supprimerGare(@PathVariable Long id) {
        try {
            gares.deleteById(id);
        } catch (DataIntegrityViolationException e) {   // gare utilisee par une ligne
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    // ----- Lignes -----
    @GetMapping("/lignes")
    public List<Ligne> lignes() { return lignes.findAll(); }

    @PostMapping("/lignes")
    public Ligne ajouterLigne(@Valid @RequestBody NouvelleLigne d) {
        if (d.departId().equals(d.arriveeId())) {       // depart different de l'arrivee
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (lignes.existsByNom(d.nom())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        Gare depart = gares.findById(d.departId()).orElseThrow();
        Gare arrivee = gares.findById(d.arriveeId()).orElseThrow();
        return lignes.save(new Ligne(d.nom(), depart, arrivee));
    }

    @DeleteMapping("/lignes/{id}")
    public void supprimerLigne(@PathVariable Long id) { lignes.deleteById(id); }
}
