package com.mbemlevel.camrail;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
// Morceau d'une ligne, a 1 ou 2 voies
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"ligne_id", "ordre"}))
public class Troncon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne public Ligne ligne;
    @Min(1) public int ordre;
    @NotBlank public String nom;
    @Min(1) @Max(2) public int voies;
}
