package tn.ecofood.ecofood.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.controleur.Controleurs;
import tn.ecofood.ecofood.exception.ReservationRefuseeException;
import tn.ecofood.ecofood.model.reservation.LignePanier;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.service.Session;

import java.util.ArrayList;

/** Écran 3 : panier et confirmation de la réservation  */
public class PanierEcran {
    @FXML private Label utilisateurLabel;
    @FXML private TableView<LignePanier> panierTable;
    @FXML private TableColumn<LignePanier, String> colOffre;
    @FXML private TableColumn<LignePanier, String> colCommerce;
    @FXML private TableColumn<LignePanier, String> colQuantite;
    @FXML private TableColumn<LignePanier, String> colPrixUnitaire;
    @FXML private TableColumn<LignePanier, String> colSousTotal;
    @FXML private TableColumn<LignePanier, String> colEtat;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private Label totalLabel;
    @FXML private Label erreurLabel;
    @FXML private Button confirmerBtn;

    private Beneficiaire beneficiaire;

    @FXML
    public void initialize() {
        beneficiaire = (Beneficiaire) Session.get();
        utilisateurLabel.setText(beneficiaire.getNomAffiche() + " · " + beneficiaire.getRole());

        colOffre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOffre().getTitre()));
        colCommerce.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOffre().getCommercant().getNomAffiche()));
        colQuantite.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantite())));
        colPrixUnitaire.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().getOffre().getPrixFinal())));
        colSousTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().sousTotal())));
        colEtat.setCellValueFactory(c -> new SimpleStringProperty(Format.etat(c.getValue())));

        quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));
        panierTable.getSelectionModel().selectedItemProperty().addListener((obs, a, l) -> {
            if (l != null) quantiteSpinner.getValueFactory().setValue(l.getQuantite());
        });
        erreurLabel.setText("");
        rafraichir();
    }

    private void rafraichir() {
        panierTable.setItems(FXCollections.observableArrayList(beneficiaire.getPanier().getLignes()));
        panierTable.refresh();
        totalLabel.setText("Total : " + Format.prix(beneficiaire.getPanier().total()));
        confirmerBtn.setDisable(beneficiaire.getPanier().estVide());
    }

    @FXML
    private void modifierQuantite() {
        LignePanier l = panierTable.getSelectionModel().getSelectedItem();
        if (l == null) { erreurLabel.setText("Sélectionnez une ligne du panier."); return; }
        Controleurs.panier().modifier(beneficiaire, l.getOffre(), quantiteSpinner.getValue());
        erreurLabel.setText("");
        rafraichir();
    }

    @FXML
    private void retirerLigne() {
        LignePanier l = panierTable.getSelectionModel().getSelectedItem();
        if (l == null) { erreurLabel.setText("Sélectionnez une ligne du panier."); return; }
        Controleurs.panier().supprimer(beneficiaire, l.getOffre());
        erreurLabel.setText("");
        rafraichir();
    }

    @FXML
    private void viderPanier() {
        if (Alertes.confirmer("Vider tout le panier ?")) {
            Controleurs.panier().vider(beneficiaire);
            rafraichir();
        }
    }

    @FXML
    private void confirmer() {
        try {
            ArrayList<Reservation> creees = Controleurs.panier().confirmer(beneficiaire);
            Alertes.info(creees.size() + " réservation(s) confirmée(s), une par commerçant.\n"
                    + "Vous serez notifié quand elle sera prête à récupérer.");
            MainApp.changerEcran("mes-reservations.fxml");
        } catch (ReservationRefuseeException e) {
            // F6 : afficher le motif et laisser corriger le panier
            erreurLabel.setText("Réservation refusée : " + e.getMessage()
                    + "\nCorrigez votre panier puis confirmez à nouveau.");
            rafraichir();
        }
    }

    @FXML private void retourCatalogue() { MainApp.changerEcran("catalogue.fxml"); }
    @FXML private void deconnecter() { Navigation.deconnexion(); }
}
