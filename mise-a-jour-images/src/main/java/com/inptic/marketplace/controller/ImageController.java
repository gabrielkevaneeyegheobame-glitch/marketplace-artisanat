package com.inptic.marketplace.controller;

import com.inptic.marketplace.repository.ImageStockeeRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/** Sert les images des produits enregistrees en base, sous l'adresse /uploads/{nom}. */
@RestController
public class ImageController {

    private final ImageStockeeRepository imageRepository;

    public ImageController(ImageStockeeRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    @GetMapping("/uploads/{nom:.+}")
    public ResponseEntity<byte[]> afficher(@PathVariable String nom) {
        return imageRepository.findById(nom)
                .map(image -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(image.getTypeContenu()))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                        .body(image.getDonnees()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
