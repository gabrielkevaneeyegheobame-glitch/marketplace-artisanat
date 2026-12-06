package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.ImageStockee;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.repository.ImageStockeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Enregistre les images des produits dans la base de donnees, avec controle du type et de la taille.
 * (Stockage en base : le disque des hebergeurs gratuits est efface a chaque redemarrage.)
 */
@Service
public class FileStorageService {

    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long TAILLE_MAX = 2L * 1024 * 1024;

    private final ImageStockeeRepository imageRepository;

    public FileStorageService(ImageStockeeRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    /** Retourne le nom de l'image enregistree, ou null si aucun fichier n'a ete envoye. */
    public String enregistrer(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            return null;
        }
        if (fichier.getSize() > TAILLE_MAX) {
            throw new BusinessException("L'image ne doit pas dépasser 2 Mo.");
        }
        String nomOriginal = fichier.getOriginalFilename() == null ? "" : fichier.getOriginalFilename();
        int point = nomOriginal.lastIndexOf('.');
        String extension = point >= 0 ? nomOriginal.substring(point + 1).toLowerCase(Locale.ROOT) : "";
        String type = fichier.getContentType() == null ? "" : fichier.getContentType();
        if (!EXTENSIONS.contains(extension) || !type.startsWith("image/")) {
            throw new BusinessException("Format d'image non accepté (jpg, png, webp ou gif).");
        }
        String nom = UUID.randomUUID() + "." + extension;
        try {
            ImageStockee image = new ImageStockee();
            image.setNom(nom);
            image.setTypeContenu(type);
            image.setDonnees(fichier.getBytes());
            imageRepository.save(image);
        } catch (IOException e) {
            throw new BusinessException("Échec de l'enregistrement de l'image.");
        }
        return nom;
    }

    public void supprimer(String nom) {
        if (nom == null || nom.isBlank()) {
            return;
        }
        try {
            imageRepository.deleteById(nom);
        } catch (RuntimeException ignored) {
            // suppression "au mieux" : l'echec n'est pas bloquant
        }
    }
}
