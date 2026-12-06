package com.inptic.marketplace.controller;

import com.inptic.marketplace.dto.InscriptionDto;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;

    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inscription")
    public String formulaire(Model model) {
        model.addAttribute("inscriptionDto", new InscriptionDto());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("inscriptionDto") InscriptionDto dto,
                           BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "inscription";
        }
        try {
            utilisateurService.inscrire(dto);
        } catch (BusinessException e) {
            result.reject("inscription", e.getMessage());
            return "inscription";
        }
        ra.addFlashAttribute("succes", "Compte créé avec succès. Vous pouvez vous connecter.");
        return "redirect:/login";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse(Model model) {
        model.addAttribute("statut", 403);
        model.addAttribute("titre", "Accès refusé");
        model.addAttribute("message", "Vous n'avez pas le droit d'accéder à cette page.");
        return "error";
    }
}
