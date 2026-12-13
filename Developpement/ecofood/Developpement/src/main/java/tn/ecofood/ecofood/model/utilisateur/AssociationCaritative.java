package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

/** Association caritative : peut réserver les offres destinées aux associations (dons compris). */
public class AssociationCaritative extends Beneficiaire {
    private final String nom;
    private final String identifiantAssociatif;
    private String responsable;

    public AssociationCaritative(String email, String motDePasse, String telephone, Localisation localisation,
                                 String nom, String identifiantAssociatif, String responsable) {
        super(email, motDePasse, telephone, localisation);
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'association est obligatoire");
        }
        if (identifiantAssociatif == null || identifiantAssociatif.isBlank()) {
            throw new IllegalArgumentException("L'identifiant associatif est obligatoire");
        }
        this.nom = nom.trim();
        this.identifiantAssociatif = identifiantAssociatif.trim();
        this.responsable = (responsable == null) ? "" : responsable.trim();
    }

    @Override
    public boolean peutRecevoir(OffreAlimentaire offre) {
        return offre != null && offre.getPublicCible().accepte(getRole());
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.ASSOCIATION;
    }

    @Override
    public String getNomAffiche() {
        return nom;
    }

    public String getNom() { return nom; }
    public String getIdentifiantAssociatif() { return identifiantAssociatif; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) {
        this.responsable = (responsable == null) ? "" : responsable.trim();
    }
}
