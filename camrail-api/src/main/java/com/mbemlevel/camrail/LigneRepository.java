package com.mbemlevel.camrail;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneRepository extends JpaRepository<Ligne, Long> {
    boolean existsByNom(String nom);
}
