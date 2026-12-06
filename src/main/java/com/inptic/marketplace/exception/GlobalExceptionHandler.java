package com.inptic.marketplace.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Gestion centralisee des erreurs (exigence S5) : une seule page "error" personnalisee. */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ModelAndView metier(BusinessException ex) {
        return vue(HttpStatus.BAD_REQUEST, "Opération impossible", ex.getMessage());
    }

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public ModelAndView introuvable(Exception ex) {
        return vue(HttpStatus.NOT_FOUND, "Page introuvable", "La ressource demandée n'existe pas.");
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ModelAndView refuse(AccesRefuseException ex) {
        return vue(HttpStatus.FORBIDDEN, "Accès refusé", ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView tropGros(MaxUploadSizeExceededException ex) {
        return vue(HttpStatus.BAD_REQUEST, "Fichier trop volumineux", "L'image ne doit pas dépasser 2 Mo.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView inattendue(Exception ex) throws Exception {
        // Les exceptions de securite doivent continuer vers Spring Security.
        if (ex instanceof org.springframework.security.access.AccessDeniedException
                || ex instanceof org.springframework.security.core.AuthenticationException) {
            throw ex;
        }
        log.error("Erreur inattendue", ex);
        return vue(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne",
                "Une erreur inattendue s'est produite. Veuillez réessayer.");
    }

    private ModelAndView vue(HttpStatus statut, String titre, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(statut);
        mav.addObject("titre", titre);
        mav.addObject("message", message);
        mav.addObject("statut", statut.value());
        return mav;
    }
}
