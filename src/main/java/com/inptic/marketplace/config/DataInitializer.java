package com.inptic.marketplace.config;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Categorie;
import com.inptic.marketplace.entity.Commande;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.Role;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.entity.Utilisateur;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.repository.AcheteurRepository;
import com.inptic.marketplace.repository.CategorieRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import com.inptic.marketplace.repository.SousCommandeRepository;
import com.inptic.marketplace.repository.UtilisateurRepository;
import com.inptic.marketplace.repository.VendeurRepository;
import com.inptic.marketplace.service.CommandeService;
import com.inptic.marketplace.service.UtilisateurService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jeu de donnees de demonstration, insere une seule fois au premier demarrage
 * (si la table utilisateur est vide). Mot de passe de tous les comptes : Test1234
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String MOT_DE_PASSE = "Test1234";

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;
    private final VendeurRepository vendeurRepository;
    private final AcheteurRepository acheteurRepository;
    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;
    private final SousCommandeRepository sousCommandeRepository;
    private final CommandeService commandeService;

    public DataInitializer(UtilisateurRepository utilisateurRepository, UtilisateurService utilisateurService,
                           VendeurRepository vendeurRepository, AcheteurRepository acheteurRepository,
                           CategorieRepository categorieRepository, ProduitRepository produitRepository,
                           SousCommandeRepository sousCommandeRepository, CommandeService commandeService) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurService = utilisateurService;
        this.vendeurRepository = vendeurRepository;
        this.acheteurRepository = acheteurRepository;
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
        this.sousCommandeRepository = sousCommandeRepository;
        this.commandeService = commandeService;
    }

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        log.info("Premier démarrage : insertion du jeu de données de démonstration");

        utilisateurService.creerUtilisateur("Administrateur", "admin@marketplace.ga", MOT_DE_PASSE, Role.ADMIN);

        Vendeur ndong = creerVendeur("Pierre Ndong", "ndong@marketplace.ga", "Atelier Ndong",
                "Sculpteur de masques et statuettes traditionnels.", "Libreville");
        Vendeur mba = creerVendeur("Marie Mba", "mba@marketplace.ga", "Tissages et Perles Mba",
                "Vannerie, tissage de raphia et bijoux faits main.", "Lambaréné");

        Acheteur client = creerAcheteur("Jean Obame", "client@marketplace.ga", "Quartier Louis, Libreville");

        Categorie sculpture = categorie("Sculpture");
        Categorie tissage = categorie("Tissage et vannerie");
        Categorie bijoux = categorie("Bijoux");
        Categorie poterie = categorie("Poterie");
        categorie("Peinture");

        Produit masque = produit("Masque Fang Ngil", "Masque en bois sculpté à la main, patine naturelle.", 45000, 6, ndong, sculpture);
        produit("Masque Punu blanc", "Masque aux traits fins, kaolin blanc, inspiré des danses Mukudj.", 60000, 4, ndong, sculpture);
        produit("Statuette Kota Mbulu-ngulu", "Gardien de reliquaire en laiton sur âme de bois.", 38000, 8, ndong, sculpture);
        produit("Tabouret sculpté", "Tabouret d'une seule pièce, motifs géométriques.", 25000, 10, ndong, sculpture);
        Produit panier = produit("Panier en raphia", "Panier tressé, solide, idéal pour le marché.", 12000, 20, mba, tissage);
        produit("Natte tissée", "Natte en fibres végétales, 150 x 90 cm.", 18000, 12, mba, tissage);
        produit("Collier de perles", "Collier de perles colorées assemblées à la main.", 15000, 15, mba, bijoux);
        produit("Bracelet en cuivre", "Bracelet martelé, taille ajustable.", 9000, 25, mba, bijoux);
        produit("Jarre en terre cuite", "Jarre traditionnelle pour garder l'eau fraîche.", 22000, 7, mba, poterie);

        // Une commande deja livree, pour pouvoir tester les avis et les tableaux de bord
        Map<Long, Integer> contenu = new LinkedHashMap<>();
        contenu.put(masque.getId(), 1);
        contenu.put(panier.getId(), 2);
        Commande commande = commandeService.passerCommande(client, contenu, "AIRTEL_MONEY");
        commande.getSousCommandes().forEach(sc -> {
            sc.setStatut(StatutSousCommande.LIVREE);
            sousCommandeRepository.save(sc);
        });

        log.info("Comptes de démonstration (mot de passe {}) : admin@marketplace.ga, ndong@marketplace.ga, "
                + "mba@marketplace.ga, client@marketplace.ga", MOT_DE_PASSE);
    }

    private Vendeur creerVendeur(String nom, String email, String boutique, String description, String ville) {
        Utilisateur u = utilisateurService.creerUtilisateur(nom, email, MOT_DE_PASSE, Role.VENDEUR);
        Vendeur v = new Vendeur();
        v.setUtilisateur(u);
        v.setBoutique(boutique);
        v.setDescription(description);
        v.setVille(ville);
        return vendeurRepository.save(v);
    }

    private Acheteur creerAcheteur(String nom, String email, String adresse) {
        Utilisateur u = utilisateurService.creerUtilisateur(nom, email, MOT_DE_PASSE, Role.ACHETEUR);
        Acheteur a = new Acheteur();
        a.setUtilisateur(u);
        a.setAdresseLivraison(adresse);
        return acheteurRepository.save(a);
    }

    private Categorie categorie(String nom) {
        Categorie c = new Categorie();
        c.setNom(nom);
        return categorieRepository.save(c);
    }

    private Produit produit(String nom, String description, int prix, int stock, Vendeur vendeur, Categorie categorie) {
        Produit p = new Produit();
        p.setNom(nom);
        p.setDescription(description);
        p.setPrix(BigDecimal.valueOf(prix));
        p.setStock(stock);
        p.setVendeur(vendeur);
        p.setCategorie(categorie);
        return produitRepository.save(p);
    }
}
