package tn.ecofood.ecofood;

import tn.ecofood.ecofood.controleur.Controleurs;
import tn.ecofood.ecofood.exception.EcoFoodException;
import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.enums.TypeOffre;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.service.AuthService;
import tn.ecofood.ecofood.service.DataStore;
import tn.ecofood.ecofood.service.DonneesOffre;

import java.math.BigDecimal;
import java.util.ArrayList;

/** Test du parcours complet en console (vue console du cours). Clic droit -> Run 'TestServices.main()'. */
public class TestServices {
    public static void main(String[] args) throws EcoFoodException {
        DataStore.chargerDonneesTest();
        AuthService auth = new AuthService(DataStore.getUtilisateurs());

        // ---------- Connexion ----------
        try {
            auth.connecter("client@ecofood.tn", "0000");
            System.out.println("[Échec du test] Le mauvais mot de passe a été accepté.");
        } catch (EcoFoodException e) {
            System.out.println("[Mauvais mot de passe] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        Beneficiaire client = (Beneficiaire) auth.connecter("client@ecofood.tn", "1234");
        System.out.println("Connecté : " + client);

        // ---------- Catalogue ----------
        ArrayList<OffreAlimentaire> catalogue = DataStore.getCatalogue(client);
        System.out.println("\n=== Catalogue du client (" + catalogue.size() + " offres) ===");
        for (int i = 0; i < catalogue.size(); i++) {
            OffreAlimentaire o = catalogue.get(i);
            System.out.println(" - " + o.getTitre() + " | " + o.getPrixFinal() + " DT | "
                    + o.getCommercant().getNomAffiche());
        }

        // deux offres réservables de deux commerçants différents
        OffreReservable a = null;
        OffreReservable b = null;
        for (int i = 0; i < catalogue.size(); i++) {
            if (catalogue.get(i) instanceof OffreReservable) {
                OffreReservable r = (OffreReservable) catalogue.get(i);
                if (a == null) {
                    a = r;
                } else if (b == null && r.getCommercant() != a.getCommercant()) {
                    b = r;
                }
            }
        }

        // ---------- UC05 : panier vide ----------
        try {
            Controleurs.panier().confirmer(client);
        } catch (EcoFoodException e) {
            System.out.println("\n[Panier vide] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        // ---------- UC05 : stock insuffisant -> rollback complet ----------
        int stockAvant = a.getQuantiteDisponible();
        Controleurs.panier().ajouter(client, a, 2);
        Controleurs.panier().ajouter(client, b, b.getQuantiteDisponible() + 50);
        try {
            Controleurs.panier().confirmer(client);
        } catch (EcoFoodException e) {
            System.out.println("[Stock insuffisant] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        System.out.println("   Rollback : stock « " + a.getTitre() + " » " + stockAvant + " -> " + a.getQuantiteDisponible()
                + ", réservations = " + DataStore.getReservations().size());

        // ---------- UC05 : correction puis confirmation ----------
        Controleurs.panier().modifier(client, b, 1);
        ArrayList<Reservation> res = Controleurs.panier().confirmer(client);
        System.out.println("\n" + res.size() + " réservation(s) créée(s), une par commerçant ; stock « "
                + a.getTitre() + " » : " + a.getQuantiteDisponible());

        // ---------- UC06 : traitement par le commerçant ----------
        Reservation r = res.get(0);
        CommercantReservable proprietaire = r.getCommercant();
        CommercantReservable autre = res.get(1).getCommercant();
        try {
            Controleurs.reservation().changerEtat(r.getId(), StatutReservation.EN_PREPARATION, autre);
        } catch (EcoFoodException e) {
            System.out.println("[Accès refusé] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        try {
            Controleurs.reservation().changerEtat(r.getId(), StatutReservation.RECUPEREE, proprietaire);
        } catch (EcoFoodException e) {
            System.out.println("[Transition invalide] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        Controleurs.reservation().changerEtat(r.getId(), StatutReservation.EN_PREPARATION, proprietaire);
        Controleurs.reservation().changerEtat(r.getId(), StatutReservation.PRETE, proprietaire);
        Controleurs.reservation().changerEtat(r.getId(), StatutReservation.RECUPEREE, proprietaire);
        System.out.println("Statut : " + r.getStatut() + " le " + r.getDateRecuperation().toLocalDate());

        // ---------- UC07 : annulation ----------
        Reservation r2 = res.get(1);
        OffreReservable o2 = r2.getLignes().get(0).getOffre();
        int avant = o2.getQuantiteDisponible();
        try {
            Controleurs.reservation().annuler(r.getId(), client, "test");
        } catch (EcoFoodException e) {
            System.out.println("[Annulation impossible] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        Controleurs.reservation().annuler(r2.getId(), client, "Empêchement");
        System.out.println("Annulation : " + r2.getStatut() + ", stock restitué " + avant + " -> " + o2.getQuantiteDisponible());

        // ---------- UC02 : publication ----------
        Commercant boulangerie = (Commercant) auth.connecter("boulangerie@ecofood.tn", "1234");
        Commercant gs = (Commercant) auth.connecter("gs@ecofood.tn", "1234");
        DonneesOffre donnees = new DonneesOffre(TypeOffre.PROMOTION_RESERVABLE, "Pains complets", "Fin de journée",
                "Pain complet", CategorieProduit.PAIN, new BigDecimal("0.3"), new BigDecimal("1.200"),
                new BigDecimal("0.600"), 10, 4, PublicCible.TOUS);
        try {
            Controleurs.offre().publier(gs, donnees);
        } catch (EcoFoodException e) {
            System.out.println("[Type incompatible] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        try {
            Controleurs.offre().publier(boulangerie, new DonneesOffre(TypeOffre.PROMOTION_RESERVABLE, "X", "",
                    "Pain", CategorieProduit.PAIN, null, new BigDecimal("1"), new BigDecimal("2"), 5, 2, PublicCible.TOUS));
        } catch (EcoFoodException e) {
            System.out.println("[Validation] " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }
        OffreAlimentaire publiee = Controleurs.offre().publier(boulangerie, donnees);
        System.out.println("Offre publiée : " + publiee + " (" + publiee.getStatut() + ")");

        // ---------- Notifications et statistiques ----------
        System.out.println("\n=== Notifications du client ===");
        ArrayList<String> notifs = DataStore.getNotifications().getNotifications(client);
        for (int i = 0; i < notifs.size(); i++) {
            System.out.println(" " + notifs.get(i));
        }
        System.out.println("\n=== Statistiques ===\n " + DataStore.getStatistiques());
    }
}
