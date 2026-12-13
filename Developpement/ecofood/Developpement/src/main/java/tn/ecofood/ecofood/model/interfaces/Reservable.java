package tn.ecofood.ecofood.model.interfaces;

/**
 * Contrat pour tout objet qu'on peut réserver avec gestion du stock.
 * Implémentée par OffreReservable (règles RG1 et RG2).
 */
public interface Reservable {

    /** Vrai si la quantité q peut être réservée (stock suffisant, offre valide). */
    boolean peutEtreReservee(int q);

    /** Retire q du stock. Lève une exception si impossible. */
    void reserver(int q);

    /** Remet q dans le stock (par exemple après une annulation). */
    void libererQuantite(int q);
}
