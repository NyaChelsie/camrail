package com.mbemlevel.camrail;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
// Quai d'une gare
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"gare_id", "numero"}))
public class Quai {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne public Gare gare;
    @Min(1) public int numero;
}
