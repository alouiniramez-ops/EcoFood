package tn.ecofood.ecofood.ui;

import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.service.Session;

/** Navigation entre les écrans. */
public final class Navigation {

    private Navigation() {
    }

    /** Écran d'accueil selon le rôle (catalogue adapté, RG04). */
    public static void accueil(Utilisateur u) {
        RoleUtilisateur role = u.getRole();
        if (role == RoleUtilisateur.CLIENT || role == RoleUtilisateur.ASSOCIATION) {
            MainApp.changerEcran("catalogue.fxml");
        } else if (role == RoleUtilisateur.COMMERCANT) {
            MainApp.changerEcran("espace-commercant.fxml");
        } else {
            MainApp.changerEcran("admin.fxml");
        }
    }

    public static void deconnexion() {
        Session.deconnecter();
        MainApp.changerEcran("connexion.fxml");
    }
}
