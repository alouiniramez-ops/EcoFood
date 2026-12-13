package tn.ecofood.ecofood.model.interfaces;

import java.time.LocalDateTime;

/**
 * Contrat pour tout objet qui a une date limite.
 * Implémentée par OffreAlimentaire.
 */
public interface Expirable {

    /** Retourne la date limite de l'objet. */
    LocalDateTime getDateLimite();

    /** Retourne true si la date limite est dépassée. */
    boolean estExpiree();
}
