package com.fst.cabinet.controller;

import com.fst.cabinet.dto.LigneMedicamentForm;
import com.fst.cabinet.dto.OrdonnanceForm;
import com.fst.cabinet.entity.RendezVous;
import com.fst.cabinet.service.OrdonnanceService;
import com.fst.cabinet.service.RendezVousService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.ArrayList;

@Controller
@RequestMapping("/ordonnances")
@RequiredArgsConstructor
public class OrdonnanceController {

    private final OrdonnanceService ordonnanceService;
    private final RendezVousService rendezVousService;

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("ordonnance", ordonnanceService.findById(id));
        return "ordonnances/detail";
    }

    @GetMapping("/creer/{rdvId}")
    @PreAuthorize("hasRole('MEDECIN') or hasRole('ADMIN')")
    public String formulaireCreer(@PathVariable Long rdvId, Model model) {
        RendezVous rdv = rendezVousService.findById(rdvId);

        // Vérifier si une ordonnance existe déjà
        ordonnanceService.findByRendezVousId(rdvId).ifPresent(o ->
            model.addAttribute("ordonnanceExistante", o)
        );

        OrdonnanceForm form = new OrdonnanceForm();
        form.setRendezVousId(rdvId);
        form.setDateEmission(LocalDate.now());
        form.setMedicaments(new ArrayList<>());
        form.getMedicaments().add(new LigneMedicamentForm()); // au moins une ligne

        model.addAttribute("ordonnanceForm", form);
        model.addAttribute("rdv", rdv);
        return "ordonnances/form";
    }

    @PostMapping("/sauvegarder")
    @PreAuthorize("hasRole('MEDECIN') or hasRole('ADMIN')")
    public String sauvegarder(@Valid @ModelAttribute("ordonnanceForm") OrdonnanceForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("rdv", rendezVousService.findById(form.getRendezVousId()));
            return "ordonnances/form";
        }
        try {
            var ordonnance = ordonnanceService.save(form);
            ra.addFlashAttribute("succes", "Ordonnance enregistrée avec succès !");
            return "redirect:/ordonnances/" + ordonnance.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/ordonnances/creer/" + form.getRendezVousId();
        }
    }
}

