package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.interfaces.Reservable;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Offre qu'on peut réserver. Implémente l'interface Reservable. */
public abstract class OffreReservable extends OffreAlimentaire implements Reservable {
    private LocalDateTime debutRetrait;
    private LocalDateTime finRetrait;

    protected OffreReservable(String titre, String description, ProduitAlimentaire produit,
                              CommercantReservable commercant, BigDecimal prixInitial, BigDecimal prixReduit,
                              int quantite, LocalDateTime debutRetrait, LocalDateTime finRetrait,
                              PublicCible publicCible) {
        super(titre, description, produit, commercant, prixInitial, prixReduit, quantite, finRetrait, publicCible);
        if (finRetrait.isBefore(debutRetrait)) throw new IllegalArgumentException("Fin de retrait avant le début");
        this.debutRetrait = debutRetrait;
        this.finRetrait = finRetrait;
    }

    /** RG1 + RG2 : offre valide et stock suffisant. */
    @Override
    public boolean peutEtreReservee(int q) {
        return q > 0 && estDisponible() && q <= getQuantiteDisponible();
    }

    @Override
    public void reserver(int q) {
        if (!peutEtreReservee(q)) {
            throw new IllegalStateException("Impossible de réserver " + q + " x " + getTitre());
        }
        setQuantiteDisponible(getQuantiteDisponible() - q);
    }

    @Override
    public void libererQuantite(int q) {
        int nouvelle = Math.min(getQuantiteDisponible() + q, getQuantiteInitiale());
        setQuantiteDisponible(nouvelle);
    }

    @Override
    public CommercantReservable getCommercant() {
        return (CommercantReservable) super.getCommercant();
    }

    public LocalDateTime getDebutRetrait() { return debutRetrait; }
    public LocalDateTime getFinRetrait() { return finRetrait; }
}
