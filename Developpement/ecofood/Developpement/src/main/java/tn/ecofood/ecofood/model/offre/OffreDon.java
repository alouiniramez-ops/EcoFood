package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Don gratuit (souvent destiné aux associations). */
public class OffreDon extends OffreReservable {

    public OffreDon(String titre, String description, ProduitAlimentaire produit, CommercantReservable commercant,
                    BigDecimal valeurInitiale, int quantite, LocalDateTime debutRetrait, LocalDateTime finRetrait,
                    PublicCible publicCible) {
        super(titre, description, produit, commercant, valeurInitiale, BigDecimal.ZERO,
              quantite, debutRetrait, finRetrait, publicCible);
    }

    /** Un don est toujours gratuit. */
    @Override
    public BigDecimal getPrixFinal() { return BigDecimal.ZERO; }
}
