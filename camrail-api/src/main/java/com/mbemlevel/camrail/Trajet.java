package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
public class Trajet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(unique = true) public String numero;
    @ManyToOne public Ligne ligne;
    public boolean retour;   // sens inverse de la ligne
    @ManyToOne public Locomotive locomotive;
    @ManyToOne public Conducteur conducteur;
    @ManyToOne public Quai quaiDepart;
    @ManyToOne public Quai quaiArrivee;
    @ElementCollection(fetch = FetchType.EAGER) @OrderColumn
    public List<Passage> passages = new ArrayList<>();

    // Debut et fin du voyage
    public LocalDateTime debut() { return passages.get(0).entree; }
    public LocalDateTime fin() { return passages.get(passages.size() - 1).sortie; }
}
