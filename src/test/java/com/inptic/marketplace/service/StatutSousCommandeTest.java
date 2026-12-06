package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.StatutSousCommande;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatutSousCommandeTest {

    @Test
    void cycleNormal_estAutorise() {
        assertTrue(StatutSousCommande.EN_ATTENTE.peutPasserA(StatutSousCommande.EXPEDIEE));
        assertTrue(StatutSousCommande.EXPEDIEE.peutPasserA(StatutSousCommande.LIVREE));
        assertTrue(StatutSousCommande.EN_ATTENTE.peutPasserA(StatutSousCommande.ANNULEE));
    }

    @Test
    void retourEnArriere_estInterdit() {
        assertFalse(StatutSousCommande.EXPEDIEE.peutPasserA(StatutSousCommande.EN_ATTENTE));
        assertFalse(StatutSousCommande.LIVREE.peutPasserA(StatutSousCommande.EXPEDIEE));
    }

    @Test
    void statutsFinaux_sontVerrouilles() {
        assertTrue(StatutSousCommande.LIVREE.suivants().isEmpty());
        assertTrue(StatutSousCommande.ANNULEE.suivants().isEmpty());
    }
}
