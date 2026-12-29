package com.mbemlevel.camrail;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BilletRepository extends JpaRepository<Billet, Long> {
    List<Billet> findByTrajetId(Long trajetId);
    List<Billet> findByVoyageurEmail(String email);
}
