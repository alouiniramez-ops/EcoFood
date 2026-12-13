package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

/** Valide les commerçants (F14), suspend ou réactive les comptes, modère les offres (F15). */
public class Administrateur extends Utilisateur {

    public Administrateur(String email, String motDePasse) {
        super(email, motDePasse, null, null);
    }

    public Administrateur(String email, String motDePasse, String telephone) {
        super(email, motDePasse, telephone, null);
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.ADMINISTRATEUR;
    }

    @Override
    public String getNomAffiche() {
        return "Administrateur";
    }

    /** D06 : un commerçant ne publie qu'après cette validation. */
    public void autoriser(Commercant c) {
        exiger(c, "commerçant").setAutorise(true);
    }

    public void retirerAutorisation(Commercant c) {
        exiger(c, "commerçant").setAutorise(false);
    }

    public void suspendre(Utilisateur u) {
        verifierCible(u);
        u.suspendre();
    }

    public void reactiver(Utilisateur u) {
        verifierCible(u);
        u.activer();
    }

    /** RG23 : une offre retirée par modération disparaît du catalogue. */
    public void modererOffre(OffreAlimentaire offre) {
        exiger(offre, "offre").retirer();
    }

    private void verifierCible(Utilisateur u) {
        exiger(u, "utilisateur");
        if (u == this) {
            throw new IllegalArgumentException("Un administrateur ne peut pas modifier son propre compte");
        }
    }

    private static <T> T exiger(T objet, String nom) {
        if (objet == null) {
            throw new IllegalArgumentException("Le " + nom + " est obligatoire");
        }
        return objet;
    }
}