package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

public class Client extends Beneficiaire {
    private final String nom;
    private final String prenom;

    public Client(String email, String motDePasse, String telephone, Localisation localisation,
                  String nom, String prenom) {
        super(email, motDePasse, telephone, localisation);
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        this.nom = nom.trim();
        this.prenom = prenom.trim();
    }

    @Override
    public boolean peutRecevoir(OffreAlimentaire offre) {
        return offre != null && offre.getPublicCible().accepte(getRole());
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.CLIENT;
    }

    @Override
    public String getNomAffiche() {
        return prenom + " " + nom;
    }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
}
