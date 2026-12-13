package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.dao.OffreDAO;
import tn.ecofood.ecofood.dao.ProduitDAO;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.CompteNonAutoriseException;
import tn.ecofood.ecofood.exception.TypeOffreIncompatibleException;
import tn.ecofood.ecofood.exception.ValidationException;
import tn.ecofood.ecofood.model.enums.TypeOffre;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreDon;
import tn.ecofood.ecofood.model.offre.OffrePromotionReservable;
import tn.ecofood.ecofood.model.offre.ProduitAlimentaire;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Publication et gestion des offres par le commerçant (UC02). */
public class OffreService {

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final OffreDAO offreDAO = new OffreDAO();

    /** Publication d'une offre : suit le diagramme de séquence UC02. */
    public OffreAlimentaire publier(Commercant commercant, DonneesOffre d)
            throws CompteNonAutoriseException,
            TypeOffreIncompatibleException,
            ValidationException,
            AccesRefuseException {

        verifierRole(commercant);

        if (d.getTitre() == null || d.getTitre().trim().isEmpty()
                || d.getNomProduit() == null
                || d.getNomProduit().trim().isEmpty()) {
            throw new ValidationException(
                    "Le titre et le produit sont obligatoires.");
        }

        ProduitAlimentaire produit = produitDAO.trouverOuCreer(
                d.getNomProduit().trim(),
                d.getCategorie(),
                d.getPoidsUnitaireKg());

        OffreAlimentaire offre = construireOffre(commercant, produit, d);

        if (!commercant.peutPublier(offre)) {
            throw new TypeOffreIncompatibleException(
                    "Ce type d'offre n'est pas permis pour votre commerce.");
        }

        valider(offre);
        commercant.publier(offre);
        offreDAO.enregistrer(offre);

        return offre;
    }

    /** Modification par le commerçant propriétaire. */
    public void modifier(Commercant commercant,
                         OffreAlimentaire offre,
                         String titre,
                         String description,
                         BigDecimal prixReduit)
            throws AccesRefuseException, ValidationException {

        if (offre.getCommercant() != commercant) {
            throw new AccesRefuseException(
                    "Cette offre n'appartient pas à votre commerce.");
        }

        BigDecimal nouveauPrix = offre.getPrixReduit();

        if (offre instanceof OffrePromotionReservable
                && prixReduit != null) {
            nouveauPrix = prixReduit;
        }

        if (offre instanceof OffrePromotionReservable
                && (nouveauPrix.signum() <= 0
                || nouveauPrix.compareTo(offre.getPrixInitial()) >= 0)) {
            throw new ValidationException(
                    "Le prix réduit doit être compris entre 0 et le prix initial (RG07).");
        }

        try {
            offre.modifier(titre, description,
                    nouveauPrix, offre.getDateLimite());
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    /** Retrait d'une offre par son commerçant (D05). */
    public void retirer(Commercant commercant, OffreAlimentaire offre)
            throws AccesRefuseException {

        if (offre.getCommercant() != commercant) {
            throw new AccesRefuseException(
                    "Cette offre n'appartient pas à votre commerce.");
        }

        offre.retirer();
    }

    private void verifierRole(Commercant c)
            throws CompteNonAutoriseException {

        if (!c.estActif() || !c.isAutorise()) {
            throw new CompteNonAutoriseException(
                    "Votre compte n'est pas encore autorisé par l'administrateur.");
        }
    }

    /** Polymorphisme selon le type d'offre et de commerçant. */
    private OffreAlimentaire construireOffre(
            Commercant c,
            ProduitAlimentaire produit,
            DonneesOffre d)
            throws TypeOffreIncompatibleException, ValidationException {

        if (d.getType() == null
                || d.getCategorie() == null
                || d.getPrixInitial() == null) {
            throw new ValidationException(
                    "Données incomplètes : remplissez tous les champs obligatoires.");
        }

        LocalDateTime debut = LocalDateTime.now();
        LocalDateTime fin = debut.plusHours(d.getDureeHeures());

        try {
            if (d.getType() == TypeOffre.PROMOTION_GRANDE_SURFACE) {

                if (!(c instanceof GrandeSurface)) {
                    throw new TypeOffreIncompatibleException(
                            "Seule une grande surface publie une promotion magasin.");
                }

                return new PromotionGrandeSurface(
                        d.getTitre(),
                        d.getDescription(),
                        produit,
                        (GrandeSurface) c,
                        d.getPrixInitial(),
                        d.getPrixReduitOuTaux(),
                        d.getQuantite(),
                        fin);
            }

            if (!(c instanceof CommercantReservable)) {
                throw new TypeOffreIncompatibleException(
                        "Une grande surface publie uniquement des promotions magasin (RG11).");
            }

            CommercantReservable cr = (CommercantReservable) c;

            if (d.getType() == TypeOffre.DON) {
                return new OffreDon(
                        d.getTitre(),
                        d.getDescription(),
                        produit,
                        cr,
                        d.getPrixInitial(),
                        d.getQuantite(),
                        debut,
                        fin,
                        d.getPublicCible());
            }

            return new OffrePromotionReservable(
                    d.getTitre(),
                    d.getDescription(),
                    produit,
                    cr,
                    d.getPrixInitial(),
                    d.getPrixReduitOuTaux(),
                    d.getQuantite(),
                    debut,
                    fin,
                    d.getPublicCible());

        } catch (IllegalArgumentException e) {
            throw new ValidationException(
                    "Données invalides : " + e.getMessage() + ".");
        } catch (NullPointerException e) {
            throw new ValidationException(
                    "Données incomplètes : remplissez tous les champs obligatoires.");
        }
    }

    /** Règles RG06 à RG09. */
    private void valider(OffreAlimentaire o)
            throws ValidationException {

        if (o.getQuantiteDisponible() <= 0
                || o.getQuantiteDisponible() > o.getQuantiteInitiale()) {
            throw new ValidationException(
                    "La quantité doit être positive (RG08).");
        }

        if (o.getPrixInitial().signum() < 0) {
            throw new ValidationException(
                    "Le prix initial ne peut pas être négatif.");
        }

        if (o instanceof OffreDon
                && o.getPrixReduit().signum() != 0) {
            throw new ValidationException(
                    "Un don a un prix réduit égal à 0 (RG06).");
        }

        if (o instanceof OffrePromotionReservable
                && (o.getPrixReduit().signum() <= 0
                || o.getPrixReduit().compareTo(o.getPrixInitial()) >= 0)) {
            throw new ValidationException(
                    "Le prix réduit doit être compris entre 0 et le prix initial (RG07).");
        }

        if (o instanceof PromotionGrandeSurface
                && (((PromotionGrandeSurface) o)
                .getTauxReduction().signum() <= 0
                || ((PromotionGrandeSurface) o)
                .getTauxReduction()
                .compareTo(BigDecimal.valueOf(100)) >= 0)) {
            throw new ValidationException(
                    "Le taux de réduction doit être compris entre 0 et 100 %.");
        }

        if (o.estExpiree()) {
            throw new ValidationException(
                    "La durée de validité doit être d'au moins une heure (RG09).");
        }
    }
}
