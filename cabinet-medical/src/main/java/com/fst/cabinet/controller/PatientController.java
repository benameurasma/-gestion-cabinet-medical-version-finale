package com.fst.cabinet.controller;

import com.fst.cabinet.dto.PatientForm;
import com.fst.cabinet.service.OrdonnanceService;
import com.fst.cabinet.service.PatientService;
import com.fst.cabinet.service.RendezVousService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final RendezVousService rendezVousService;
    private final OrdonnanceService ordonnanceService;

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("patients", patientService.search(q));
        model.addAttribute("q", q);
        return "patients/list";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveauPatient(Model model) {
        model.addAttribute("patientForm", new PatientForm());
        model.addAttribute("titre", "Nouveau Patient");
        return "patients/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("patientForm") PatientForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("titre", form.getId() == null ? "Nouveau Patient" : "Modifier Patient");
            return "patients/form";
        }
        try {
            patientService.save(form);
            ra.addFlashAttribute("succes", "Patient enregistré avec succès !");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/patients";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        model.addAttribute("patientForm", patientService.toForm(patientService.findById(id)));
        model.addAttribute("titre", "Modifier Patient");
        return "patients/form";
    }

    @PostMapping("/{id}/delete")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            patientService.deleteById(id);
            ra.addFlashAttribute("succes", "Patient supprimé.");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer ce patient (RDV liés).");
        }
        return "redirect:/patients";
    }

    @GetMapping("/{id}/fiche")
    public String fiche(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patientService.findById(id));
        model.addAttribute("rdvList", rendezVousService.findByPatient(id));
        model.addAttribute("ordonnances", ordonnanceService.findByPatient(id));
        return "patients/fiche";
    }
}

