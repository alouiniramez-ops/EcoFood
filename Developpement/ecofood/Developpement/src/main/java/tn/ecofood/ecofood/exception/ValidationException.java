package tn.ecofood.ecofood.exception;

/** Donnée saisie invalide : e-mail, mot de passe, prix, quantité, dates (RG02, RG06 à RG09). */
public class ValidationException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
