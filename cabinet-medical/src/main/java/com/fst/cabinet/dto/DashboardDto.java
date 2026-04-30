package com.fst.cabinet.dto;

import com.fst.cabinet.entity.RendezVous;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardDto {
    private List<RendezVous> rdvDuJour;
    private List<RendezVous> rdvDeLaSemaine;
    private long totalPatients;
    private long totalMedecins;
    private long rdvPlanifies;
    private long rdvTermines;
}

