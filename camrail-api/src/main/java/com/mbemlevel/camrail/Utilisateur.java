package com.mbemlevel.camrail;

import jakarta.persistence.*;

@Entity
public class Utilisateur {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;

    @Column(unique = true, nullable = false)   // un seul compte par e-mail
    private String email;
    private String motDePasse;                 // toujours chiffre

    @Enumerated(EnumType.STRING)
    private Role role;

    protected Utilisateur() {}                 // requis par JPA

    public Utilisateur(String nom, String email, String motDePasse, Role role) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
    public Role getRole() { return role; }
}
