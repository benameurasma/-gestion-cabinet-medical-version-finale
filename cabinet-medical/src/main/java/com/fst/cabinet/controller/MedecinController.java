package com.fst.cabinet.controller;

import com.fst.cabinet.dto.MedecinForm;
import com.fst.cabinet.service.MedecinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medecins")
@RequiredArgsConstructor
public class MedecinController {

    private final MedecinService medecinService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("medecins", medecinService.findAll());
        return "medecins/list";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        model.addAttribute("medecinForm", new MedecinForm());
        model.addAttribute("titre", "Nouveau Médecin");
        return "medecins/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("medecinForm") MedecinForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("titre", form.getId() == null ? "Nouveau Médecin" : "Modifier Médecin");
            return "medecins/form";
        }
        try {
            medecinService.save(form);
            ra.addFlashAttribute("succes", "Médecin enregistré avec succès !");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/medecins";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        model.addAttribute("medecinForm", medecinService.toForm(medecinService.findById(id)));
        model.addAttribute("titre", "Modifier Médecin");
        return "medecins/form";
    }

    @PostMapping("/{id}/delete")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            medecinService.deleteById(id);
            ra.addFlashAttribute("succes", "Médecin supprimé.");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Impossible de supprimer ce médecin (RDV liés).");
        }
        return "redirect:/medecins";
    }
}

