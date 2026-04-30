package com.fst.cabinet.service;

import com.fst.cabinet.dto.RendezVousForm;
import com.fst.cabinet.entity.*;
import com.fst.cabinet.repository.RendezVousRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RendezVousService {

    private final RendezVousRepository rendezVousRepository;
    private final PatientService patientService;
    private final MedecinService medecinService;

    public List<RendezVous> findAll() {
        return rendezVousRepository.findAll();
    }

    public RendezVous findById(Long id) {
        return rendezVousRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable avec l'id: " + id));
    }

    public List<RendezVous> findByPatient(Long patientId) {
        return rendezVousRepository.findByPatientIdOrderByDateHeureDesc(patientId);
    }

    public List<RendezVous> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return rendezVousRepository.findByDateHeureBetweenOrderByDateHeure(debut, fin);
    }

    @Transactional
    public RendezVous save(RendezVousForm form) {
        Patient patient = patientService.findById(form.getPatientId());
        Medecin medecin = medecinService.findById(form.getMedecinId());

        LocalDateTime debut = form.getDateHeure();
        LocalDateTime fin = debut.plusMinutes(form.getDureeMinutes());

        // === VALIDATION DE NON-CHEVAUCHEMENT ===
        Long excludeId = form.getId() != null ? form.getId() : -1L;
        List<RendezVous> chevauchements = rendezVousRepository.findChevauchements(medecin, debut, fin, excludeId);
        if (!chevauchements.isEmpty()) {
            throw new RuntimeException(
                "Ce médecin a déjà un rendez-vous de " +
                chevauchements.get(0).getDateHeure() + " à " +
                chevauchements.get(0).getDateHeureFin() +
                ". Veuillez choisir un autre créneau."
            );
        }

        RendezVous rdv;
        if (form.getId() != null) {
            rdv = findById(form.getId());
        } else {
            rdv = new RendezVous();
        }

        rdv.setPatient(patient);
        rdv.setMedecin(medecin);
        rdv.setDateHeure(form.getDateHeure());
        rdv.setDureeMinutes(form.getDureeMinutes());
        rdv.setStatut(form.getStatut() != null ? form.getStatut() : StatutRdv.PLANIFIE);
        rdv.setMotif(form.getMotif());

        return rendezVousRepository.save(rdv);
    }

    @Transactional
    public void annuler(Long id) {
        RendezVous rdv = findById(id);
        rdv.setStatut(StatutRdv.ANNULE);
        rendezVousRepository.save(rdv);
    }

    @Transactional
    public void terminer(Long id) {
        RendezVous rdv = findById(id);
        rdv.setStatut(StatutRdv.TERMINE);
        rendezVousRepository.save(rdv);
    }

    @Transactional
    public void deleteById(Long id) {
        rendezVousRepository.deleteById(id);
    }

    public RendezVousForm toForm(RendezVous rdv) {
        return RendezVousForm.builder()
                .id(rdv.getId())
                .patientId(rdv.getPatient().getId())
                .medecinId(rdv.getMedecin().getId())
                .dateHeure(rdv.getDateHeure())
                .dureeMinutes(rdv.getDureeMinutes())
                .statut(rdv.getStatut())
                .motif(rdv.getMotif())
                .build();
    }

    public long countByStatut(StatutRdv statut) {
        return rendezVousRepository.countByStatut(statut);
    }
}

