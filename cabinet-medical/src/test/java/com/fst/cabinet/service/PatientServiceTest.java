package com.fst.cabinet.service;

import com.fst.cabinet.dto.PatientForm;
import com.fst.cabinet.entity.Patient;
import com.fst.cabinet.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setId(1L);
        patient.setCin("12345678");
        patient.setNom("Chaabani");
        patient.setPrenom("Rim");
        patient.setDateNaissance(LocalDate.of(1990, 5, 15));
        patient.setDateCreation(LocalDateTime.now());
    }

    @Test
    @DisplayName("Trouver tous les patients")
    void findAll_doitRetournerListe() {
        when(patientRepository.findAll()).thenReturn(List.of(patient));
        List<Patient> result = patientService.findAll();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCin()).isEqualTo("12345678");
    }

    @Test
    @DisplayName("Créer un nouveau patient avec un CIN unique")
    void save_nouveauPatient_doitReussir() {
        PatientForm form = PatientForm.builder()
                .cin("99887766")
                .nom("Bouzid")
                .prenom("Leila")
                .dateNaissance(LocalDate.of(2000, 3, 10))
                .build();

        when(patientRepository.findByCin("99887766")).thenReturn(Optional.empty());
        when(patientRepository.save(any())).thenAnswer(inv -> {
            Patient p = inv.getArgument(0);
            p.setId(2L);
            return p;
        });

        Patient saved = patientService.save(form);

        assertThat(saved).isNotNull();
        assertThat(saved.getNom()).isEqualTo("Bouzid");
        verify(patientRepository).save(any());
    }

    @Test
    @DisplayName("Création refusée si CIN déjà utilisé par un autre patient")
    void save_cinDuplique_doitLeverException() {
        PatientForm form = PatientForm.builder()
                .cin("12345678") // même CIN que le patient existant
                .nom("Autre")
                .prenom("Patient")
                .dateNaissance(LocalDate.of(1995, 1, 1))
                .build();
        // form.id est null donc c'est un nouveau patient

        when(patientRepository.findByCin("12345678")).thenReturn(Optional.of(patient));

        assertThatThrownBy(() -> patientService.save(form))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CIN");

        verify(patientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Recherche par nom doit appeler la méthode search du repo")
    void search_avecQuery_doitRetournerResultats() {
        when(patientRepository.search("rim")).thenReturn(List.of(patient));
        List<Patient> result = patientService.search("rim");
        assertThat(result).hasSize(1);
        verify(patientRepository).search("rim");
    }

    @Test
    @DisplayName("Recherche vide doit retourner tous les patients")
    void search_sansQuery_doitRetournerTous() {
        when(patientRepository.findAll()).thenReturn(List.of(patient));
        List<Patient> result = patientService.search("");
        assertThat(result).hasSize(1);
        verify(patientRepository).findAll();
        verify(patientRepository, never()).search(any());
    }
}

