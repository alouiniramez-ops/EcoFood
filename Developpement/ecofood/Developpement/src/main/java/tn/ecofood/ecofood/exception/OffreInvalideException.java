package tn.ecofood.ecofood.exception;

/** Offre expirée, retirée, hors période de retrait ou non destinée à ce rôle (RG04, RG09). */
public class OffreInvalideException extends ReservationRefuseeException {
    private static final long serialVersionUID = 1L;

    public OffreInvalideException(String message) {
        super(message);
    }
}
