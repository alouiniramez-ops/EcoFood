package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

/** Utilisateur actuellement connecté (un seul à la fois dans l'application de bureau). */
public final class Session {
    private static Utilisateur utilisateur;

    private Session() { }

    public static void ouvrir(Utilisateur u) {
        if (u == null) {
            throw new IllegalArgumentException("Utilisateur nul");
        }
        utilisateur = u;
    }

    public static void fermer() {
        utilisateur = null;
    }

    public static boolean estConnecte() {
        return utilisateur != null;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateur;
    }

    /** Raccourci utilisé par les écrans. */
    public static Utilisateur get() {
        return utilisateur;
    }

    /** RG01 : exige un utilisateur connecté, actif, ayant l'un des rôles donnés. */
    public static Utilisateur exiger(RoleUtilisateur... rolesAutorises) throws AccesRefuseException {
        if (utilisateur == null || !utilisateur.estActif()) {
            throw new AccesRefuseException("Vous devez être connecté pour effectuer cette action");
        }
        for (RoleUtilisateur r : rolesAutorises) {
            if (utilisateur.getRole() == r) {
                return utilisateur;
            }
        }
        throw new AccesRefuseException("Cette action n'est pas autorisée pour votre rôle");
    }
}