package com.inptic.marketplace.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class UrlUtil {

    private UrlUtil() {
    }

    /** Construit "&cle=valeur&..." en ignorant les valeurs vides (utilise par la pagination). */
    public static String queryString(Object... clesValeurs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < clesValeurs.length; i += 2) {
            Object valeur = clesValeurs[i + 1];
            if (valeur == null || valeur.toString().isBlank()) {
                continue;
            }
            sb.append('&').append(clesValeurs[i]).append('=')
              .append(URLEncoder.encode(valeur.toString(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
