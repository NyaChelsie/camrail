package com.mbemlevel.camrail;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GareRepository extends JpaRepository<Gare, Long> {
    boolean existsByCode(String code);
}
