package com.fst.cabinet.service;

import com.fst.cabinet.dto.DashboardDto;
import com.fst.cabinet.entity.StatutRdv;
import com.fst.cabinet.repository.RendezVousRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final RendezVousRepository rendezVousRepository;
    private final PatientService patientService;
    private final MedecinService medecinService;

    public DashboardDto getDashboard() {
        LocalDateTime maintenant = LocalDateTime.now();

        // Début et fin de la journée
        LocalDateTime debutJour = maintenant.toLocalDate().atStartOfDay();
        LocalDateTime finJour = debutJour.plusDays(1);

        // Début et fin de la semaine
        LocalDateTime debutSemaine = maintenant.toLocalDate()
                .with(WeekFields.of(Locale.FRANCE).dayOfWeek(), 1)
                .atStartOfDay();
        LocalDateTime finSemaine = debutSemaine.plusDays(7);

        return DashboardDto.builder()
                .rdvDuJour(rendezVousRepository.findByDateHeureBetweenOrderByDateHeure(debutJour, finJour))
                .rdvDeLaSemaine(rendezVousRepository.findByDateHeureBetweenOrderByDateHeure(debutSemaine, finSemaine))
                .totalPatients(patientService.count())
                .totalMedecins(medecinService.count())
                .rdvPlanifies(rendezVousRepository.countByStatut(StatutRdv.PLANIFIE))
                .rdvTermines(rendezVousRepository.countByStatut(StatutRdv.TERMINE))
                .build();
    }
}

