package tn.ecofood.ecofood.controleur;

import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.CompteNonAutoriseException;
import tn.ecofood.ecofood.exception.TypeOffreIncompatibleException;
import tn.ecofood.ecofood.exception.ValidationException;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.service.DonneesOffre;
import tn.ecofood.ecofood.service.OffreService;

import java.math.BigDecimal;

/** Contrôleur des offres : publication, modification et retrait par le commerçant. */
public class OffreController {

    private final OffreService offreService;

    public OffreController(OffreService offreService) {
        this.offreService = offreService;
    }

    public OffreAlimentaire publier(Commercant commercant, DonneesOffre donnees)
            throws CompteNonAutoriseException, TypeOffreIncompatibleException,
            ValidationException, AccesRefuseException {

        return offreService.publier(commercant, donnees);
    }

    public void modifier(Commercant commercant, OffreAlimentaire offre,
                         String titre, String description, BigDecimal prixReduit)
            throws AccesRefuseException, ValidationException {

        offreService.modifier(commercant, offre, titre, description, prixReduit);
    }

    public void retirer(Commercant commercant, OffreAlimentaire offre)
            throws AccesRefuseException {

        offreService.retirer(commercant, offre);
    }
}

