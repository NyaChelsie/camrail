package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Embeddable
public class Passage {
    @ManyToOne public Troncon troncon;
    public LocalDateTime entree;
    public LocalDateTime sortie;

    protected Passage() {}
    public Passage(Troncon troncon, LocalDateTime entree, LocalDateTime sortie) {
        this.troncon = troncon;
        this.entree = entree;
        this.sortie = sortie;
    }
}
