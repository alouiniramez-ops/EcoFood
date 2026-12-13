package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.offre.*;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.*;
import tn.ecofood.ecofood.util.PasswordUtil;
import tn.ecofood.ecofood.exception.AccesRefuseException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Gestionnaire des collections de l'application (architecture MVC du cours) :
 * il stocke en mémoire les utilisateurs, produits, offres et réservations (D01).
 * Les données sont recréées à chaque lancement (pas de base de données).
 */
public final class DataStore {
    private static ArrayList<Utilisateur> utilisateurs = new ArrayList<Utilisateur>();
    private static ArrayList<OffreAlimentaire> offres = new ArrayList<OffreAlimentaire>();
    private static ArrayList<ProduitAlimentaire> produits = new ArrayList<ProduitAlimentaire>();
    private static ArrayList<Reservation> reservations = new ArrayList<Reservation>();
    private static NotificationService notifications = new NotificationService();
    private static Statistiques statistiques = new Statistiques();

    private DataStore() {
    }

    // ---------- Consultation : on retourne des copies pour protéger les listes ----------
    public static ArrayList<Utilisateur> getUtilisateurs() { return new ArrayList<Utilisateur>(utilisateurs); }
    public static ArrayList<OffreAlimentaire> getOffres() { return new ArrayList<OffreAlimentaire>(offres); }
    public static ArrayList<ProduitAlimentaire> getProduits() { return new ArrayList<ProduitAlimentaire>(produits); }
    public static ArrayList<Reservation> getReservations() { return new ArrayList<Reservation>(reservations); }
    public static NotificationService getNotifications() { return notifications; }
    public static Statistiques getStatistiques() { return statistiques; }

    // ---------- Ajout / suppression ----------
    public static void ajouterUtilisateur(Utilisateur u) { utilisateurs.add(u); }
    public static void ajouterReservation(Reservation r) { reservations.add(r); }
    public static void retirerReservation(Reservation r) { reservations.remove(r); }
    public static void ajouterOffre(OffreAlimentaire o) { offres.add(o); }
    public static void ajouterProduit(ProduitAlimentaire p) { produits.add(p); }

    /** Publication directe (données de démonstration) : le commerçant publie puis l'offre entre au catalogue. */

    public static void publierOffre(Commercant c, OffreAlimentaire o) {
        try {
            c.publier(o);
        } catch (AccesRefuseException e) {
            throw new IllegalStateException(
                    "Publication impossible", e);
        }

        offres.add(o);

        if (!produits.contains(o.getProduit())) {
            produits.add(o.getProduit());
        }
    }


    // ---------- Recherche ----------
    /** Recherche un utilisateur par email ; null s'il n'existe pas. */
    public static Utilisateur trouverParEmail(String email) {
        for (int i = 0; i < utilisateurs.size(); i++) {
            if (utilisateurs.get(i).getEmail().equalsIgnoreCase(email)) {
                return utilisateurs.get(i);
            }
        }
        return null;
    }

    /** Catalogue adapté au rôle (F2, RG04) : offres disponibles que le bénéficiaire peut recevoir. */
    public static ArrayList<OffreAlimentaire> getCatalogue(Beneficiaire b) {
        ArrayList<OffreAlimentaire> catalogue = new ArrayList<OffreAlimentaire>();
        for (int i = 0; i < offres.size(); i++) {
            OffreAlimentaire o = offres.get(i);
            // estDisponible() utilise estExpiree() de l'interface Expirable ;
            // peutRecevoir() est polymorphe (Client ou AssociationCaritative)
            if (o.estDisponible() && b.peutRecevoir(o)) {
                catalogue.add(o);
            }
        }
        return catalogue;
    }

    public static ArrayList<Reservation> getReservationsDe(Beneficiaire b) {
        ArrayList<Reservation> resultat = new ArrayList<Reservation>();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getBeneficiaire() == b) {
                resultat.add(reservations.get(i));
            }
        }
        return resultat;
    }

    public static ArrayList<Reservation> getReservationsRecues(CommercantReservable c) {
        ArrayList<Reservation> resultat = new ArrayList<Reservation>();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getCommercant() == c) {
                resultat.add(reservations.get(i));
            }
        }
        return resultat;
    }

    // ---------- Données de démonstration ----------
    /** Tous les comptes de démo ont le mot de passe : 1234 */
    public static void chargerDonneesTest() {
        if (utilisateurs.size() > 0) {
            return;                                 // déjà chargées
        }
        String mdp = PasswordUtil.hacher("1234");

        Localisation lafayette = new Localisation("Tunis", "Tunis", "Lafayette", "12 rue de Marseille");
        Localisation ariana = new Localisation("Ariana", "Ariana", "Menzah 6", "5 avenue Hédi Nouira");
        Localisation carthage = new Localisation("Tunis", "Carthage", "Carthage Présidence", "IHEC Carthage");

        Administrateur admin = new Administrateur("admin@ecofood.tn", mdp, "70000000");
        Client client = new Client("client@ecofood.tn", mdp, "20000000", lafayette, "Alouini", "Ramez");
        AssociationCaritative asso = new AssociationCaritative("asso@ecofood.tn", mdp, "21000000", ariana,
                "Croissant Solidaire", "ASSO-2026-01", "Amira Trabelsi");

        Boulangerie boulangerie = new Boulangerie("boulangerie@ecofood.tn", mdp, "71000001", lafayette,
                "Boulangerie El Amen", LocalTime.of(6, 0), LocalTime.of(21, 0));
        Patisserie patisserie = new Patisserie("patisserie@ecofood.tn", mdp, "71000002", ariana,
                "Pâtisserie Masmoudi Menzah", LocalTime.of(8, 0), LocalTime.of(22, 0));
        Restaurant resto = new Restaurant("resto@ecofood.tn", mdp, "71000003", carthage,
                "Restaurant universitaire Carthage", LocalTime.of(11, 0), LocalTime.of(21, 0), true);
        GrandeSurface gs = new GrandeSurface("gs@ecofood.tn", mdp, "71000004", ariana,
                "Super Marché Menzah", LocalTime.of(8, 0), LocalTime.of(22, 0));

        ajouterUtilisateur(admin);
        ajouterUtilisateur(client);
        ajouterUtilisateur(asso);
        ajouterUtilisateur(boulangerie);
        ajouterUtilisateur(patisserie);
        ajouterUtilisateur(resto);
        ajouterUtilisateur(gs);

        admin.autoriser(boulangerie);
        admin.autoriser(patisserie);
        admin.autoriser(resto);
        admin.autoriser(gs);

        ProduitAlimentaire baguette = new ProduitAlimentaire("Baguette", CategorieProduit.PAIN, new BigDecimal("0.25"));
        ProduitAlimentaire croissant = new ProduitAlimentaire("Croissant", CategorieProduit.PATISSERIE, new BigDecimal("0.07"));
        ProduitAlimentaire gateau = new ProduitAlimentaire("Gâteau", CategorieProduit.PATISSERIE, new BigDecimal("0.8"));
        ProduitAlimentaire plat = new ProduitAlimentaire("Plat du jour", CategorieProduit.PLAT_CUISINE, new BigDecimal("0.4"));
        ProduitAlimentaire yaourt = new ProduitAlimentaire("Yaourt", CategorieProduit.PRODUITS_LAITIERS, new BigDecimal("0.125"));
        ProduitAlimentaire fruits = new ProduitAlimentaire("Panier de fruits", CategorieProduit.FRUITS_LEGUMES, new BigDecimal("2"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soir = now.plusHours(6);

        publierOffre(boulangerie, new OffrePromotionReservable("Baguettes du jour", "Invendus de la journée",
                baguette, boulangerie, new BigDecimal("0.400"), new BigDecimal("0.200"), 15, now, soir, PublicCible.TOUS));
        publierOffre(boulangerie, new OffreDon("Don de pains", "Pains de la veille, encore bons",
                baguette, boulangerie, new BigDecimal("0.400"), 30, now, soir, PublicCible.ASSOCIATION));
        publierOffre(patisserie, new OffrePromotionReservable("Panier croissants x6", "Croissants du matin",
                croissant, patisserie, new BigDecimal("4.800"), new BigDecimal("2.000"), 8, now, soir, PublicCible.CLIENT));
        publierOffre(patisserie, new OffrePromotionReservable("Gâteau anniversaire", "Commande non retirée",
                gateau, patisserie, new BigDecimal("35.000"), new BigDecimal("15.000"), 1, now, soir, PublicCible.TOUS));
        publierOffre(resto, new OffreDon("Repas chauds", "Plats non servis ce midi",
                plat, resto, new BigDecimal("3.500"), 25, now, now.plusHours(3), PublicCible.ASSOCIATION));
        publierOffre(resto, new OffrePromotionReservable("Plat du jour -50%", "Fin de service",
                plat, resto, new BigDecimal("6.000"), new BigDecimal("3.000"), 12, now, now.plusHours(3), PublicCible.CLIENT));
        publierOffre(gs, new PromotionGrandeSurface("Yaourts date courte", "À consommer sous 2 jours",
                yaourt, gs, new BigDecimal("0.650"), new BigDecimal("40"), 100, now.plusDays(2)));
        publierOffre(gs, new PromotionGrandeSurface("Fruits de saison", "Légèrement abîmés",
                fruits, gs, new BigDecimal("8.000"), new BigDecimal("50"), 20, now.plusDays(1)));
    }
}
