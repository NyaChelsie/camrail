package com.mbemlevel.camrail;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
// Locomotive
@Entity
public class Locomotive {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @NotBlank @Column(unique = true) public String code;
    public boolean enPanne;
}
