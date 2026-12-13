package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutCompte;
import tn.ecofood.ecofood.util.PasswordUtil;

/**
 * Racine de la hiérarchie des utilisateurs (niveau 1 de
 * Utilisateur -> Commercant -> CommercantReservable -> Restaurant).
 * Abstraite : un utilisateur a toujours un rôle précis.
 * Le mot de passe n'est jamais conservé en clair, seulement son empreinte (NF3).
 */
public abstract class Utilisateur {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEPHONE = Pattern.compile("^[+0-9 ]{8,15}$");

    private final UUID id;
    private final String email;
    private final String motDePasseHash;
    private String telephone;
    private Localisation localisation;
    private StatutCompte statut;
    private final LocalDateTime dateCreation;

    protected Utilisateur(String email, String motDePasse, String telephone, Localisation localisation) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Adresse e-mail invalide");
        }
        if (!PasswordUtil.estValide(motDePasse)) {      // RG02
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins " + PasswordUtil.LONGUEUR_MIN + " caractères");
        }
        this.id = UUID.randomUUID();
        this.email = email.trim().toLowerCase();
        this.motDePasseHash = PasswordUtil.hacher(motDePasse);
        this.telephone = verifierTelephone(telephone);
        this.localisation = localisation;
        this.statut = StatutCompte.ACTIF;
        this.dateCreation = LocalDateTime.now();
    }

    /** Polymorphisme : chaque sous-classe donne son rôle. */
    public abstract RoleUtilisateur getRole();

    /** Polymorphisme : nom montré dans l'interface (prénom + nom, établissement, ...). */
    public abstract String getNomAffiche();

    public boolean verifierMotDePasse(String motDePasse) {
        return PasswordUtil.verifier(motDePasse, motDePasseHash);
    }

    public boolean estActif() { return statut == StatutCompte.ACTIF; }
    public void activer() { statut = StatutCompte.ACTIF; }
    public void desactiver() { statut = StatutCompte.INACTIF; }
    public void suspendre() { statut = StatutCompte.SUSPENDU; }

    public void modifierContact(String telephone, Localisation localisation) {
        this.telephone = verifierTelephone(telephone);
        this.localisation = localisation;
    }

    private static String verifierTelephone(String tel) {
        if (tel == null || tel.isBlank()) {
            return "";
        }
        if (!TELEPHONE.matcher(tel.trim()).matches()) {
            throw new IllegalArgumentException("Numéro de téléphone invalide");
        }
        return tel.trim();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public Localisation getLocalisation() { return localisation; }
    public StatutCompte getStatut() { return statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }

    @Override
    public String toString() {
        return "[" + getRole() + "] " + getNomAffiche() + " <" + email + ">";
    }
}
