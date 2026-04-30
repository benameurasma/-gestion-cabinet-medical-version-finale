package com.fst.cabinet.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "medecin")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Medecin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 100)
    private String specialite;

    @Column(nullable = false, unique = true, length = 50)
    private String numeroOrdre;

    @Column(length = 20)
    private String telephone;

    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    private boolean actif = true;

    @OneToMany(mappedBy = "medecin", cascade = CascadeType.ALL)
    private List<RendezVous> rendezVousList;

    public String getNomComplet() {
        return "Dr. " + prenom + " " + nom;
    }
}

