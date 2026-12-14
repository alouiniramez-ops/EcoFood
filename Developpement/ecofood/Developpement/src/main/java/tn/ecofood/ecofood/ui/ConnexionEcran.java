package tn.ecofood.ecofood.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.exception.EcoFoodException;
import tn.ecofood.ecofood.model.utilisateur.Administrateur;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.service.AuthService;
import tn.ecofood.ecofood.service.DataStore;

/** Écran de connexion (F1) : vérifie le compte puis ouvre l'espace correspondant au rôle. */
public class ConnexionEcran {
    @FXML private TextField emailField;
    @FXML private PasswordField mdpField;
    @FXML private Label erreurLabel;
    @FXML private Button connexionBtn;

    @FXML
    public void initialize() {
        erreurLabel.setText("");
    }

    @FXML
    private void seConnecter() {
        erreurLabel.setText("");
        String email = emailField.getText();
        String mdp = mdpField.getText();
        if (email == null || email.trim().isEmpty() || mdp == null || mdp.isEmpty()) {
            erreurLabel.setText("Saisissez votre e-mail et votre mot de passe.");
            return;
        }
        // DataStore renvoie une copie de la liste : on la reconstruit à chaque connexion
        AuthService auth = new AuthService(DataStore.getUtilisateurs());
        try {
            Utilisateur u = auth.connecter(email, mdp);   // ouvre la Session
            ouvrirEspace(u);
        } catch (EcoFoodException e) {
            erreurLabel.setText(e.getMessage());
        }
    }

    /** Remplit l'e-mail du profil de démonstration choisi (mot de passe : 1234). */
    @FXML
    private void choisirDemo(ActionEvent event) {
        Button b = (Button) event.getSource();
        emailField.setText((String) b.getUserData());
        mdpField.setText("1234");
        erreurLabel.setText("");
    }

    @FXML
    private void allerInscription() {
        MainApp.changerEcran("inscription.fxml");
    }

    /** Polymorphisme : chaque type d'utilisateur a son espace. */
    private void ouvrirEspace(Utilisateur u) {
        if (u instanceof Administrateur) {
            MainApp.changerEcran("admin.fxml");
        } else if (u instanceof Commercant) {
            MainApp.changerEcran("espace-commercant.fxml");
        } else if (u instanceof Beneficiaire) {
            MainApp.changerEcran("catalogue.fxml");
        }
    }

    /** À remplacer par MainApp.changerEcran("catalogue.fxml") quand l'écran d'Aisha sera poussé. */
    private void ouvrirCatalogue() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("EcoFood");
        a.setHeaderText(null);
        a.setContentText("Connexion réussie. Le catalogue sera disponible prochainement.");
        a.showAndWait();
    }
}