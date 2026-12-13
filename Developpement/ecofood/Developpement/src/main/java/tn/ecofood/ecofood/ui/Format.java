package tn.ecofood.ecofood.ui;

import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreDon;
import tn.ecofood.ecofood.model.offre.OffrePromotionReservable;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;
import tn.ecofood.ecofood.model.reservation.LignePanier;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Petites méthodes d'affichage partagées par tous les écrans. */
public final class Format {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private Format() {
    }

    public static String prix(BigDecimal p) {
        if (p == null) {
            return "";
        }
        return p.setScale(3, RoundingMode.HALF_UP) + " DT";
    }

    public static String date(LocalDateTime d) {
        if (d == null) {
            return "";
        }
        return d.format(FORMAT_DATE);
    }

    /** Polymorphisme d'objet : instanceof pour connaître la classe réelle de l'offre. */
    public static String typeOffre(OffreAlimentaire o) {
        if (o instanceof OffreDon) {
            return "Don";
        } else if (o instanceof OffrePromotionReservable) {
            return "Anti-gaspi";
        } else if (o instanceof PromotionGrandeSurface) {
            return "Promo magasin";
        }
        return "Offre";
    }

    public static String statut(StatutReservation s) {
        switch (s) {
            case CONFIRMEE:
                return "Confirmée";
            case EN_PREPARATION:
                return "En préparation";
            case PRETE:
                return "Prête à récupérer";
            case RECUPEREE:
                return "Récupérée";
            case ANNULEE:
                return "Annulée";
            default:
                return "Expirée";
        }
    }

    /** État d'une ligne du panier : réservable ou non. */
    public static String etat(LignePanier l) {
        if (l.estValide()) {
            return "OK";
        }
        return "Indisponible (stock : " + l.getOffre().getQuantiteDisponible() + ")";
    }

    /** Colonne « Commerçant autorisé » de l'écran Administration. */
    public static String autorisation(Utilisateur u) {
        if (u instanceof Commercant) {
            Commercant c = (Commercant) u;               // transtypage explicite
            if (c.isAutorise()) {
                return "Oui";
            }
            return "En attente";
        }
        return "—";
    }
}
