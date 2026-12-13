package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Invendu ou panier anti-gaspillage à prix réduit. */
public class OffrePromotionReservable extends OffreReservable {

    public OffrePromotionReservable(String titre, String description, ProduitAlimentaire produit,
                                    CommercantReservable commercant, BigDecimal prixInitial, BigDecimal prixReduit,
                                    int quantite, LocalDateTime debutRetrait, LocalDateTime finRetrait,
                                    PublicCible publicCible) {
        super(titre, description, produit, commercant, prixInitial, prixReduit,
              quantite, debutRetrait, finRetrait, publicCible);
    }

    @Override
    public BigDecimal getPrixFinal() { return getPrixReduit(); }

    /** Taux de réduction en %. */
    public BigDecimal getTauxReduction() {
        if (getPrixInitial().signum() == 0) return BigDecimal.ZERO;
        return getReduction().multiply(BigDecimal.valueOf(100))
                .divide(getPrixInitial(), 0, RoundingMode.HALF_UP);
    }
}
