package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalTime;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;

/** Niveau 4 : Utilisateur -> Commercant -> CommercantReservable -> Restaurant. */
public class Restaurant extends CommercantReservable {
    private boolean universitaire;

    public Restaurant(String email, String motDePasse, String telephone, Localisation localisation,
                      String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture,
                      boolean universitaire) {
        super(email, motDePasse, telephone, localisation, nomEtablissement, heureOuverture, heureFermeture);
        this.universitaire = universitaire;
    }

    @Override
    public TypeEtablissement getTypeEtablissement() {
        return TypeEtablissement.RESTAURANT;
    }

    public boolean isUniversitaire() { return universitaire; }
    public void setUniversitaire(boolean universitaire) { this.universitaire = universitaire; }
}
