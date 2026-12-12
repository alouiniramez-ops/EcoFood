package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalTime;
import java.util.ArrayList;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.CompteNonAutoriseException;
import tn.ecofood.ecofood.exception.TypeOffreIncompatibleException;

/**
 * Niveau 2 de la hiérarchie. Abstraite : un commerçant est toujours d'un type précis
 * (GrandeSurface ou CommercantReservable). Il ne publie qu'après validation par
 * l'administrateur (D06).
 */
public abstract class Commercant extends Utilisateur {
    private String nomEtablissement;
    private LocalTime heureOuverture;
    private LocalTime heureFermeture;
    private boolean autorise;
    private final ArrayList<OffreAlimentaire> offres = new ArrayList<OffreAlimentaire>();

    protected Commercant(String email, String motDePasse, String telephone, Localisation localisation,
                         String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture) {
        super(email, motDePasse, telephone, localisation);
        if (nomEtablissement == null || nomEtablissement.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'établissement est obligatoire");
        }
        if (localisation == null) {
            throw new IllegalArgumentException("La localisation du commerce est obligatoire");
        }
        if (heureOuverture == null || heureFermeture == null) {
            throw new IllegalArgumentException("Les horaires sont obligatoires");
        }
        this.nomEtablissement = nomEtablissement.trim();
        this.heureOuverture = heureOuverture;
        this.heureFermeture = heureFermeture;
        this.autorise = false;
    }

    /** RG03 / RG10 / RG11 : ce commerçant peut-il publier ce type d'offre ? */
    public abstract boolean peutPublier(OffreAlimentaire offre);

    public abstract TypeEtablissement getTypeEtablissement();

    /** F10 : publie une offre après avoir contrôlé le compte, le propriétaire et le type. */
    public void publier(OffreAlimentaire offre)
            throws CompteNonAutoriseException, TypeOffreIncompatibleException {
        if (offre == null) {
            throw new IllegalArgumentException("Offre nulle");
        }
        if (!estActif()) {
            throw new CompteNonAutoriseException("Votre compte n'est pas actif");
        }
        if (!autorise) {
            throw new CompteNonAutoriseException("Votre compte commerçant n'a pas encore été validé par l'administrateur");
        }
        if (offre.getCommercant() != this) {
            throw new IllegalArgumentException("Cette offre appartient à un autre commerçant");
        }
        if (!peutPublier(offre)) {
            throw new TypeOffreIncompatibleException("Un(e) " + getTypeEtablissement()
                    + " ne peut pas publier ce type d'offre");
        }
        if (!offres.contains(offre)) {
            offres.add(offre);
        }
    }

    /** F10 : retire une de ses offres (RG23). */
    public void retirerOffre(OffreAlimentaire offre) throws AccesRefuseException {
        if (offre == null || offre.getCommercant() != this) {
            throw new AccesRefuseException("Vous ne pouvez retirer que vos propres offres");
        }
        offre.retirer();
    }

    /** Gère aussi les horaires qui passent minuit (ex. 18:00 -> 02:00). */
    public boolean estOuvertA(LocalTime h) {
        if (h == null) {
            return false;
        }
        if (!heureOuverture.isAfter(heureFermeture)) {
            return !h.isBefore(heureOuverture) && !h.isAfter(heureFermeture);
        }
        return !h.isBefore(heureOuverture) || !h.isAfter(heureFermeture);
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.COMMERCANT;
    }

    @Override
    public String getNomAffiche() {
        return nomEtablissement;
    }

    /** Réservé à l'Administrateur (même package) : encapsulation. */
    void setAutorise(boolean autorise) {
        this.autorise = autorise;
    }

    public boolean isAutorise() { return autorise; }

    public ArrayList<OffreAlimentaire> getOffres() {
        return new ArrayList<OffreAlimentaire>(offres);
    }

    public void setNomEtablissement(String n) {
        if (n == null || n.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'établissement est obligatoire");
        }
        this.nomEtablissement = n.trim();
    }

    public void definirHoraires(LocalTime ouverture, LocalTime fermeture) {
        if (ouverture == null || fermeture == null) {
            throw new IllegalArgumentException("Les horaires sont obligatoires");
        }
        this.heureOuverture = ouverture;
        this.heureFermeture = fermeture;
    }

    public String getNomEtablissement() { return nomEtablissement; }
    public LocalTime getHeureOuverture() { return heureOuverture; }
    public LocalTime getHeureFermeture() { return heureFermeture; }
}
