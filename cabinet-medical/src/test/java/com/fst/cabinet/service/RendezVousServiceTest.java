package com.fst.cabinet.service;

import com.fst.cabinet.dto.RendezVousForm;
import com.fst.cabinet.entity.*;
import com.fst.cabinet.repository.RendezVousRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RendezVousServiceTest {

    @Mock private RendezVousRepository rendezVousRepository;
    @Mock private PatientService patientService;
    @Mock private MedecinService medecinService;

    @InjectMocks
    private RendezVousService rendezVousService;

    private Patient patient;
    private Medecin medecin;
    private RendezVousForm form;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setId(1L);
        patient.setNom("Chaabani");
        patient.setPrenom("Rim");

        medecin = new Medecin();
        medecin.setId(1L);
        medecin.setNom("Ben Ali");
        medecin.setPrenom("Mohamed");

        form = new RendezVousForm();
        form.setPatientId(1L);
        form.setMedecinId(1L);
        form.setDateHeure(LocalDateTime.of(2026, 5, 10, 9, 0));
        form.setDureeMinutes(30);
        form.setStatut(StatutRdv.PLANIFIE);
        form.setMotif("Consultation");
    }

    @Test
    @DisplayName("Cas nominal : RDV créé sans chevauchement")
    void sauvegarder_sansChevauchement_doitReussir() {
        when(patientService.findById(1L)).thenReturn(patient);
        when(medecinService.findById(1L)).thenReturn(medecin);
        when(rendezVousRepository.findChevauchements(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        RendezVous rdvSaved = new RendezVous();
        rdvSaved.setId(1L);
        rdvSaved.setPatient(patient);
        rdvSaved.setMedecin(medecin);
        when(rendezVousRepository.save(any())).thenReturn(rdvSaved);

        RendezVous result = rendezVousService.save(form);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(rendezVousRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Cas erreur : RDV refusé si chevauchement détecté")
    void sauvegarder_avecChevauchement_doitLeverException() {
        when(patientService.findById(1L)).thenReturn(patient);
        when(medecinService.findById(1L)).thenReturn(medecin);

        // Simuler un RDV existant qui chevauche
        RendezVous existant = new RendezVous();
        existant.setId(99L);
        existant.setDateHeure(LocalDateTime.of(2026, 5, 10, 8, 45));
        existant.setDureeMinutes(30);
        existant.setMedecin(medecin);
        existant.setPatient(patient);

        when(rendezVousRepository.findChevauchements(any(), any(), any(), any()))
                .thenReturn(List.of(existant));

        assertThatThrownBy(() -> rendezVousService.save(form))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("créneau");

        verify(rendezVousRepository, never()).save(any());
    }

    @Test
    @DisplayName("Annuler un RDV change son statut à ANNULE")
    void annuler_doitChangerStatut() {
        RendezVous rdv = new RendezVous();
        rdv.setId(1L);
        rdv.setStatut(StatutRdv.PLANIFIE);
        rdv.setPatient(patient);
        rdv.setMedecin(medecin);

        when(rendezVousRepository.findById(1L)).thenReturn(Optional.of(rdv));
        when(rendezVousRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        rendezVousService.annuler(1L);

        assertThat(rdv.getStatut()).isEqualTo(StatutRdv.ANNULE);
        verify(rendezVousRepository).save(rdv);
    }
}

