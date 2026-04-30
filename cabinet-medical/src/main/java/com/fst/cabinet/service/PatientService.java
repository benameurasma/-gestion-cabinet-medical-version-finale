package com.fst.cabinet.service;

import com.fst.cabinet.dto.PatientForm;
import com.fst.cabinet.entity.Patient;
import com.fst.cabinet.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    public List<Patient> search(String query) {
        if (query == null || query.isBlank()) {
            return patientRepository.findAll();
        }
        return patientRepository.search(query.trim());
    }

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id: " + id));
    }

    @Transactional
    public Patient save(PatientForm form) {
        // Vérification unicité du CIN
        patientRepository.findByCin(form.getCin()).ifPresent(p -> {
            if (!p.getId().equals(form.getId())) {
                throw new RuntimeException("Un patient avec le CIN " + form.getCin() + " existe déjà.");
            }
        });

        Patient patient;
        if (form.getId() != null) {
            patient = findById(form.getId());
        } else {
            patient = new Patient();
            patient.setDateCreation(LocalDateTime.now());
        }

        patient.setCin(form.getCin());
        patient.setNom(form.getNom());
        patient.setPrenom(form.getPrenom());
        patient.setDateNaissance(form.getDateNaissance());
        patient.setTelephone(form.getTelephone());
        patient.setEmail(form.getEmail());
        patient.setAntecedents(form.getAntecedents());

        return patientRepository.save(patient);
    }

    @Transactional
    public void deleteById(Long id) {
        patientRepository.deleteById(id);
    }

    public PatientForm toForm(Patient patient) {
        return PatientForm.builder()
                .id(patient.getId())
                .cin(patient.getCin())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .dateNaissance(patient.getDateNaissance())
                .telephone(patient.getTelephone())
                .email(patient.getEmail())
                .antecedents(patient.getAntecedents())
                .build();
    }

    public long count() {
        return patientRepository.count();
    }
}

