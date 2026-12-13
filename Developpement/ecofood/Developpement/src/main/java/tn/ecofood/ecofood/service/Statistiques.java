package tn.ecofood.ecofood.service;

import java.math.BigDecimal;

public class Statistiques {
    private int reservationsRecuperees;
    private int articlesSauves;
    private BigDecimal poidsSauveKg = BigDecimal.ZERO;
    private BigDecimal economieTotale = BigDecimal.ZERO;

    void enregistrer(int articles, BigDecimal poidsKg, BigDecimal economie) {
        reservationsRecuperees++;
        articlesSauves += articles;
        poidsSauveKg = poidsSauveKg.add(poidsKg);
        economieTotale = economieTotale.add(economie);
    }

    public int getReservationsRecuperees() { return reservationsRecuperees; }
    public int getArticlesSauves() { return articlesSauves; }
    public BigDecimal getPoidsSauveKg() { return poidsSauveKg; }
    public BigDecimal getEconomieTotale() { return economieTotale; }

    @Override
    public String toString() {
        return reservationsRecuperees + " récupération(s), " + articlesSauves + " article(s) sauvé(s), "
                + poidsSauveKg + " kg, " + economieTotale + " DT économisés";
    }
}
