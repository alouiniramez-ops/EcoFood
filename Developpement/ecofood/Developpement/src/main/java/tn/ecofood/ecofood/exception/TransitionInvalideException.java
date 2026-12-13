package tn.ecofood.ecofood.exception;

/** Changement de statut de réservation interdit (RG17). */
public class TransitionInvalideException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public TransitionInvalideException(String message) {
        super(message);
    }
}
