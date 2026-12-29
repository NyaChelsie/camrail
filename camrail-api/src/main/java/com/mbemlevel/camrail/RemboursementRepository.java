package com.mbemlevel.camrail;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemboursementRepository extends JpaRepository<Remboursement, Long> {
    List<Remboursement> findByVoyageurOrderByDemandeLeDesc(String voyageur);
    List<Remboursement> findAllByOrderByDemandeLeDesc();
}
