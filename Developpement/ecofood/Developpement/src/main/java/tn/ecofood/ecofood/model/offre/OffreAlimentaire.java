package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.StatutOffre;
import tn.ecofood.ecofood.model.interfaces.Expirable;
import tn.ecofood.ecofood.model.utilisateur.Commercant;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/** Classe mère de toutes les offres. Implémente l'interface Expirable. */
public abstract class OffreAlimentaire implements Expirable {
    private final UUID id;
    private String titre;
    private String description;
    private String imageUrl;
    private BigDecimal prixInitial;
    private BigDecimal prixReduit;
    private final int quantiteInitiale;
    private int quantiteDisponible;
    private final LocalDateTime datePublication;
    private LocalDateTime dateLimite;
    private ArrayList<String> allergenes = new ArrayList<String>();
    private String conditionsConservation;
    private StatutOffre statut;
    private PublicCible publicCible;
    private final ProduitAlimentaire produit;
    private final Commercant commercant;

    protected OffreAlimentaire(String titre, String description, ProduitAlimentaire produit, Commercant commercant,
                               BigDecimal prixInitial, BigDecimal prixReduit, int quantite,
                               LocalDateTime dateLimite, PublicCible publicCible) {
        if (quantite <= 0) throw new IllegalArgumentException("La quantité doit être positive");
        if (prixReduit.compareTo(prixInitial) > 0) throw new IllegalArgumentException("Prix réduit > prix initial");
        this.id = UUID.randomUUID();
        this.titre = titre;
        this.description = description;
        this.produit = produit;
        this.commercant = commercant;
        this.prixInitial = prixInitial;
        this.prixReduit = prixReduit;
        this.quantiteInitiale = quantite;
        this.quantiteDisponible = quantite;
        this.dateLimite = dateLimite;
        this.publicCible = publicCible;
        this.datePublication = LocalDateTime.now();
        this.statut = StatutOffre.ACTIVE;
    }

    /** Polymorphisme : chaque type d'offre calcule son prix final différemment. */
    public abstract BigDecimal getPrixFinal();

    /** Montant économisé par unité. */
    public BigDecimal getReduction() {
        return prixInitial.subtract(getPrixFinal());
    }

    /** Disponible = active, non expirée et en stock. Utilise estExpiree() de l'interface. */
    public boolean estDisponible() {
        return statut == StatutOffre.ACTIVE && !estExpiree() && quantiteDisponible > 0;
    }

    public void retirer() { statut = StatutOffre.RETIREE; }

    /** Seules les sous-classes peuvent modifier le stock (encapsulation, RG2). */
    protected void setQuantiteDisponible(int q) {
        if (q < 0) throw new IllegalStateException("Le stock ne peut pas être négatif");
        this.quantiteDisponible = q;
        if (q == 0) statut = StatutOffre.EPUISEE;
        else if (statut == StatutOffre.EPUISEE) statut = StatutOffre.ACTIVE;
    }

    @Override
    public LocalDateTime getDateLimite() {
        return dateLimite;
    }

    /** Implémentation de l'interface Expirable : vrai si la date limite est dépassée (RG09). */
    @Override
    public boolean estExpiree() {
        return dateLimite != null && LocalDateTime.now().isAfter(dateLimite);
    }

    // Modification par le commerçant (F8)
    public void modifier(String titre, String description, BigDecimal prixReduit, LocalDateTime dateLimite) {
        if (prixReduit.compareTo(prixInitial) > 0) throw new IllegalArgumentException("Prix réduit > prix initial");
        this.titre = titre;
        this.description = description;
        this.prixReduit = prixReduit;
        this.dateLimite = dateLimite;
    }

    public void ajouterAllergene(String a) { allergenes.add(a); }
    public void setConditionsConservation(String c) { this.conditionsConservation = c; }
    public void setImageUrl(String url) { this.imageUrl = url; }

    public UUID getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getPrixInitial() { return prixInitial; }
    public BigDecimal getPrixReduit() { return prixReduit; }
    public int getQuantiteInitiale() { return quantiteInitiale; }
    public int getQuantiteDisponible() { return quantiteDisponible; }
    public LocalDateTime getDatePublication() { return datePublication; }
    public ArrayList<String> getAllergenes() { return new ArrayList<String>(allergenes); }
    public String getConditionsConservation() { return conditionsConservation; }
    public StatutOffre getStatut() { return statut; }
    public PublicCible getPublicCible() { return publicCible; }
    public ProduitAlimentaire getProduit() { return produit; }
    public Commercant getCommercant() { return commercant; }

    @Override
    public String toString() { return titre + " — " + getPrixFinal() + " DT"; }
}
