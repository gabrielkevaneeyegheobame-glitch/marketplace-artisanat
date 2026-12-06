package com.inptic.marketplace.exception;

/** Un utilisateur tente de toucher a une ressource qui ne lui appartient pas. */
public class AccesRefuseException extends RuntimeException {
    public AccesRefuseException(String message) {
        super(message);
    }
}
