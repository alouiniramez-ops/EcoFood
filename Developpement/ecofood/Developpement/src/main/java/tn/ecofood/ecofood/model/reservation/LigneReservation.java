package tn.ecofood.ecofood.model.reservation;

import java.math.BigDecimal;

import tn.ecofood.ecofood.model.offre.OffreReservable;

public class LigneReservation {
    private final OffreReservable offre;
    private final int quantite;
    private final BigDecimal prixInitialConfirme;
    private final BigDecimal prixUnitaireConfirme;

    LigneReservation(OffreReservable offre, int quantite) {
        if (offre == null) {
            throw new IllegalArgumentException("Offre nulle");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        this.offre = offre;
        this.quantite = quantite;
        this.prixInitialConfirme = offre.getPrixInitial();
        this.prixUnitaireConfirme = offre.getPrixFinal();
    }

    public BigDecimal sousTotal() {
        return prixUnitaireConfirme.multiply(BigDecimal.valueOf(quantite));
    }

    public BigDecimal economie() {
        return prixInitialConfirme.subtract(prixUnitaireConfirme).multiply(BigDecimal.valueOf(quantite));
    }

    public OffreReservable getOffre() { return offre; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixInitialConfirme() { return prixInitialConfirme; }
    public BigDecimal getPrixUnitaireConfirme() { return prixUnitaireConfirme; }

    @Override
    public String toString() {
        return quantite + " x " + offre.getTitre() + " — " + sousTotal() + " DT";
    }
}
