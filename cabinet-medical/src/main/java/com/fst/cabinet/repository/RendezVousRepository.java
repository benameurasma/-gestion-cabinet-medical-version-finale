package com.fst.cabinet.repository;

import com.fst.cabinet.entity.Medecin;
import com.fst.cabinet.entity.RendezVous;
import com.fst.cabinet.entity.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    @Query("SELECT r FROM RendezVous r JOIN FETCH r.medecin LEFT JOIN FETCH r.ordonnance WHERE r.patient.id = :patientId ORDER BY r.dateHeure DESC")
    List<RendezVous> findByPatientIdOrderByDateHeureDesc(@Param("patientId") Long patientId);

    List<RendezVous> findByMedecinOrderByDateHeure(Medecin medecin);

    // Pour la vérification de non-chevauchement
    @Query("SELECT r FROM RendezVous r WHERE r.medecin = :medecin " +
           "AND r.statut != 'ANNULE' " +
           "AND r.id != :excludeId " +
           "AND r.dateHeure < :fin " +
           "AND FUNCTION('TIMESTAMPADD', MINUTE, r.dureeMinutes, r.dateHeure) > :debut")
    List<RendezVous> findChevauchements(
        @Param("medecin") Medecin medecin,
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin,
        @Param("excludeId") Long excludeId
    );

    // RDV dans un intervalle de dates
    List<RendezVous> findByDateHeureBetweenOrderByDateHeure(LocalDateTime debut, LocalDateTime fin);

    // RDV du médecin dans un intervalle
    List<RendezVous> findByMedecinAndDateHeureBetweenOrderByDateHeure(Medecin medecin, LocalDateTime debut, LocalDateTime fin);

    // Compter les RDV par statut
    long countByStatut(StatutRdv statut);
}

