package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalTime;
import java.util.ArrayList;

import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.Reservation;

/**
 * Niveau 3 : commerçant dont les offres peuvent être réservées (RG10).
 * Abstraite : Restaurant, Patisserie ou Boulangerie.
 */
public abstract class CommercantReservable extends Commercant {
    private final ArrayList<Reservation> reservationsRecues = new ArrayList<Reservation>();

    protected CommercantReservable(String email, String motDePasse, String telephone, Localisation localisation,
                                   String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture) {
        super(email, motDePasse, telephone, localisation, nomEtablissement, heureOuverture, heureFermeture);
    }

    /** RG10 : dons et promotions anti-gaspillage, c'est-à-dire les offres réservables. */
    @Override
    public boolean peutPublier(OffreAlimentaire offre) {
        return offre instanceof OffreReservable;
    }

    public void ajouterReservationRecue(Reservation r) {
        if (r == null) {
            throw new IllegalArgumentException("Réservation nulle");
        }
        reservationsRecues.add(r);
    }

    public void ajouterReservation(Reservation r) { ajouterReservationRecue(r); }

    public void retirerReservation(Reservation r) {
        reservationsRecues.remove(r);
    }

    public ArrayList<Reservation> getReservationsRecues() {
        return new ArrayList<Reservation>(reservationsRecues);
    }
}