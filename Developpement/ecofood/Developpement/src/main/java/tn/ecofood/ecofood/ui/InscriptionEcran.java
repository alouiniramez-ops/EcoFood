package tn.ecofood.ecofood.ui;

import java.time.LocalTime;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.exception.EcoFoodException;
import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.utilisateur.Localisation;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.service.AuthService;
import tn.ecofood.ecofood.service.DataStore;

/** Écran d'inscription (F1) : client, association caritative ou commerçant. */
public class InscriptionEcran {
    private static final String CLIENT = "Client";
    private static final String ASSOCIATION = "Association caritative";
    private static final String COMMERCANT = "Commerçant";

    @FXML private ComboBox<String> profilCombo;
    @FXML private ComboBox<TypeEtablissement> typeEtabCombo;
    @FXML private TextField emailField;
    @FXML private PasswordField mdpField;
    @FXML private TextField telephoneField;
    @FXML private TextField gouvernoratField;
    @FXML private TextField villeField;
    @FXML private TextField zoneField;
    @FXML private TextField adresseField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField nomAssoField;
    @FXML private TextField identifiantField;
    @FXML private TextField responsableField;
    @FXML private TextField nomEtabField;
    @FXML private VBox clientBox;
    @FXML private VBox assoBox;
    @FXML private VBox commercantBox;
    @FXML private Label erreurLabel;

    @FXML
    public void initialize() {
        profilCombo.setItems(FXCollections.observableArrayList(CLIENT, ASSOCIATION, COMMERCANT));
        typeEtabCombo.setItems(FXCollections.observableArrayList(TypeEtablissement.values()));
        profilCombo.valueProperty().addListener((obs, ancien, nouveau) -> afficherSection(nouveau));
        profilCombo.setValue(CLIENT);
        afficherSection(CLIENT);
        erreurLabel.setText("");
    }

    /** N'affiche que les champs du profil choisi. */
    private void afficherSection(String profil) {
        montrer(clientBox, CLIENT.equals(profil));
        montrer(assoBox, ASSOCIATION.equals(profil));
        montrer(commercantBox, COMMERCANT.equals(profil));
    }

    private void montrer(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    @FXML
    private void creerCompte() {
        erreurLabel.setText("");
        String profil = profilCombo.getValue();
        if (profil == null) {
            erreurLabel.setText("Choisissez votre profil.");
            return;
        }
        // DataStore renvoie une copie : on la reconstruit, puis on ajoute le nouveau compte au DataStore
        AuthService auth = new AuthService(DataStore.getUtilisateurs());
        try {
            Localisation loc = new Localisation(gouvernoratField.getText(), villeField.getText(),
                    zoneField.getText(), adresseField.getText());
            String email = emailField.getText();
            String mdp = mdpField.getText();
            String tel = telephoneField.getText();
            Utilisateur cree;

            if (CLIENT.equals(profil)) {
                cree = auth.inscrireClient(email, mdp, tel, loc, nomField.getText(), prenomField.getText());
            } else if (ASSOCIATION.equals(profil)) {
                cree = auth.inscrireAssociation(email, mdp, tel, loc, nomAssoField.getText(),
                        identifiantField.getText(), responsableField.getText());
            } else {
                // le formulaire n'a pas de champ pour les horaires : valeurs par défaut
                cree = auth.inscrireCommercant(typeEtabCombo.getValue(), email, mdp, tel, loc,
                        nomEtabField.getText(), LocalTime.of(8, 0), LocalTime.of(20, 0), false);
            }

            DataStore.ajouterUtilisateur(cree);
            afficherSucces(COMMERCANT.equals(profil));
            MainApp.changerEcran("connexion.fxml");
        } catch (EcoFoodException e) {
            erreurLabel.setText(e.getMessage());
        } catch (IllegalArgumentException e) {
            erreurLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void retour() {
        MainApp.changerEcran("connexion.fxml");
    }

    private void afficherSucces(boolean commercant) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("EcoFood");
        a.setHeaderText(null);
        a.setContentText(commercant
                ? "Compte créé. Vous pourrez publier des offres après validation par l'administrateur."
                : "Compte créé. Vous pouvez maintenant vous connecter.");
        a.showAndWait();
    }
}