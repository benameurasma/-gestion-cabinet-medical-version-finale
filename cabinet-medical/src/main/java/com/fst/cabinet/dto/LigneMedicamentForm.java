package com.fst.cabinet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LigneMedicamentForm {

    @NotBlank(message = "Le nom du médicament est obligatoire")
    private String nomMedicament;

    @NotBlank(message = "La posologie est obligatoire")
    private String posologie;

    private String duree;
}

