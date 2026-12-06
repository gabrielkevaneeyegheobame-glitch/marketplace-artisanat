package com.inptic.marketplace.exception;

/** Violation d'une regle de gestion (stock insuffisant, statut interdit...). Le message est affiche a l'utilisateur. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
