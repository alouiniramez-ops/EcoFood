package tn.ecofood.ecofood.model.utilisateur;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Adresse d'un utilisateur (composition dans Utilisateur). Classe immuable. */
public class Localisation {
    private final String gouvernorat;
    private final String ville;
    private final String zone;
    private final String adresse;

    public Localisation(String gouvernorat, String ville, String zone, String adresse) {
        if (ville == null || ville.isBlank()) {
            throw new IllegalArgumentException("La ville est obligatoire");
        }
        if (adresse == null || adresse.isBlank()) {
            throw new IllegalArgumentException("L'adresse est obligatoire");
        }
        this.gouvernorat = nettoyer(gouvernorat);
        this.ville = ville.trim();
        this.zone = nettoyer(zone);
        this.adresse = adresse.trim();
    }

    private static String nettoyer(String s) {
        return (s == null) ? "" : s.trim();
    }

    /** Ex. : « 12 rue de la Paix, Lac 1, Tunis, Tunis ». Les champs vides sont ignorés. */
    public String adresseComplete() {
        StringBuilder sb = new StringBuilder(adresse);
        for (String partie : new String[] { zone, ville, gouvernorat }) {
            if (!partie.isEmpty() && sb.indexOf(partie) < 0) {
                sb.append(", ").append(partie);
            }
        }
        return sb.toString();
    }

    /** Lien Google Maps (F4) : recherche de l'adresse complète. */
    public String urlGoogleMaps() {
        String requete = URLEncoder.encode(adresseComplete() + ", Tunisie", StandardCharsets.UTF_8);
        return "https://www.google.com/maps/search/?api=1&query=" + requete;
    }

    public String getGouvernorat() { return gouvernorat; }
    public String getVille() { return ville; }
    public String getZone() { return zone; }
    public String getAdresse() { return adresse; }

    @Override
    public String toString() { return adresseComplete(); }
}
