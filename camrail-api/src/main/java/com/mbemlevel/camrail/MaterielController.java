package com.mbemlevel.camrail;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/circulation")
public class MaterielController {

    private final TronconRepository troncons;
    private final QuaiRepository quais;
    private final LocomotiveRepository locos;
    private final ConducteurRepository conducteurs;
    private final LigneRepository lignes;
    private final GareRepository gares;

    public MaterielController(TronconRepository troncons, QuaiRepository quais,
            LocomotiveRepository locos, ConducteurRepository conducteurs,
            LigneRepository lignes, GareRepository gares) {
        this.troncons = troncons;
        this.quais = quais;
        this.locos = locos;
        this.conducteurs = conducteurs;
        this.lignes = lignes;
        this.gares = gares;
    }

    // ----- Lire -----
    @GetMapping("/troncons") public List<Troncon> troncons() { return troncons.findAll(); }
    @GetMapping("/quais") public List<Quai> quais() { return quais.findAll(); }
    @GetMapping("/locomotives") public List<Locomotive> locos() { return locos.findAll(); }
    @GetMapping("/conducteurs") public List<Conducteur> conducteurs() { return conducteurs.findAll(); }

    // ----- Ajouter (id force a null pour ne rien ecraser) -----
    @PostMapping("/troncons")
    public void troncon(@Valid @RequestBody Troncon t, @RequestParam Long ligneId) {
        t.id = null;
        t.ligne = lignes.findById(ligneId).orElseThrow();
        troncons.save(t);
    }

    @PostMapping("/quais")
    public void quai(@Valid @RequestBody Quai q, @RequestParam Long gareId) {
        q.id = null;
        q.gare = gares.findById(gareId).orElseThrow();
        quais.save(q);
    }

    @PostMapping("/locomotives")
    public void loco(@Valid @RequestBody Locomotive l) { l.id = null; locos.save(l); }

    @PostMapping("/conducteurs")
    public void conducteur(@Valid @RequestBody Conducteur c) { c.id = null; conducteurs.save(c); }

    // ----- Supprimer -----
    @DeleteMapping("/troncons/{id}") public void sTroncon(@PathVariable Long id) { troncons.deleteById(id); }
    @DeleteMapping("/quais/{id}") public void sQuai(@PathVariable Long id) { quais.deleteById(id); }
    @DeleteMapping("/locomotives/{id}") public void sLoco(@PathVariable Long id) { locos.deleteById(id); }
    @DeleteMapping("/conducteurs/{id}") public void sCond(@PathVariable Long id) { conducteurs.deleteById(id); }
}
