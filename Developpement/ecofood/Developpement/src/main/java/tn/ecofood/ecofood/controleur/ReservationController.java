package tn.ecofood.ecofood.controleur;

import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.AnnulationImpossibleException;
import tn.ecofood.ecofood.exception.TransitionInvalideException;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.service.ReservationService;

import java.util.UUID;

public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public Reservation changerEtat(UUID reservationId, StatutReservation cible, CommercantReservable commercant)
            throws AccesRefuseException, TransitionInvalideException {
        return reservationService.changerEtat(reservationId, cible, commercant);
    }

    public void annuler(UUID reservationId, Utilisateur par, String motif)
            throws AccesRefuseException, AnnulationImpossibleException {
        reservationService.annuler(reservationId, par, motif);
    }

    public void expirerReservations() {
        reservationService.expirerReservations();
    }
}
