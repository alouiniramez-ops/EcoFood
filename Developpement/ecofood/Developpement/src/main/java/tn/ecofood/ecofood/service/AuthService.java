package tn.ecofood.ecofood.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import tn.ecofood.ecofood.model.enums.StatutCompte;
import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.CompteNonAutoriseException;
import tn.ecofood.ecofood.exception.ValidationException;
import tn.ecofood.ecofood.model.utilisateur.AssociationCaritative;
import tn.ecofood.ecofood.model.utilisateur.Boulangerie;
import tn.ecofood.ecofood.model.utilisateur.Client;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Localisation;
import tn.ecofood.ecofood.model.utilisateur.Patisserie;
import tn.ecofood.ecofood.model.utilisateur.Restaurant;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

/**
 * Inscription et connexion (F1). La liste des utilisateurs est fournie par l'appelant
 * (DataStore) ; sans argument, le service garde sa propre liste.
 */
public class AuthService {
    private final List<Utilisateur> utilisateurs;

    public AuthService() {
        this(new ArrayList<Utilisateur>());
    }

    public AuthService(List<Utilisateur> utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // ---------- inscription ----------
    public Client inscrireClient(String email, String motDePasse, String telephone, Localisation loc,
                                 String nom, String prenom) throws ValidationException {
        verifierEmailLibre(email);
        try {
            return (Client) enregistrer(new Client(email, motDePasse, telephone, loc, nom, prenom));
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    public AssociationCaritative inscrireAssociation(String email, String motDePasse, String telephone,
            Localisation loc, String nom, String identifiantAssociatif, String responsable)
            throws ValidationException {
        verifierEmailLibre(email);
        try {
            return (AssociationCaritative) enregistrer(new AssociationCaritative(email, motDePasse, telephone,
                    loc, nom, identifiantAssociatif, responsable));
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    /** Le compte est créé actif mais non validé : l'administrateur devra l'autoriser (D06). */
    public Commercant inscrireCommercant(TypeEtablissement type, String email, String motDePasse,
            String telephone, Localisation loc, String nomEtablissement, LocalTime ouverture,
            LocalTime fermeture, boolean universitaire) throws ValidationException {
        if (type == null) {
            throw new ValidationException("Le type d'établissement est obligatoire");
        }
        verifierEmailLibre(email);
        try {
            Commercant c;
            switch (type) {
                case RESTAURANT:
                    c = new Restaurant(email, motDePasse, telephone, loc, nomEtablissement, ouverture,
                            fermeture, universitaire);
                    break;
                case PATISSERIE:
                    c = new Patisserie(email, motDePasse, telephone, loc, nomEtablissement, ouverture, fermeture);
                    break;
                case BOULANGERIE:
                    c = new Boulangerie(email, motDePasse, telephone, loc, nomEtablissement, ouverture, fermeture);
                    break;
                default:
                    c = new GrandeSurface(email, motDePasse, telephone, loc, nomEtablissement, ouverture, fermeture);
                    break;
            }
            return (Commercant) enregistrer(c);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    /** Ajoute un utilisateur déjà construit (données de test). RG02 : un e-mail = un compte. */
    public Utilisateur enregistrer(Utilisateur u) throws ValidationException {
        if (u == null) {
            throw new ValidationException("Utilisateur nul");
        }
        verifierEmailLibre(u.getEmail());
        utilisateurs.add(u);
        return u;
    }

    // ---------- connexion ----------
    public Utilisateur connecter(String email, String motDePasse)
            throws AccesRefuseException, CompteNonAutoriseException {
        Utilisateur u = trouverParEmail(email);
        // même message pour e-mail inconnu et mauvais mot de passe : on ne révèle pas si le compte existe
        if (u == null || !u.verifierMotDePasse(motDePasse)) {
            throw new AccesRefuseException("E-mail ou mot de passe incorrect");
        }
        if (!u.estActif()) {                                   // RG01 / RG22
            String motif = (u.getStatut() == StatutCompte.SUSPENDU) ? "suspendu" : "inactif";
            throw new CompteNonAutoriseException("Ce compte est " + motif);
        }
        Session.ouvrir(u);
        return u;
    }

    public void deconnecter() {
        Session.fermer();
    }

    public Utilisateur trouverParEmail(String email) {
        if (email == null) {
            return null;
        }
        String cherche = email.trim().toLowerCase();
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equals(cherche)) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<Utilisateur> getUtilisateurs() {
        return new ArrayList<Utilisateur>(utilisateurs);
    }

    private void verifierEmailLibre(String email) throws ValidationException {
        if (trouverParEmail(email) != null) {
            throw new ValidationException("Cette adresse e-mail est déjà utilisée");
        }
    }
}
