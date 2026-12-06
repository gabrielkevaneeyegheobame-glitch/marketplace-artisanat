package com.inptic.marketplace.service;

import com.inptic.marketplace.dto.InscriptionDto;
import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Role;
import com.inptic.marketplace.entity.Utilisateur;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.exception.AccesRefuseException;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.exception.ResourceNotFoundException;
import com.inptic.marketplace.repository.AcheteurRepository;
import com.inptic.marketplace.repository.UtilisateurRepository;
import com.inptic.marketplace.repository.VendeurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final VendeurRepository vendeurRepository;
    private final AcheteurRepository acheteurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journal;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, VendeurRepository vendeurRepository,
                              AcheteurRepository acheteurRepository, PasswordEncoder passwordEncoder,
                              JournalService journal) {
        this.utilisateurRepository = utilisateurRepository;
        this.vendeurRepository = vendeurRepository;
        this.acheteurRepository = acheteurRepository;
        this.passwordEncoder = passwordEncoder;
        this.journal = journal;
    }

    /** Appele par Spring Security au moment de la connexion. */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = utilisateurRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu"));
        return User.builder()
                .username(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())
                .disabled(!u.isActif())
                .build();
    }

    @Transactional
    public void inscrire(InscriptionDto dto) {
        if (!dto.getMotDePasse().equals(dto.getConfirmation())) {
            throw new BusinessException("Les mots de passe ne correspondent pas.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new BusinessException("Un compte existe déjà avec cet e-mail.");
        }
        if (dto.getRole() != Role.VENDEUR && dto.getRole() != Role.ACHETEUR) {
            throw new BusinessException("Type de compte invalide.");
        }
        if (dto.getRole() == Role.VENDEUR && (dto.getBoutique() == null || dto.getBoutique().isBlank())) {
            throw new BusinessException("Le nom de la boutique est obligatoire pour un vendeur.");
        }

        Utilisateur u = new Utilisateur();
        u.setNom(dto.getNom().trim());
        u.setEmail(email);
        u.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        u.setRole(dto.getRole());
        utilisateurRepository.save(u);

        if (dto.getRole() == Role.VENDEUR) {
            Vendeur v = new Vendeur();
            v.setUtilisateur(u);
            v.setBoutique(dto.getBoutique().trim());
            v.setDescription(dto.getDescription());
            v.setVille(dto.getVille());
            v.setTelephone(dto.getTelephone());
            vendeurRepository.save(v);
        } else {
            Acheteur a = new Acheteur();
            a.setUtilisateur(u);
            a.setAdresseLivraison(dto.getAdresseLivraison());
            a.setTelephone(dto.getTelephone());
            acheteurRepository.save(a);
        }
        journal.log("Inscription du compte " + email + " (" + dto.getRole() + ")");
    }

    /** Cree un utilisateur sans passer par le formulaire (jeu de donnees de demonstration). */
    @Transactional
    public Utilisateur creerUtilisateur(String nom, String email, String motDePasse, Role role) {
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setEmail(email.toLowerCase());
        u.setMotDePasse(passwordEncoder.encode(motDePasse));
        u.setRole(role);
        return utilisateurRepository.save(u);
    }

    public Vendeur vendeurDe(String email) {
        return vendeurRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new AccesRefuseException("Ce compte n'est pas un compte vendeur."));
    }

    public Acheteur acheteurDe(String email) {
        return acheteurRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new AccesRefuseException("Ce compte n'est pas un compte acheteur."));
    }

    public Page<Utilisateur> rechercher(String q, int page) {
        return utilisateurRepository.findByNomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                q, q, PageRequest.of(Math.max(page, 0), 10, Sort.by("id").descending()));
    }

    @Transactional
    public void basculerActivation(Long id, String emailCourant) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (u.getEmail().equalsIgnoreCase(emailCourant)) {
            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        u.setActif(!u.isActif());
        journal.log((u.isActif() ? "Activation" : "Désactivation") + " du compte " + u.getEmail());
    }

    public long compter() {
        return utilisateurRepository.count();
    }
}
