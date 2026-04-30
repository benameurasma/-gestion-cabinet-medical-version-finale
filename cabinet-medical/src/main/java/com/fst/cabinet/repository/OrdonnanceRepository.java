package com.fst.cabinet.repository;

import com.fst.cabinet.entity.Ordonnance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OrdonnanceRepository extends JpaRepository<Ordonnance, Long> {

    @Query("SELECT o FROM Ordonnance o JOIN FETCH o.rendezVous rdv JOIN FETCH rdv.medecin JOIN FETCH rdv.patient WHERE rdv.patient.id = :patientId")
    List<Ordonnance> findByRendezVousPatientId(@Param("patientId") Long patientId);

    Optional<Ordonnance> findByRendezVousId(Long rendezVousId);
}

