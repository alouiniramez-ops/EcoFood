package tn.ecofood.ecofood.exception;

/**
 * Racine de toutes les exceptions métier d'EcoFood (exception contrôlée).
 * Le message est destiné à être affiché tel quel à l'utilisateur.
 */
public class EcoFoodException extends Exception {
    private static final long serialVersionUID = 1L;

    public EcoFoodException(String message) {
        super(message);
    }
}
