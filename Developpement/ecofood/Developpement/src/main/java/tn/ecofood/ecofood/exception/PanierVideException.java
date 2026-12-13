package tn.ecofood.ecofood.exception;

/** Confirmation impossible : le panier ne contient aucune ligne. */
public class PanierVideException extends ReservationRefuseeException {
    private static final long serialVersionUID = 1L;

    public PanierVideException(String message) {
        super(message);
    }

    public PanierVideException() {
        super("Le panier est vide");
    }
}
