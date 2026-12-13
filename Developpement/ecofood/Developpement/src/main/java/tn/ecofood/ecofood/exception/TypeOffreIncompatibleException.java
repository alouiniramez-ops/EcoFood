package tn.ecofood.ecofood.exception;

/** Le type d'offre ne correspond pas au type de commerçant (RG03). */
public class TypeOffreIncompatibleException extends EcoFoodException {
    private static final long serialVersionUID = 1L;

    public TypeOffreIncompatibleException(String message) {
        super(message);
    }
}
