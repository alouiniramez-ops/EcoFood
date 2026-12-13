package tn.ecofood.ecofood.model.enums;
public enum PublicCible {
	CLIENT, 
	ASSOCIATION,
	TOUS ;
	/** Indique si un utilisateur de ce rôle peut voir l'offre. */
    public boolean accepte(RoleUtilisateur role) {
        if (this == TOUS) {
            return role == RoleUtilisateur.CLIENT || role == RoleUtilisateur.ASSOCIATION;
        }
        if (this == CLIENT) {
            return role == RoleUtilisateur.CLIENT;
        }
        return role == RoleUtilisateur.ASSOCIATION;
    }
}
