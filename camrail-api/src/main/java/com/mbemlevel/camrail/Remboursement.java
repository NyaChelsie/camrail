package com.mbemlevel.camrail;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
public class Remboursement {
    public enum Statut { EN_ATTENTE, ACCEPTEE, REFUSEE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Version public long version;                 // evite deux decisions en meme temps
    @Column(unique = true) public String codeBillet;
    public String voyageur;                       // e-mail du voyageur
    public String train;
    public String trajet;
    public LocalDateTime depart;
    public int siege;
    public int montant;
    @Enumerated(EnumType.STRING) public Statut statut;
    public LocalDateTime demandeLe;
    public LocalDateTime traiteLe;
    public String traitePar;
}
