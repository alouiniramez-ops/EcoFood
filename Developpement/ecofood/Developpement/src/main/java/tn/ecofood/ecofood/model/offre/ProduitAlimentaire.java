package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.CategorieProduit;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ProduitAlimentaire {
    private final UUID id;
    private final String nom;
    private final CategorieProduit categorie;
    private final BigDecimal poidsUnitaireKg;   // peut être null

    public ProduitAlimentaire(String nom, CategorieProduit categorie, BigDecimal poidsUnitaireKg) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (poidsUnitaireKg != null && poidsUnitaireKg.signum() < 0) {
            throw new IllegalArgumentException("Le poids ne peut pas être négatif");
        }
        this.id = UUID.randomUUID();
        this.nom = nom.trim();
        this.categorie = Objects.requireNonNull(categorie, "categorie");
        this.poidsUnitaireKg = poidsUnitaireKg;
    }

    /** Poids total pour une quantité ; vide si le poids unitaire n'est pas renseigné [0..1]. */
    public Optional<BigDecimal> poidsPour(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (poidsUnitaireKg == null) {
            return Optional.empty();
        }
        return Optional.of(poidsUnitaireKg.multiply(BigDecimal.valueOf(quantite)));
    }

    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public CategorieProduit getCategorie() { return categorie; }
    public BigDecimal getPoidsUnitaireKg() { return poidsUnitaireKg; }
}
