package com.inptic.marketplace.controller;

import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.service.CategorieService;
import com.inptic.marketplace.service.DashboardService;
import com.inptic.marketplace.service.JournalService;
import com.inptic.marketplace.service.UtilisateurService;
import com.inptic.marketplace.util.UrlUtil;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Espace de l'administrateur : indicateurs, utilisateurs, categories et journal. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final UtilisateurService utilisateurService;
    private final CategorieService categorieService;
    private final JournalService journalService;

    public AdminController(DashboardService dashboardService, UtilisateurService utilisateurService,
                           CategorieService categorieService, JournalService journalService) {
        this.dashboardService = dashboardService;
        this.utilisateurService = utilisateurService;
        this.categorieService = categorieService;
        this.journalService = journalService;
    }

    @GetMapping
    public String tableauDeBord(Model model) {
        model.addAttribute("stats", dashboardService.statsAdmin());
        return "admin/dashboard";
    }

    @GetMapping("/utilisateurs")
    public String utilisateurs(@RequestParam(defaultValue = "") String q,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", utilisateurService.rechercher(q.trim(), page));
        model.addAttribute("q", q);
        model.addAttribute("base", "/admin/utilisateurs");
        model.addAttribute("qs", UrlUtil.queryString("q", q));
        return "admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/basculer")
    public String basculer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            utilisateurService.basculerActivation(id, auth.getName());
            ra.addFlashAttribute("succes", "Compte mis à jour.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categorieService.lister());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String ajouterCategorie(@RequestParam String nom, RedirectAttributes ra) {
        try {
            categorieService.creer(nom);
            ra.addFlashAttribute("succes", "Catégorie ajoutée.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/supprimer")
    public String supprimerCategorie(@PathVariable Long id, RedirectAttributes ra) {
        try {
            categorieService.supprimer(id);
            ra.addFlashAttribute("succes", "Catégorie supprimée.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/journal")
    public String journal(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", journalService.lister(page));
        model.addAttribute("base", "/admin/journal");
        model.addAttribute("qs", "");
        return "admin/journal";
    }
}
