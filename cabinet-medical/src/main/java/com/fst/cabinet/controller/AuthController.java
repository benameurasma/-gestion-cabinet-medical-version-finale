package com.fst.cabinet.controller;

import com.fst.cabinet.dto.InscriptionForm;
import com.fst.cabinet.service.InscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final InscriptionService inscriptionService;

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("inscriptionForm", new InscriptionForm());
        return "auth/login";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("inscriptionForm") InscriptionForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            // Rester sur la page login avec l'onglet inscription ouvert
            model.addAttribute("inscriptionActive", true);
            return "auth/login";
        }
        try {
            inscriptionService.inscrire(form);
            ra.addFlashAttribute("succes", "Inscription réussie ! Connectez-vous.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("erreurInscription", e.getMessage());
            model.addAttribute("inscriptionActive", true);
            return "auth/login";
        }
    }

    @GetMapping("/erreur/403")
    public String accesDenied() {
        return "error/403";
    }
}
