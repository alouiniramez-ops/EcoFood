package tn.ecofood.ecofood;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutOffre;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.interfaces.Expirable;
import tn.ecofood.ecofood.model.interfaces.Reservable;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreDon;
import tn.ecofood.ecofood.model.offre.OffrePromotionReservable;
import tn.ecofood.ecofood.model.offre.ProduitAlimentaire;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Administrateur;
import tn.ecofood.ecofood.model.utilisateur.Boulangerie;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Localisation;

/**
 * Tests du modèle : enums, interfaces, produits et offres.
 * Lancer la méthode main : chaque ligne affiche OK ou KO.
 */
public class TestModele {

    private static int ok = 0, ko = 0;

    private static void verifier(String nom, boolean condition) {
        if (condition) { ok++; System.out.println("  OK  " + nom); }
        else { ko++; System.out.println("  KO  " + nom); }
    }

    /** Vérifie qu'une action lève bien une exception du type attendu. */
    private static void verifierException(String nom, Class<? extends Exception> attendue, Runnable action) {
        try {
            action.run();
            verifier(nom, false);
        } catch (Exception e) {
            verifier(nom, attendue.isInstance(e));
        }
    }

    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    public static void main(String[] args) throws Exception {
        Localisation loc = new Localisation("Tunis", "Tunis", "Lac 1", "12 rue de la Paix");
        Boulangerie boulangerie = new Boulangerie("bou@mail.tn", "1234", "", loc, "Le Pain",
                LocalTime.of(6, 0), LocalTime.of(14, 0));
        GrandeSurface market = new GrandeSurface("gs@mail.tn", "1234", "", loc, "Market+",
                LocalTime.of(8, 0), LocalTime.of(21, 0));
        ProduitAlimentaire baguette = new ProduitAlimentaire("Baguette", CategorieProduit.PAIN, bd("0.250"));

        LocalDateTime debut = LocalDateTime.now().minusHours(1);
        LocalDateTime fin = LocalDateTime.now().plusHours(5);

        // ------------------------------------------------------------
        System.out.println("== Enums");
        verifier("PublicCible.TOUS accepte CLIENT", PublicCible.TOUS.accepte(RoleUtilisateur.CLIENT));
        verifier("PublicCible.TOUS accepte ASSOCIATION", PublicCible.TOUS.accepte(RoleUtilisateur.ASSOCIATION));
        verifier("PublicCible.CLIENT refuse ASSOCIATION", !PublicCible.CLIENT.accepte(RoleUtilisateur.ASSOCIATION));
        verifier("PublicCible.ASSOCIATION refuse CLIENT", !PublicCible.ASSOCIATION.accepte(RoleUtilisateur.CLIENT));
        verifier("PublicCible.TOUS refuse COMMERCANT", !PublicCible.TOUS.accepte(RoleUtilisateur.COMMERCANT));

        verifier("CONFIRMEE -> EN_PREPARATION autorisé",
                StatutReservation.CONFIRMEE.peutPasserA(StatutReservation.EN_PREPARATION));
        verifier("CONFIRMEE -> PRETE interdit",
                !StatutReservation.CONFIRMEE.peutPasserA(StatutReservation.PRETE));
        verifier("EN_PREPARATION -> PRETE autorisé",
                StatutReservation.EN_PREPARATION.peutPasserA(StatutReservation.PRETE));
        verifier("PRETE -> RECUPEREE autorisé",
                StatutReservation.PRETE.peutPasserA(StatutReservation.RECUPEREE));
        verifier("ANNULEE possible depuis PRETE",
                StatutReservation.PRETE.peutPasserA(StatutReservation.ANNULEE));
        verifier("RECUPEREE est terminal", StatutReservation.RECUPEREE.estTerminal());
        verifier("RECUPEREE -> ANNULEE interdit",
                !StatutReservation.RECUPEREE.peutPasserA(StatutReservation.ANNULEE));
        verifier("CONFIRMEE n'est pas terminal", !StatutReservation.CONFIRMEE.estTerminal());

        // ------------------------------------------------------------
        System.out.println("== ProduitAlimentaire");
        verifier("poids pour 4 baguettes = 1.000 kg",
                baguette.poidsPour(4).get().compareTo(bd("1.000")) == 0);
        verifier("poids inconnu -> Optional vide",
                new ProduitAlimentaire("Salade", CategorieProduit.FRUITS_LEGUMES, null).poidsPour(3).isEmpty());
        verifierException("nom vide refusé", IllegalArgumentException.class,
                () -> new ProduitAlimentaire(" ", CategorieProduit.PAIN, null));
        verifierException("poids négatif refusé", IllegalArgumentException.class,
                () -> new ProduitAlimentaire("X", CategorieProduit.PAIN, bd("-1")));
        verifierException("quantité négative refusée", IllegalArgumentException.class,
                () -> baguette.poidsPour(-1));

        // ------------------------------------------------------------
        System.out.println("== OffreDon (RG06 : toujours gratuit)");
        OffreDon don = new OffreDon("Pain du jour", "Invendus", baguette, boulangerie,
                bd("1.000"), 10, debut, fin, PublicCible.ASSOCIATION);
        verifier("prix final = 0", don.getPrixFinal().signum() == 0);
        verifier("réduction = prix initial", don.getReduction().compareTo(bd("1.000")) == 0);
        verifier("offre active à la création", don.getStatut() == StatutOffre.ACTIVE);
        verifier("offre disponible", don.estDisponible());
        verifier("public cible = ASSOCIATION", don.getPublicCible() == PublicCible.ASSOCIATION);
        verifier("le commerçant de l'offre est la boulangerie", don.getCommercant() == boulangerie);

        // ------------------------------------------------------------
        System.out.println("== OffrePromotionReservable (RG07)");
        OffrePromotionReservable promo = new OffrePromotionReservable("Croissants", "-40%", baguette,
                boulangerie, bd("10.000"), bd("6.000"), 5, debut, fin, PublicCible.TOUS);
        verifier("prix final = prix réduit", promo.getPrixFinal().compareTo(bd("6.000")) == 0);
        verifier("réduction par unité = 4", promo.getReduction().compareTo(bd("4.000")) == 0);
        verifier("taux de réduction = 40 %", promo.getTauxReduction().compareTo(bd("40")) == 0);

        // ------------------------------------------------------------
        System.out.println("== PromotionGrandeSurface (RG5, RG11)");
        PromotionGrandeSurface pgs = new PromotionGrandeSurface("Lait -30%", "Promo", baguette, market,
                bd("10.000"), bd("30"), 20, LocalDateTime.now().plusDays(2));
        verifier("prix final = 7.000", pgs.getPrixFinal().compareTo(bd("7.000")) == 0);
        verifier("taux = 30", pgs.getTauxReduction().compareTo(bd("30")) == 0);
        verifier("public cible = CLIENT", pgs.getPublicCible() == PublicCible.CLIENT);
        verifier("adresse du magasin", pgs.getAdresseMagasin().equals("12 rue de la Paix, Lac 1, Tunis"));
        verifier("n'est PAS réservable (pas de Reservable)", !((Object) pgs instanceof Reservable));

        // ------------------------------------------------------------
        System.out.println("== Polymorphisme et interfaces");
        OffreAlimentaire[] toutes = { don, promo, pgs };
        verifier("toutes sont Expirable", toutes[0] instanceof Expirable
                && toutes[1] instanceof Expirable && toutes[2] instanceof Expirable);
        verifier("don et promotion sont Reservable", (Object) don instanceof Reservable
                && (Object) promo instanceof Reservable);
        verifier("getPrixFinal polymorphe : 0 / 6 / 7",
                toutes[0].getPrixFinal().signum() == 0
                && toutes[1].getPrixFinal().compareTo(bd("6.000")) == 0
                && toutes[2].getPrixFinal().compareTo(bd("7.000")) == 0);

        // ------------------------------------------------------------
        System.out.println("== Validation à la création");
        verifierException("quantité 0 refusée", IllegalArgumentException.class,
                () -> new OffreDon("X", "", baguette, boulangerie, bd("1"), 0, debut, fin, PublicCible.TOUS));
        verifierException("prix réduit > prix initial refusé", IllegalArgumentException.class,
                () -> new OffrePromotionReservable("X", "", baguette, boulangerie,
                        bd("5"), bd("8"), 1, debut, fin, PublicCible.TOUS));
        verifierException("fin de retrait avant le début refusée", IllegalArgumentException.class,
                () -> new OffreDon("X", "", baguette, boulangerie, bd("1"), 1, fin, debut, PublicCible.TOUS));

        // ------------------------------------------------------------
        System.out.println("== Stock et réservation (RG1, RG2)");
        OffreDon stock = new OffreDon("Stock", "", baguette, boulangerie,
                bd("1.000"), 10, debut, fin, PublicCible.TOUS);
        verifier("on peut réserver 3 sur 10", stock.peutEtreReservee(3));
        stock.reserver(3);
        verifier("stock restant = 7", stock.getQuantiteDisponible() == 7);
        verifier("quantité initiale inchangée = 10", stock.getQuantiteInitiale() == 10);
        verifier("on ne peut pas réserver 8 sur 7", !stock.peutEtreReservee(8));
        verifier("on ne peut pas réserver 0", !stock.peutEtreReservee(0));
        verifierException("réserver trop lève IllegalStateException", IllegalStateException.class,
                () -> stock.reserver(8));
        stock.reserver(7);
        verifier("stock à 0 -> statut EPUISEE", stock.getStatut() == StatutOffre.EPUISEE);
        verifier("offre épuisée non disponible", !stock.estDisponible());
        stock.libererQuantite(2);
        verifier("libération de 2 -> statut redevient ACTIVE", stock.getStatut() == StatutOffre.ACTIVE);
        stock.libererQuantite(100);
        verifier("le stock ne dépasse jamais la quantité initiale", stock.getQuantiteDisponible() == 10);

        // ------------------------------------------------------------
        System.out.println("== Expiration (RG09) et retrait");
        OffreDon expiree = new OffreDon("Vieille", "", baguette, boulangerie, bd("1"), 5,
                LocalDateTime.now().minusHours(5), LocalDateTime.now().minusHours(1), PublicCible.TOUS);
        verifier("offre expirée détectée", expiree.estExpiree());
        verifier("offre expirée non réservable", !expiree.peutEtreReservee(1));
        verifier("offre en cours non expirée", !don.estExpiree());

        OffreDon aRetirer = new OffreDon("Retrait", "", baguette, boulangerie, bd("1"), 5, debut, fin, PublicCible.TOUS);
        aRetirer.retirer();
        verifier("retirer -> statut RETIREE", aRetirer.getStatut() == StatutOffre.RETIREE);
        verifier("offre retirée non disponible", !aRetirer.estDisponible());
        verifier("offre retirée non réservable", !aRetirer.peutEtreReservee(1));

        // ------------------------------------------------------------
        System.out.println("== Modification par le commerçant (F8)");
        OffrePromotionReservable aModifier = new OffrePromotionReservable("Ancien", "d", baguette,
                boulangerie, bd("10"), bd("6"), 5, debut, fin, PublicCible.TOUS);
        aModifier.modifier("Nouveau", "d2", bd("5"), fin.plusHours(1));
        verifier("titre modifié", aModifier.getTitre().equals("Nouveau"));
        verifier("prix réduit modifié", aModifier.getPrixFinal().compareTo(bd("5")) == 0);
        verifierException("modifier avec prix > initial refusé", IllegalArgumentException.class,
                () -> aModifier.modifier("X", "d", bd("99"), fin));

        // ------------------------------------------------------------
        System.out.println("== Publication par le commerçant (RG03, RG10, RG11)");
        Administrateur admin = new Administrateur("admin@mail.tn", "admin", "70000000");
        try {
            boulangerie.publier(don);
            verifier("commerçant non validé ne peut pas publier", false);
        } catch (Exception e) {
            verifier("commerçant non validé ne peut pas publier", true);
        }
        admin.autoriser(boulangerie);
        admin.autoriser(market);
        try {
            boulangerie.publier(don);
            verifier("boulangerie validée publie un don", boulangerie.getOffres().contains(don));
        } catch (Exception e) {
            verifier("boulangerie validée publie un don", false);
        }
        try {
            boulangerie.publier(pgs);
            verifier("boulangerie ne peut pas publier une promo grande surface", false);
        } catch (Exception e) {
            verifier("boulangerie ne peut pas publier une promo grande surface", true);
        }
        try {
            market.publier(pgs);
            verifier("grande surface publie sa promotion", market.getOffres().contains(pgs));
        } catch (Exception e) {
            verifier("grande surface publie sa promotion", false);
        }
        try {
            market.publier(promo);
            verifier("grande surface ne peut pas publier une offre réservable", false);
        } catch (Exception e) {
            verifier("grande surface ne peut pas publier une offre réservable", true);
        }

        // ------------------------------------------------------------
        System.out.println();
        System.out.println("Résultat : " + ok + " OK, " + ko + " KO");
        if (ko > 0) {
            System.exit(1);
        }
    }
}
