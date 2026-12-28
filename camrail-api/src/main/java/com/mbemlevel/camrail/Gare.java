package com.mbemlevel.camrail;

import jakarta.persistence.*;

@Entity
public class Gare {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    private String nom;
    private String ville;
    private boolean croisement;   // les trains peuvent-ils s'y croiser ?

    protected Gare() {}
    public Gare(String code, String nom, String ville, boolean croisement) {
        this.code = code;
        this.nom = nom;
        this.ville = ville;
        this.croisement = croisement;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public boolean isCroisement() { return croisement; }
}
