package tn.ecofood.ecofood.exception;

/** Compte suspendu, inactif, ou commerçant pas encore validé par l'administrateur (RG22, D06). */
public class CompteNonAutoriseException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public CompteNonAutoriseException(String message) {
        super(message);
    }
}
