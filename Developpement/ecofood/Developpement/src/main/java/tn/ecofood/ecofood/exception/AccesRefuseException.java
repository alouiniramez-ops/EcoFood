package tn.ecofood.ecofood.exception;

/** Identifiants incorrects, rôle non autorisé ou action sur une ressource d'autrui (RG01, RG16). */
public class AccesRefuseException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public AccesRefuseException(String message) {
        super(message);
    }
}
