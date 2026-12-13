package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Promotion de grande surface : consultation seulement, adresse visible par les clients. */
public class PromotionGrandeSurface extends OffreAlimentaire {
    private final BigDecimal tauxReduction;   // en %, ex. 30

    public PromotionGrandeSurface(String titre, String description, ProduitAlimentaire produit, GrandeSurface magasin,
                                  BigDecimal prixInitial, BigDecimal tauxReduction, int quantite,
                                  LocalDateTime dateLimite) {
        super(titre, description, produit, magasin, prixInitial,
              calculer(prixInitial, tauxReduction), quantite, dateLimite, PublicCible.CLIENT);
        this.tauxReduction = tauxReduction;
    }

    private static BigDecimal calculer(BigDecimal prix, BigDecimal taux) {
        BigDecimal facteur = BigDecimal.ONE.subtract(taux.divide(BigDecimal.valueOf(100)));
        return prix.multiply(facteur).setScale(3, RoundingMode.HALF_UP);
    }

    /** RG5 : prix final = prix initial diminué du taux de réduction. */
    @Override
    public BigDecimal getPrixFinal() {
        return calculer(getPrixInitial(), tauxReduction);
    }

    public BigDecimal getTauxReduction() { return tauxReduction; }

    /** Adresse du magasin, affichée uniquement aux clients. */
    public String getAdresseMagasin() {
        return getCommercant().getLocalisation() == null ? "" : getCommercant().getLocalisation().adresseComplete();
    }
}
