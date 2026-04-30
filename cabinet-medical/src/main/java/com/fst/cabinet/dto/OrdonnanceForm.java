package com.fst.cabinet.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrdonnanceForm {

    private Long rendezVousId;

    @NotNull(message = "La date d'émission est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateEmission;

    private String observations;

    @Valid
    @Builder.Default
    private List<LigneMedicamentForm> medicaments = new ArrayList<>();
}

