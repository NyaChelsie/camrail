package com.mbemlevel.camrail;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ControleConflits {

    private static final DateTimeFormatter H = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @Value("${camrail.marge-quai-minutes:10}") private long margeQuai;
    @Value("${camrail.repos-minutes:480}") private long repos;

    // Liste des problemes du train n face aux trains existants
    public List<String> verifier(Trajet n, List<Trajet> autres) {
        List<String> c = new ArrayList<>();
        if (n.locomotive.enPanne) c.add("La locomotive " + n.locomotive.code + " est en panne.");
        if (!n.conducteur.habilite) c.add(n.conducteur.nom + " n'est pas habilit\u00e9.");

        for (Trajet a : autres) {
            // Locomotive
            if (n.locomotive.id.equals(a.locomotive.id)
                    && chevauche(n.debut(), n.fin(), a.debut(), a.fin())) {
                c.add("Locomotive " + n.locomotive.code + " d\u00e9j\u00e0 prise par le train " + a.numero + ".");
            }
            // Conducteur : le repos est ajoute a la fin de chaque voyage
            if (n.conducteur.id.equals(a.conducteur.id)
                    && chevauche(n.debut(), n.fin().plusMinutes(repos),
                                 a.debut(), a.fin().plusMinutes(repos))) {
                c.add("Conducteur " + n.conducteur.nom + " : conflit ou repos insuffisant avec le train " + a.numero + ".");
            }
            // Troncons
            for (Passage p : n.passages) {
                for (Passage q : a.passages) {
                    boolean memeTroncon = p.troncon.id.equals(q.troncon.id);
                    boolean memeVoie = p.troncon.voies == 1 || n.retour == a.retour;
                    if (memeTroncon && memeVoie && chevauche(p.entree, p.sortie, q.entree, q.sortie)) {
                        c.add("Tron\u00e7on " + p.troncon.nom + " occup\u00e9 par le train " + a.numero
                                + " du " + H.format(q.entree) + " au " + H.format(q.sortie) + ".");
                    }
                }
            }
            // Quais : depart et arrivee des deux trains
            quai(c, n.quaiDepart, n.debut(), a);
            quai(c, n.quaiArrivee, n.fin(), a);
        }
        return c;
    }

    private void quai(List<String> c, Quai quai, LocalDateTime heure, Trajet a) {
        if (tropProche(quai, heure, a.quaiDepart, a.debut())
                || tropProche(quai, heure, a.quaiArrivee, a.fin())) {
            c.add("Quai " + quai.numero + " de " + quai.gare.getNom() + " occup\u00e9 par le train " + a.numero + ".");
        }
    }

    private boolean tropProche(Quai q1, LocalDateTime h1, Quai q2, LocalDateTime h2) {
        return q1.id.equals(q2.id) && Math.abs(Duration.between(h1, h2).toMinutes()) < margeQuai;
    }

    private boolean chevauche(LocalDateTime d1, LocalDateTime f1, LocalDateTime d2, LocalDateTime f2) {
        return d1.isBefore(f2) && d2.isBefore(f1);
    }
}
