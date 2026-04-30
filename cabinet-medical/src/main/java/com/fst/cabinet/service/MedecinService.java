package com.fst.cabinet.service;

import com.fst.cabinet.dto.MedecinForm;
import com.fst.cabinet.entity.Medecin;
import com.fst.cabinet.repository.MedecinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedecinService {

    private final MedecinRepository medecinRepository;

    public List<Medecin> findAll() {
        return medecinRepository.findAll();
    }

    public List<Medecin> findActifs() {
        return medecinRepository.findByActifTrue();
    }

    public Medecin findById(Long id) {
        return medecinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médecin introuvable avec l'id: " + id));
    }

    @Transactional
    public Medecin save(MedecinForm form) {
        Medecin medecin;
        if (form.getId() != null) {
            medecin = findById(form.getId());
        } else {
            // Vérification unicité numéro d'ordre
            if (medecinRepository.existsByNumeroOrdre(form.getNumeroOrdre())) {
                throw new RuntimeException("Un médecin avec le numéro d'ordre " + form.getNumeroOrdre() + " existe déjà.");
            }
            medecin = new Medecin();
        }

        medecin.setNom(form.getNom());
        medecin.setPrenom(form.getPrenom());
        medecin.setSpecialite(form.getSpecialite());
        medecin.setNumeroOrdre(form.getNumeroOrdre());
        medecin.setTelephone(form.getTelephone());
        medecin.setEmail(form.getEmail());
        medecin.setActif(form.isActif());

        return medecinRepository.save(medecin);
    }

    @Transactional
    public void deleteById(Long id) {
        medecinRepository.deleteById(id);
    }

    public MedecinForm toForm(Medecin medecin) {
        return MedecinForm.builder()
                .id(medecin.getId())
                .nom(medecin.getNom())
                .prenom(medecin.getPrenom())
                .specialite(medecin.getSpecialite())
                .numeroOrdre(medecin.getNumeroOrdre())
                .telephone(medecin.getTelephone())
                .email(medecin.getEmail())
                .actif(medecin.isActif())
                .build();
    }

    public long count() {
        return medecinRepository.count();
    }
}

