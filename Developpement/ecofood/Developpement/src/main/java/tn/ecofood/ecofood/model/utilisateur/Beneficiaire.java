package tn.ecofood.ecofood.model.utilisateur;

import java.util.ArrayList;

import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.reservation.Reservation;

/** Acheteur (Client ou AssociationCaritative) : possède un panier et effectue des réservations. */
public abstract class Beneficiaire extends Utilisateur {
    private final Panier panier;
    private final ArrayList<Reservation> reservations = new ArrayList<Reservation>();

    protected Beneficiaire(String email, String motDePasse, String telephone, Localisation localisation) {
        super(email, motDePasse, telephone, localisation);
        this.panier = new Panier();
    }

    /** Polymorphisme : ce bénéficiaire fait-il partie du public cible de l'offre ? (RG04) */
    public abstract boolean peutRecevoir(OffreAlimentaire offre);

    public Panier getPanier() {
        return panier;
    }

    public void ajouterReservation(Reservation r) {
        if (r == null) {
            throw new IllegalArgumentException("Réservation nulle");
        }
        reservations.add(r);
    }

    public void retirerReservation(Reservation r) {
        reservations.remove(r);
    }

    public ArrayList<Reservation> getReservations() {
        return new ArrayList<Reservation>(reservations);
    }
}