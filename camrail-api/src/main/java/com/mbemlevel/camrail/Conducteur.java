package com.mbemlevel.camrail;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
// Conducteur
@Entity
public class Conducteur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @NotBlank @Column(unique = true) public String nom;
    public boolean habilite;
}
