package com.fst.cabinet.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ligne_medicament")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LigneMedicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordonnance_id", nullable = false)
    private Ordonnance ordonnance;

    @Column(nullable = false, length = 200)
    private String nomMedicament;

    @Column(nullable = false, length = 200)
    private String posologie;

    @Column(length = 100)
    private String duree;
}

