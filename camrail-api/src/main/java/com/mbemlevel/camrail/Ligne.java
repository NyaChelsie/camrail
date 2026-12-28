package com.mbemlevel.camrail;

import jakarta.persistence.*;

@Entity
public class Ligne {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String nom;
    @ManyToOne(optional = false)   // gare de depart
    private Gare depart;
    @ManyToOne(optional = false)   // gare d'arrivee
    private Gare arrivee;

    protected Ligne() {}
    public Ligne(String nom, Gare depart, Gare arrivee) {
        this.nom = nom;
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public Gare getDepart() { return depart; }
    public Gare getArrivee() { return arrivee; }
}
