package com.inptic.marketplace.service;

import com.inptic.marketplace.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Enregistre les images des produits sur le disque, avec controle du type et de la taille. */
@Service
public class FileStorageService {

    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long TAILLE_MAX = 2L * 1024 * 1024;

    private final Path dossier;

    public FileStorageService(@Value("${marketplace.upload-dir:uploads}") String dossier) {
        this.dossier = Paths.get(dossier).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.dossier);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de créer le dossier d'upload", e);
        }
    }

    public Path getDossier() {
        return dossier;
    }

    /** Retourne le nom du fichier enregistre, ou null si aucun fichier n'a ete envoye. */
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
        try (InputStream in = fichier.getInputStream()) {
            Files.copy(in, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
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
            Files.deleteIfExists(dossier.resolve(nom).normalize());
        } catch (IOException ignored) {
            // suppression "au mieux" : l'echec n'est pas bloquant
        }
    }
}
