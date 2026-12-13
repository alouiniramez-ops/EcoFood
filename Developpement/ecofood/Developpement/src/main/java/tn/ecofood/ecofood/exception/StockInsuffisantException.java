package tn.ecofood.ecofood.exception;

/** La quantité demandée dépasse le stock disponible (RG15). */
public class StockInsuffisantException extends ReservationRefuseeException {
    private static final long serialVersionUID = 1L;

    public StockInsuffisantException(String message) {
        super(message);
    }
}
