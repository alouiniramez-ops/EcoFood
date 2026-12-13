package tn.ecofood.ecofood.controleur;

import tn.ecofood.ecofood.exception.ReservationRefuseeException;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.service.ReservationService;

import java.util.ArrayList;

public class PanierController {
    private final ReservationService reservationService;

    public PanierController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public void ajouter(Beneficiaire b, OffreReservable offre, int quantite) {
        b.getPanier().ajouter(offre, quantite);
    }

    public void modifier(Beneficiaire b, OffreReservable offre, int quantite) {
        b.getPanier().modifier(offre, quantite);
    }

    public void supprimer(Beneficiaire b, OffreReservable offre) {
        b.getPanier().supprimer(offre);
    }

    public void vider(Beneficiaire b) {
        b.getPanier().vider();
    }

    public ArrayList<Reservation> confirmer(Beneficiaire b) throws ReservationRefuseeException {
        return reservationService.confirmer(b);
    }
}
