package tn.ecofood.ecofood.model.reservation;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import java.math.BigDecimal;
public class LignePanier {
    private final OffreReservable offre;
    private int quantite;

    LignePanier(OffreReservable offre, int quantite) {
        this.offre = offre;
        this.quantite = quantite;
    }

    public BigDecimal sousTotal() {
        return offre.getPrixFinal().multiply(BigDecimal.valueOf(quantite));
    }

    public boolean estValide() { return offre.peutEtreReservee(quantite); }

    void setQuantite(int quantite) {
        this.quantite = quantite; }
    public OffreReservable getOffre()
    { return offre; }
    public int getQuantite()
    { return quantite; }
}
