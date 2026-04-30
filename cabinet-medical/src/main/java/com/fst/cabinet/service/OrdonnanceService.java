package com.fst.cabinet.service;

import com.fst.cabinet.dto.OrdonnanceForm;
import com.fst.cabinet.entity.*;
import com.fst.cabinet.repository.OrdonnanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;
    private final RendezVousService rendezVousService;

    public Optional<Ordonnance> findByRendezVousId(Long rdvId) {
        return ordonnanceRepository.findByRendezVousId(rdvId);
    }

    public Ordonnance findById(Long id) {
        return ordonnanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ordonnance introuvable avec l'id: " + id));
    }

    public List<Ordonnance> findByPatient(Long patientId) {
        return ordonnanceRepository.findByRendezVousPatientId(patientId);
    }

    @Transactional
    public Ordonnance save(OrdonnanceForm form) {
        RendezVous rdv = rendezVousService.findById(form.getRendezVousId());

        // Marquer le RDV comme terminé
        rdv.setStatut(StatutRdv.TERMINE);

        Ordonnance ordonnance = ordonnanceRepository.findByRendezVousId(rdv.getId())
                .orElse(new Ordonnance());

        ordonnance.setRendezVous(rdv);
        ordonnance.setDateEmission(form.getDateEmission());
        ordonnance.setObservations(form.getObservations());

        // Réinitialiser les lignes
        ordonnance.getMedicaments().clear();

        form.getMedicaments().forEach(ligneForm -> {
            LigneMedicament ligne = new LigneMedicament();
            ligne.setNomMedicament(ligneForm.getNomMedicament());
            ligne.setPosologie(ligneForm.getPosologie());
            ligne.setDuree(ligneForm.getDuree());
            ligne.setOrdonnance(ordonnance);
            ordonnance.getMedicaments().add(ligne);
        });

        return ordonnanceRepository.save(ordonnance);
    }
}

