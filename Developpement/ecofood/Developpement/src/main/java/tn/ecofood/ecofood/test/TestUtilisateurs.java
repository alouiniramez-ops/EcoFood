package tn.ecofood.ecofood.test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutCompte;
import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreDon;
import tn.ecofood.ecofood.model.offre.ProduitAlimentaire;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;
import tn.ecofood.ecofood.exception.*;
import tn.ecofood.ecofood.model.utilisateur.*;
import tn.ecofood.ecofood.service.AuthService;
import tn.ecofood.ecofood.service.Session;
import tn.ecofood.ecofood.util.PasswordUtil;

/** Tests de Mariem : utilisateurs, hiérarchie, exceptions, authentification. Lancer la méthode main. */
public class TestUtilisateurs {
    private static int ok = 0, ko = 0;

    private static void verifier(String nom, boolean condition) {
        if (condition) { ok++; System.out.println("  OK  " + nom); }
        else { ko++; System.out.println("  KO  " + nom); }
    }

    private static final Localisation LOC = new Localisation("Tunis", "Tunis", "Lac 1", "12 rue de la Paix");

    public static void main(String[] args) throws Exception {
        System.out.println("== PasswordUtil (NF3, RG02)");
        String h1 = PasswordUtil.hacher("abcd"), h2 = PasswordUtil.hacher("abcd");
        verifier("le hash ne contient pas le mot de passe", !h1.contains("abcd"));
        verifier("deux hash du même mot de passe diffèrent (sel)", !h1.equals(h2));
        verifier("vérification correcte", PasswordUtil.verifier("abcd", h1));
        verifier("vérification d'un mauvais mot de passe", !PasswordUtil.verifier("abce", h1));
        verifier("4 caractères acceptés", PasswordUtil.estValide("abcd"));
        verifier("3 caractères refusés", !PasswordUtil.estValide("abc"));

        System.out.println("== Localisation");
        verifier("adresse complète", LOC.adresseComplete().equals("12 rue de la Paix, Lac 1, Tunis"));
        verifier("lien Google Maps", LOC.urlGoogleMaps().startsWith("https://www.google.com/maps/search/?api=1&query=12+rue"));

        System.out.println("== Hiérarchie à 4 niveaux et polymorphisme");
        Restaurant resto = new Restaurant("resto@mail.tn", "1234", "71 000 000", LOC, "Chez Salah",
                LocalTime.of(11, 0), LocalTime.of(23, 0), false);
        verifier("Restaurant est un CommercantReservable", resto instanceof CommercantReservable);
        verifier("Restaurant est un Commercant", resto instanceof Commercant);
        verifier("Restaurant est un Utilisateur", resto instanceof Utilisateur);
        GrandeSurface gs = new GrandeSurface("gs@mail.tn", "1234", "", LOC, "Market+", LocalTime.of(8, 0), LocalTime.of(21, 0));
        Patisserie pat = new Patisserie("pat@mail.tn", "1234", "", LOC, "Douceurs", LocalTime.of(8, 0), LocalTime.of(20, 0));
        Boulangerie bou = new Boulangerie("bou@mail.tn", "1234", "", LOC, "Le Pain", LocalTime.of(6, 0), LocalTime.of(14, 0));
        Client client = new Client("Ali@Mail.tn", "1234", "20 111 222", LOC, "Ben Ali", "Ali");
        AssociationCaritative asso = new AssociationCaritative("asso@mail.tn", "1234", "", LOC, "Entraide", "AG-17", "Sonia");
        Administrateur admin = new Administrateur("admin@mail.tn", "admin");
        ArrayList<Utilisateur> tous = new ArrayList<Utilisateur>();
        tous.add(resto); tous.add(gs); tous.add(pat); tous.add(bou); tous.add(client); tous.add(asso); tous.add(admin);
        verifier("getRole() polymorphe",
                client.getRole() == RoleUtilisateur.CLIENT && asso.getRole() == RoleUtilisateur.ASSOCIATION
                && resto.getRole() == RoleUtilisateur.COMMERCANT && admin.getRole() == RoleUtilisateur.ADMINISTRATEUR);
        verifier("getNomAffiche() polymorphe",
                client.getNomAffiche().equals("Ali Ben Ali") && resto.getNomAffiche().equals("Chez Salah")
                && asso.getNomAffiche().equals("Entraide") && admin.getNomAffiche().equals("Administrateur"));
        verifier("getTypeEtablissement()",
                resto.getTypeEtablissement() == TypeEtablissement.RESTAURANT
                && pat.getTypeEtablissement() == TypeEtablissement.PATISSERIE
                && bou.getTypeEtablissement() == TypeEtablissement.BOULANGERIE
                && gs.getTypeEtablissement() == TypeEtablissement.GRANDE_SURFACE);
        verifier("e-mail normalisé en minuscules", client.getEmail().equals("ali@mail.tn"));
        verifier("heures d'ouverture", resto.estOuvertA(LocalTime.of(12, 0)) && !resto.estOuvertA(LocalTime.of(3, 0)));
        Restaurant nuit = new Restaurant("nuit@mail.tn", "1234", "", LOC, "Nuit", LocalTime.of(18, 0), LocalTime.of(2, 0), true);
        verifier("horaires qui passent minuit", nuit.estOuvertA(LocalTime.of(1, 0)) && !nuit.estOuvertA(LocalTime.of(10, 0)));

        System.out.println("== Validation des champs");
        try { new Client("pas-un-email", "1234", "", LOC, "A", "B"); verifier("e-mail invalide refusé", false); }
        catch (IllegalArgumentException e) { verifier("e-mail invalide refusé", true); }
        try { new Client("a@mail.tn", "123", "", LOC, "A", "B"); verifier("mot de passe de 3 caractères refusé (RG02)", false); }
        catch (IllegalArgumentException e) { verifier("mot de passe de 3 caractères refusé (RG02)", true); }
        try { new Client("a@mail.tn", "1234", "abc", LOC, "A", "B"); verifier("téléphone invalide refusé", false); }
        catch (IllegalArgumentException e) { verifier("téléphone invalide refusé", true); }
        try { new Restaurant("r@mail.tn", "1234", "", null, "R", LocalTime.of(8, 0), LocalTime.of(9, 0), false);
              verifier("commerçant sans localisation refusé", false); }
        catch (IllegalArgumentException e) { verifier("commerçant sans localisation refusé", true); }

        System.out.println("== Publication d'offres (D06, RG03, RG10, RG11)");
        ProduitAlimentaire pain = new ProduitAlimentaire("Pain", CategorieProduit.PAIN, new BigDecimal("0.4"));
        LocalDateTime debut = LocalDateTime.now().plusHours(1);
        OffreDon don = new OffreDon("Pain du jour", "Invendus", pain, resto, new BigDecimal("2.000"), 5,
                debut, debut.plusHours(2), PublicCible.ASSOCIATION);
        PromotionGrandeSurface promo = new PromotionGrandeSurface("Yaourts -30%", "DLC proche", pain, gs,
                new BigDecimal("1.000"), new BigDecimal("30"), 10, LocalDateTime.now().plusDays(2));
        verifier("restaurant peut publier un don", resto.peutPublier(don));
        verifier("restaurant ne peut pas publier une promotion de grande surface", !resto.peutPublier(promo));
        verifier("grande surface ne publie que des promotions", gs.peutPublier(promo) && !gs.peutPublier(don));
        try { resto.publier(don); verifier("commerçant non validé ne publie pas (D06)", false); }
        catch (CompteNonAutoriseException e) { verifier("commerçant non validé ne publie pas (D06)", true); }
        admin.autoriser(resto);
        admin.autoriser(gs);
        verifier("isAutorise() après validation", resto.isAutorise());
        resto.publier(don);
        verifier("offre publiée", resto.getOffres().size() == 1);
        try { gs.publier(don); verifier("offre d'un autre commerçant refusée", false); }
        catch (IllegalArgumentException e) { verifier("offre d'un autre commerçant refusée", true); }
        verifier("getOffres() renvoie une copie", resto.getOffres() != resto.getOffres());
        try { resto.retirerOffre(promo); verifier("on ne retire pas l'offre d'autrui", false); }
        catch (AccesRefuseException e) { verifier("on ne retire pas l'offre d'autrui", true); }
        admin.suspendre(resto);
        try { resto.publier(don); verifier("compte suspendu ne publie pas", false); }
        catch (CompteNonAutoriseException e) { verifier("compte suspendu ne publie pas", true); }
        admin.reactiver(resto);
        resto.retirerOffre(don);
        verifier("offre retirée (RETIREE)", don.getStatut() == tn.ecofood.ecofood.model.enums.StatutOffre.RETIREE);
        admin.retirerAutorisation(resto);
        verifier("autorisation retirée", !resto.isAutorise());
        admin.modererOffre(promo);
        verifier("modération : offre retirée", promo.getStatut() == tn.ecofood.ecofood.model.enums.StatutOffre.RETIREE);

        System.out.println("== Bénéficiaires (RG04)");
        OffreDon donAsso = new OffreDon("Plats", "Dons", pain, resto, new BigDecimal("5.000"), 3,
                debut, debut.plusHours(2), PublicCible.ASSOCIATION);
        OffreDon donTous = new OffreDon("Pain", "Dons", pain, resto, new BigDecimal("1.000"), 3,
                debut, debut.plusHours(2), PublicCible.TOUS);
        verifier("client ne reçoit pas un don réservé aux associations", !client.peutRecevoir(donAsso));
        verifier("association reçoit un don qui lui est destiné", asso.peutRecevoir(donAsso));
        verifier("offre pour TOUS : client et association", client.peutRecevoir(donTous) && asso.peutRecevoir(donTous));
        verifier("association ne reçoit pas une promotion de grande surface (clients)", !asso.peutRecevoir(promo) && client.peutRecevoir(promo));
        Client autreClient = new Client("sara@mail.tn", "1234", "", LOC, "Trabelsi", "Sara");
        verifier("chaque bénéficiaire a son propre panier", client.getPanier() != autreClient.getPanier());
        verifier("liste de réservations vide au départ", client.getReservations().isEmpty());

        System.out.println("== Administrateur");
        try { admin.suspendre(admin); verifier("l'admin ne peut pas se suspendre", false); }
        catch (IllegalArgumentException e) { verifier("l'admin ne peut pas se suspendre", true); }
        client.modifierContact("22 333 444", null);
        verifier("modifierContact()", client.getTelephone().equals("22 333 444"));

        System.out.println("== AuthService et Session (F1, RG01, RG02, RG22)");
        Session.fermer();
        AuthService auth = new AuthService();
        Client c = auth.inscrireClient("Nour@Mail.tn", "pass", "", LOC, "Gharbi", "Nour");
        verifier("inscription client", auth.trouverParEmail("nour@mail.tn") == c);
        try { auth.inscrireClient("nour@mail.tn", "pass", "", LOC, "Autre", "Nour"); verifier("e-mail en double refusé (RG02)", false); }
        catch (ValidationException e) { verifier("e-mail en double refusé (RG02)", true); }
        try { auth.inscrireClient("x@mail.tn", "abc", "", LOC, "X", "Y"); verifier("mot de passe court refusé à l'inscription", false); }
        catch (ValidationException e) { verifier("mot de passe court refusé à l'inscription", e.getMessage().contains("4")); }
        AssociationCaritative a2 = auth.inscrireAssociation("a2@mail.tn", "pass", "", LOC, "Solidarité", "AG-9", "Karim");
        verifier("inscription association", a2.getRole() == RoleUtilisateur.ASSOCIATION);
        Commercant cm = auth.inscrireCommercant(TypeEtablissement.BOULANGERIE, "bb@mail.tn", "pass", "", LOC,
                "Chez Mouna", LocalTime.of(6, 0), LocalTime.of(15, 0), false);
        verifier("inscription commerçant (boulangerie)", cm instanceof Boulangerie && !cm.isAutorise());
        Commercant cm2 = auth.inscrireCommercant(TypeEtablissement.RESTAURANT, "rr@mail.tn", "pass", "", LOC,
                "Resto U", LocalTime.of(11, 0), LocalTime.of(15, 0), true);
        verifier("restaurant universitaire", cm2 instanceof Restaurant && ((Restaurant) cm2).isUniversitaire());
        try { auth.inscrireCommercant(TypeEtablissement.PATISSERIE, "pp@mail.tn", "pass", "", LOC, "P",
                LocalTime.of(10, 0), null, false); verifier("horaires manquants refusés", false); }
        catch (ValidationException e) { verifier("horaires manquants refusés", true); }
        auth.enregistrer(admin);

        verifier("connexion réussie", auth.connecter("NOUR@mail.tn", "pass") == c);
        verifier("Session ouverte", Session.estConnecte() && Session.getUtilisateur() == c);
        verifier("Session.exiger() accepte le bon rôle", Session.exiger(RoleUtilisateur.CLIENT, RoleUtilisateur.ASSOCIATION) == c);
        try { Session.exiger(RoleUtilisateur.ADMINISTRATEUR); verifier("Session.exiger() refuse un autre rôle", false); }
        catch (AccesRefuseException e) { verifier("Session.exiger() refuse un autre rôle", true); }
        auth.deconnecter();
        verifier("déconnexion", !Session.estConnecte());
        try { Session.exiger(RoleUtilisateur.CLIENT); verifier("exiger() sans connexion refusé (RG01)", false); }
        catch (AccesRefuseException e) { verifier("exiger() sans connexion refusé (RG01)", true); }
        try { auth.connecter("nour@mail.tn", "mauvais"); verifier("mauvais mot de passe refusé", false); }
        catch (AccesRefuseException e) { verifier("mauvais mot de passe refusé", true); }
        try { auth.connecter("inconnu@mail.tn", "pass"); verifier("e-mail inconnu refusé", false); }
        catch (AccesRefuseException e) { verifier("e-mail inconnu refusé", true); }
        verifier("commerçant non validé peut se connecter", auth.connecter("bb@mail.tn", "pass") == cm);
        auth.deconnecter();
        admin.suspendre(c);
        try { auth.connecter("nour@mail.tn", "pass"); verifier("compte suspendu refusé (RG22)", false); }
        catch (CompteNonAutoriseException e) { verifier("compte suspendu refusé (RG22)", e.getMessage().contains("suspendu")); }
        admin.reactiver(c);
        verifier("compte réactivé peut se connecter", auth.connecter("nour@mail.tn", "pass") == c);
        c.desactiver();
        try { auth.connecter("nour@mail.tn", "pass"); verifier("compte inactif refusé", false); }
        catch (CompteNonAutoriseException e) { verifier("compte inactif refusé", c.getStatut() == StatutCompte.INACTIF); }
        auth.deconnecter();

        System.out.println("== Hiérarchie des exceptions");
        verifier("toutes héritent d'EcoFoodException",
                new StockInsuffisantException("x") instanceof EcoFoodException
                && new AccesRefuseException("x") instanceof EcoFoodException
                && new ValidationException("x") instanceof EcoFoodException);
        verifier("StockInsuffisant, OffreInvalide, PanierVide héritent de ReservationRefusee",
                new StockInsuffisantException("x") instanceof ReservationRefuseeException
                && new OffreInvalideException("x") instanceof ReservationRefuseeException
                && new PanierVideException() instanceof ReservationRefuseeException);
        verifier("message de PanierVideException", new PanierVideException().getMessage().equals("Le panier est vide"));

        System.out.println();
        System.out.println("Résultat : " + ok + " réussis, " + ko + " échoués");
        if (ko > 0) System.exit(1);
    }
}
