package tn.ecofood.ecofood.controleur;

import tn.ecofood.ecofood.service.OffreService;
import tn.ecofood.ecofood.service.ReservationService;

/** Point d'accès unique aux contrôleurs : tous partagent le même service transactionnel. */
public final class Controleurs {
    private static final ReservationService RESERVATION_SERVICE = new ReservationService();
    private static final PanierController PANIER = new PanierController(RESERVATION_SERVICE);
    private static final ReservationController RESERVATION = new ReservationController(RESERVATION_SERVICE);
    private static final OffreController OFFRE = new OffreController(new OffreService());

    private Controleurs() {}

    public static PanierController panier() { return PANIER; }
    public static ReservationController reservation() { return RESERVATION; }
    public static OffreController offre() { return OFFRE; }
}
