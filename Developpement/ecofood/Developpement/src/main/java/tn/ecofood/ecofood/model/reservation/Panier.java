package tn.ecofood.ecofood.model.reservation;

import tn.ecofood.ecofood.model.offre.OffreReservable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;


public class Panier {
    private UUID id;
    private LocalDateTime dateMiseAJour;
    private ArrayList<LignePanier> lignes;

    public Panier() {
        this.id = UUID.randomUUID();
        this.dateMiseAJour = LocalDateTime.now();
        this.lignes = new ArrayList<LignePanier>();
    }

    public void ajouter(OffreReservable offre, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantité invalide");
        }
        LignePanier existante = trouver(offre);
        if (existante != null) {
            existante.setQuantite(existante.getQuantite() + quantite);
        } else {
            lignes.add(new LignePanier(offre, quantite));
        }
        dateMiseAJour = LocalDateTime.now();
    }

    public void modifier(OffreReservable offre, int nouvelleQuantite) {
        if (nouvelleQuantite <= 0) {
            supprimer(offre);
            return;
        }
        LignePanier ligne = trouver(offre);
        if (ligne != null) {
            ligne.setQuantite(nouvelleQuantite);
        }
        dateMiseAJour = LocalDateTime.now();
    }

    public void supprimer(OffreReservable offre) {
        LignePanier ligne = trouver(offre);
        if (ligne != null) {
            lignes.remove(ligne);
        }
        dateMiseAJour = LocalDateTime.now();
    }

    public void vider() {
        lignes.clear();
        dateMiseAJour = LocalDateTime.now();
    }

    public boolean estVide() {
        return lignes.size() == 0;
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lignes.size(); i++) {
            total = total.add(lignes.get(i).sousTotal());
        }
        return total;
    }
    private LignePanier trouver(OffreReservable offre) {
        for (int i = 0; i < lignes.size(); i++) {
            if (lignes.get(i).getOffre() == offre) {
                return lignes.get(i);
            }
        }
        return null;
    }

    public UUID getId()
    { return id; }
    public LocalDateTime getDateMiseAJour()
    { return dateMiseAJour; }
    public ArrayList<LignePanier> getLignes() { return new ArrayList<LignePanier>(lignes); }
}
