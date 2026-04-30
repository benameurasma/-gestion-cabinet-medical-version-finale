package com.fst.cabinet.controller;

import com.fst.cabinet.dto.RendezVousForm;
import com.fst.cabinet.entity.StatutRdv;
import com.fst.cabinet.service.MedecinService;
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
@RequestMapping("/rendez-vous")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService rendezVousService;
    private final PatientService patientService;
    private final MedecinService medecinService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("rdvList", rendezVousService.findAll());
        return "rendez-vous/list";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(@RequestParam(required = false) Long patientId, Model model) {
        RendezVousForm form = new RendezVousForm();
        if (patientId != null) form.setPatientId(patientId);
        model.addAttribute("rdvForm", form);
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("medecins", medecinService.findActifs());
        model.addAttribute("statuts", StatutRdv.values());
        model.addAttribute("titre", "Nouveau Rendez-vous");
        return "rendez-vous/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("rdvForm") RendezVousForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.findAll());
            model.addAttribute("medecins", medecinService.findActifs());
            model.addAttribute("statuts", StatutRdv.values());
            model.addAttribute("titre", form.getId() == null ? "Nouveau Rendez-vous" : "Modifier Rendez-vous");
            return "rendez-vous/form";
        }
        try {
            rendezVousService.save(form);
            ra.addFlashAttribute("succes", "Rendez-vous enregistré avec succès !");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/rendez-vous/nouveau";
        }
        return "redirect:/rendez-vous";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        model.addAttribute("rdvForm", rendezVousService.toForm(rendezVousService.findById(id)));
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("medecins", medecinService.findActifs());
        model.addAttribute("statuts", StatutRdv.values());
        model.addAttribute("titre", "Modifier Rendez-vous");
        return "rendez-vous/form";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        rendezVousService.annuler(id);
        ra.addFlashAttribute("succes", "Rendez-vous annulé.");
        return "redirect:/rendez-vous";
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id, RedirectAttributes ra) {
        rendezVousService.terminer(id);
        ra.addFlashAttribute("succes", "Rendez-vous marqué comme terminé.");
        return "redirect:/rendez-vous";
    }
}

