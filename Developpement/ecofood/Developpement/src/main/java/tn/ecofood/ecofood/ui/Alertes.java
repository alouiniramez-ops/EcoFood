package tn.ecofood.ecofood.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/** Boîtes de dialogue simples. */
public final class Alertes {
    private Alertes() {}

    public static void info(String message) {
        afficher(Alert.AlertType.INFORMATION, message);
    }

    public static void erreur(String message) {
        afficher(Alert.AlertType.ERROR, message);
    }

    public static boolean confirmer(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle("EcoFood");
        a.setHeaderText(null);
        Optional<ButtonType> reponse = a.showAndWait();
        return reponse.isPresent() && reponse.get() == ButtonType.YES;
    }

    /** Demande un texte (par exemple le motif d'un refus) ; null si l'utilisateur annule. */
    public static String saisir(String question) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("EcoFood");
        d.setHeaderText(null);
        d.setContentText(question);
        Optional<String> reponse = d.showAndWait();     // JavaFX retourne un Optional
        if (reponse.isPresent()) {
            return reponse.get();
        }
        return null;
    }

    private static void afficher(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setTitle("EcoFood");
        a.setHeaderText(null);
        a.showAndWait();
    }
}
