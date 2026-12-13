package tn.ecofood.ecofood.exception;

/** Une confirmation de panier est refusée (toute la transaction est annulée, RG18). */
public class ReservationRefuseeException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public ReservationRefuseeException(String message) {
        super(message);
    }
}
