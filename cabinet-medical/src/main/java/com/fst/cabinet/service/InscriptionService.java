package com.fst.cabinet.service;

import com.fst.cabinet.dto.InscriptionForm;
import com.fst.cabinet.entity.Patient;
import com.fst.cabinet.entity.Role;
import com.fst.cabinet.entity.Utilisateur;
import com.fst.cabinet.repository.PatientRepository;
import com.fst.cabinet.repository.RoleRepository;
import com.fst.cabinet.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private final UtilisateurRepository utilisateurRepository;
    private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void inscrire(InscriptionForm form) {
        // Vérification unicité username
        if (utilisateurRepository.findByUsername(form.getUsername()).isPresent()) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà pris.");
        }

        // Vérification unicité CIN
        if (patientRepository.findByCin(form.getCin()).isPresent()) {
            throw new RuntimeException("Un patient avec le CIN « " + form.getCin() + " » existe déjà.");
        }

        // Vérification concordance des mots de passe
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new RuntimeException("Les mots de passe ne correspondent pas.");
        }

        // Création du patient
        Patient patient = new Patient();
        patient.setCin(form.getCin());
        patient.setNom(form.getNom());
        patient.setPrenom(form.getPrenom());
        patient.setDateNaissance(form.getDateNaissance());
        patient.setTelephone(form.getTelephone());
        patient.setEmail(form.getEmail());
        patient.setDateCreation(LocalDateTime.now());
        patientRepository.save(patient);

        // Récupération du rôle PATIENT
        Role rolePatient = roleRepository.findByName("ROLE_PATIENT")
                .orElseThrow(() -> new RuntimeException("Rôle PATIENT introuvable. Contactez l'administrateur."));

        // Création de l'utilisateur
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(form.getUsername());
        utilisateur.setPassword(passwordEncoder.encode(form.getPassword()));
        utilisateur.setEnabled(true);
        utilisateur.setRoles(Set.of(rolePatient));
        utilisateurRepository.save(utilisateur);
    }
}

