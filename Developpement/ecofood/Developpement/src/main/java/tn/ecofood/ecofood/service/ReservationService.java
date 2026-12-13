package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.dao.OffreDAO;
import tn.ecofood.ecofood.dao.PanierDAO;
import tn.ecofood.ecofood.dao.ReservationDAO;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.AnnulationImpossibleException;
import tn.ecofood.ecofood.exception.OffreInvalideException;
import tn.ecofood.ecofood.exception.PanierVideException;
import tn.ecofood.ecofood.exception.ReservationRefuseeException;
import tn.ecofood.ecofood.exception.StockInsuffisantException;
import tn.ecofood.ecofood.exception.TransitionInvalideException;
import tn.ecofood.ecofood.model.enums.StatutOffre;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.LignePanier;
import tn.ecofood.ecofood.model.reservation.LigneReservation;
import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class ReservationService {
    private PanierDAO panierDAO = new PanierDAO();
    private OffreDAO offreDAO = new OffreDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();
    private NotificationService notifications = DataStore.getNotifications();

    private ArrayList<Reservation> reservationsEnregistrees = new ArrayList<Reservation>();
    private ArrayList<LignePanier> stocksDeduits = new ArrayList<LignePanier>();

    public ArrayList<Reservation> confirmer(Beneficiaire b) throws ReservationRefuseeException {
        verifierRole(b);
        ouvrirTransaction();
        Panier panier = panierDAO.chargerPanier(b);
        if (panier.estVide()) {
            rollback();
            throw new PanierVideException("Votre panier est vide.");
        }
        ArrayList<LignePanier> lignes = panier.getLignes();

        for (int i = 0; i < lignes.size(); i++) {
            OffreAlimentaire o = offreDAO.relire(lignes.get(i).getOffre().getId());
            if (o == null || !(o instanceof OffreReservable) || o.getStatut() == StatutOffre.RETIREE
                    || o.estExpiree() || !b.peutRecevoir(o)) {
                rollback();
                throw new OffreInvalideException("« " + lignes.get(i).getOffre().getTitre()
                        + " » n'est plus réservable (expirée, retirée ou non destinée à votre profil).");
            }
        }

        ArrayList<CommercantReservable> commercants = regrouperParCommercant(lignes);
        ArrayList<Reservation> creees = new ArrayList<Reservation>();
        for (int c = 0; c < commercants.size(); c++) {
            CommercantReservable commercant = commercants.get(c);
            ArrayList<LignePanier> lignesDuCommercant = lignesDe(lignes, commercant);

            Reservation r = creerReservation(b, commercant, lignesDuCommercant);
            reservationDAO.enregistrer(r);
            reservationsEnregistrees.add(r);

            for (int i = 0; i < lignesDuCommercant.size(); i++) {
                LignePanier l = lignesDuCommercant.get(i);
                int lignesAffectees = offreDAO.decrementerStock(l.getOffre().getId(), l.getQuantite());
                if (lignesAffectees == 0) {
                    rollback();
                    throw new StockInsuffisantException("Stock insuffisant pour « " + l.getOffre().getTitre()
                            + " » : " + l.getOffre().getQuantiteDisponible() + " disponible(s).");
                }
                stocksDeduits.add(l);
            }
            creees.add(r);
        }

        panierDAO.viderPanier(b);
        commit();

        for (int i = 0; i < creees.size(); i++) {
            Reservation r = creees.get(i);
            notifications.notifier(b, "Réservation confirmée chez " + r.getCommercant().getNomAffiche()
                    + " (" + r.total() + " DT).");
            notifications.notifier(r.getCommercant(), "Nouvelle réservation de " + b.getNomAffiche() + ".");
        }
        return creees;
    }

    private void verifierRole(Beneficiaire b) throws ReservationRefuseeException {
        if (!b.estActif()) {
            throw new ReservationRefuseeException("Votre compte est inactif ou suspendu.");
        }
    }

    private ArrayList<CommercantReservable> regrouperParCommercant(ArrayList<LignePanier> lignes) {
        ArrayList<CommercantReservable> commercants = new ArrayList<CommercantReservable>();
        for (int i = 0; i < lignes.size(); i++) {
            CommercantReservable c = lignes.get(i).getOffre().getCommercant();
            if (!commercants.contains(c)) {
                commercants.add(c);
            }
        }
        return commercants;
    }

    private ArrayList<LignePanier> lignesDe(ArrayList<LignePanier> lignes, CommercantReservable c) {
        ArrayList<LignePanier> resultat = new ArrayList<LignePanier>();
        for (int i = 0; i < lignes.size(); i++) {
            if (lignes.get(i).getOffre().getCommercant() == c) {
                resultat.add(lignes.get(i));
            }
        }
        return resultat;
    }

    private Reservation creerReservation(Beneficiaire b, CommercantReservable c, ArrayList<LignePanier> lignes) {
        Reservation r = new Reservation(b, c);
        for (int i = 0; i < lignes.size(); i++) {
            r.ajouterLigne(lignes.get(i).getOffre(), lignes.get(i).getQuantite());
        }
        return r;
    }

    public Reservation changerEtat(UUID reservationId, StatutReservation cible, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        Reservation r = reservationDAO.charger(reservationId);
        if (r == null) {
            throw new TransitionInvalideException("Réservation introuvable.");
        }
        verifierProprietaire(r, c);
        StatutReservation actuel = r.getStatut();
        if (horsDelai(r) && !actuel.estTerminal()) {
            expirer(r);
            throw new TransitionInvalideException("La réservation a expiré : la fin de retrait est dépassée.");
        }
        if (!actuel.peutPasserA(cible)) {
            throw new TransitionInvalideException("Transition interdite : " + actuel + " -> " + cible + ".");
        }
        int lignesAffectees = reservationDAO.mettreAJourStatut(reservationId, cible, actuel);
        if (lignesAffectees == 0) {
            throw new TransitionInvalideException("La réservation a été modifiée entre-temps.");
        }
        if (cible == StatutReservation.RECUPEREE) {
            reservationDAO.enregistrerDateRecuperation(reservationId, LocalDateTime.now());
            mettreAJourStatistiques(r);
        }
        notifierChangement(r);
        return r;
    }

    public void demarrerPreparation(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.EN_PREPARATION, c);
    }

    public void marquerPrete(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.PRETE, c);
    }

    public void marquerRecuperee(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.RECUPEREE, c);
    }

    public void annuler(Reservation r, Utilisateur par, String motif)
            throws AccesRefuseException, AnnulationImpossibleException {
        annuler(r.getId(), par, motif);
    }

    public void annuler(UUID reservationId, Utilisateur par, String motif)
            throws AccesRefuseException, AnnulationImpossibleException {
        Reservation r = reservationDAO.charger(reservationId);
        if (r == null) {
            throw new AnnulationImpossibleException("Réservation introuvable.");
        }
        verifierProprietaire(r, par);
        if (!r.peutEtreAnnuleePar(par.getRole())) {
            throw new AnnulationImpossibleException("Annulation impossible : la réservation est « "
                    + r.getStatut() + " ».");
        }
        if (motif == null || motif.trim().isEmpty()) {
            throw new AnnulationImpossibleException("Le motif d'annulation est obligatoire.");
        }

        ouvrirTransaction();
        int lignesAffectees = reservationDAO.mettreAJourStatut(reservationId, motif, par.getRole(), r.getStatut());
        if (lignesAffectees == 0) {
            rollback();
            throw new AnnulationImpossibleException("La réservation a déjà été modifiée.");
        }
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            OffreAlimentaire o = offreDAO.relire(lignes.get(i).getOffre().getId());
            if (o != null && encoreValide(o)) {
                offreDAO.incrementerStock(o.getId(), lignes.get(i).getQuantite());
            }
        }
        commit();
        notifications.notifier(r.getBeneficiaire(), "Réservation chez " + r.getCommercant().getNomAffiche()
                + " annulée : " + motif);
        notifications.notifier(r.getCommercant(), "Réservation de " + r.getBeneficiaire().getNomAffiche()
                + " annulée : " + motif);
    }

    public void expirerReservations() {
        ArrayList<Reservation> reservations = DataStore.getReservations();
        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            if (!r.estTerminale() && horsDelai(r)) {
                expirer(r);
            }
        }
    }

    private void expirer(Reservation r) {
        if (reservationDAO.mettreAJourStatut(r.getId(), StatutReservation.EXPIREE, r.getStatut()) == 1) {
            ArrayList<LigneReservation> lignes = r.getLignes();
            for (int i = 0; i < lignes.size(); i++) {
                if (encoreValide(lignes.get(i).getOffre())) {
                    offreDAO.incrementerStock(lignes.get(i).getOffre().getId(), lignes.get(i).getQuantite());
                }
            }
            notifications.notifier(r.getBeneficiaire(), "Votre réservation chez "
                    + r.getCommercant().getNomAffiche() + " a expiré.");
        }
    }

    private void verifierProprietaire(Reservation r, Utilisateur u) throws AccesRefuseException {
        if (u != r.getBeneficiaire() && u != r.getCommercant()) {
            throw new AccesRefuseException("Accès refusé : cette réservation ne vous concerne pas.");
        }
    }

    private boolean horsDelai(Reservation r) {
        LocalDateTime maintenant = LocalDateTime.now();
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            if (!maintenant.isAfter(lignes.get(i).getOffre().getFinRetrait())) {
                return false;
            }
        }
        return true;
    }

    private boolean encoreValide(OffreAlimentaire o) {
        return (o.getStatut() == StatutOffre.ACTIVE || o.getStatut() == StatutOffre.EPUISEE) && !o.estExpiree();
    }

    private void mettreAJourStatistiques(Reservation r) {
        int articles = 0;
        BigDecimal poids = BigDecimal.ZERO;
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            LigneReservation l = lignes.get(i);
            articles += l.getQuantite();
            if (l.getOffre().getProduit().poidsPour(l.getQuantite()).isPresent()) {
                poids = poids.add(l.getOffre().getProduit().poidsPour(l.getQuantite()).get());
            }
        }
        DataStore.getStatistiques().enregistrer(articles, poids, r.economieTotale());
    }

    private void notifierChangement(Reservation r) {
        String commerce = r.getCommercant().getNomAffiche();
        String message;
        switch (r.getStatut()) {
            case EN_PREPARATION:
                message = "Votre réservation chez " + commerce + " est en préparation.";
                break;
            case PRETE:
                message = "Votre réservation chez " + commerce + " est prête à récupérer.";
                break;
            case RECUPEREE:
                message = "Récupération confirmée chez " + commerce + ". Merci pour votre geste anti-gaspillage !";
                break;
            default:
                message = "Votre réservation est passée au statut " + r.getStatut() + ".";
        }
        notifications.notifier(r.getBeneficiaire(), message);
    }

    private void ouvrirTransaction() {
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }

    private void commit() {
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }

    private void rollback() {
        for (int i = 0; i < stocksDeduits.size(); i++) {
            LignePanier l = stocksDeduits.get(i);
            offreDAO.incrementerStock(l.getOffre().getId(), l.getQuantite());
        }
        for (int i = 0; i < reservationsEnregistrees.size(); i++) {
            reservationDAO.supprimer(reservationsEnregistrees.get(i));
        }
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }
}
