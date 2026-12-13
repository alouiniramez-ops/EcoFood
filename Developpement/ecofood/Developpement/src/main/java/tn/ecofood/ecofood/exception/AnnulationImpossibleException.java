package tn.ecofood.ecofood.exception;

/** La réservation ne peut plus être annulée (D07). */
public class AnnulationImpossibleException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public AnnulationImpossibleException(String message) {
        super(message);
    }
}
