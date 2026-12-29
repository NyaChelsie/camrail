package com.mbemlevel.camrail;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"trajet_id", "siege"}))
public class Billet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) public Trajet trajet;
    @ManyToOne(optional = false) public Utilisateur voyageur;
    public int siege;
    public int prix;
    @Column(unique = true) public String code;   // servira au code QR
}
