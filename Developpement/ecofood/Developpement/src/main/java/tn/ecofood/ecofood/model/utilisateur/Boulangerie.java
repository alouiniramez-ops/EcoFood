package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalTime;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;

public class Boulangerie extends CommercantReservable {

    public Boulangerie(String email, String motDePasse, String telephone, Localisation localisation,
              String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture) {
        super(email, motDePasse, telephone, localisation, nomEtablissement, heureOuverture, heureFermeture);
    }

    @Override
    public TypeEtablissement getTypeEtablissement() {
        return TypeEtablissement.BOULANGERIE;
    }
}
