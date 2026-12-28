package com.mbemlevel.camrail;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SanteController {
    // Repond si le backend est en marche
    @GetMapping("/api/sante")
    public Map<String, String> sante() { return Map.of("statut", "OK"); }
}
