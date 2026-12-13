package tn.ecofood.ecofood.model.enums;
public enum StatutReservation {
	CONFIRMEE, 
	EN_PREPARATION, 
	PRETE, 
	RECUPEREE, 
	ANNULEE, 
	EXPIREE ; 
	 /** Vérifie si le passage vers le statut cible est autorisé. */
    public boolean peutPasserA(StatutReservation cible) {
        if (estTerminal()) {
            return false;                       // un statut terminal ne change plus
        }
        if (cible == ANNULEE || cible == EXPIREE) {
            return true;                        // possible depuis tout statut non terminal
        }
        switch (this) {
            case CONFIRMEE:
                return cible == EN_PREPARATION;
            case EN_PREPARATION:
                return cible == PRETE;
            case PRETE:
                return cible == RECUPEREE;
            default:
                return false;
        }
    }

    /** Un statut terminal ne peut plus changer. */
    public boolean estTerminal() {
        return this == RECUPEREE || this == ANNULEE || this == EXPIREE;
    }

}
