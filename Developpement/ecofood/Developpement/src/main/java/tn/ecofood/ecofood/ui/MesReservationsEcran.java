package tn.ecofood.ecofood.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.controleur.Controleurs;
import tn.ecofood.ecofood.exception.EcoFoodException;
import tn.ecofood.ecofood.model.reservation.LigneReservation;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.service.DataStore;
import tn.ecofood.ecofood.service.Session;

import java.util.ArrayList;

public class MesReservationsEcran {
    @FXML private Label utilisateurLabel;
    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> colDate;
    @FXML private TableColumn<Reservation, String> colCommerce;
    @FXML private TableColumn<Reservation, String> colStatut;
    @FXML private TableColumn<Reservation, String> colTotal;
    @FXML private TableColumn<Reservation, String> colEconomie;
    @FXML private ListView<String> lignesList;
    @FXML private ListView<String> notificationsList;
    @FXML private Label messageLabel;

    private Beneficiaire beneficiaire;

    @FXML
    public void initialize() {
        beneficiaire = (Beneficiaire) Session.get();
        utilisateurLabel.setText(beneficiaire.getNomAffiche() + " · " + beneficiaire.getRole());

        colDate.setCellValueFactory(c -> new SimpleStringProperty(Format.date(c.getValue().getDateCreation())));
        colCommerce.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCommercant().getNomAffiche()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(Format.statut(c.getValue().getStatut())));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().total())));
        colEconomie.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().economieTotale())));

        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, a, r) -> afficherLignes(r));
        messageLabel.setText("");
        Controleurs.reservation().expirerReservations();
        rafraichir();
    }

    private void rafraichir() {
        reservationsTable.setItems(FXCollections.observableArrayList(DataStore.getReservationsDe(beneficiaire)));
        reservationsTable.refresh();
        ArrayList<String> notifs = DataStore.getNotifications().getNotifications(beneficiaire);
        notificationsList.setItems(FXCollections.observableArrayList(notifs));
    }

    private void afficherLignes(Reservation r) {
        if (r == null) { lignesList.getItems().clear(); return; }
        ArrayList<String> lignes = new ArrayList<String>();
        ArrayList<LigneReservation> lr = r.getLignes();
        for (int i = 0; i < lr.size(); i++) {
            lignes.add(lr.get(i).getQuantite() + " × " + lr.get(i).getOffre().getTitre()
                    + " — " + Format.prix(lr.get(i).sousTotal()));
        }
        lignesList.setItems(FXCollections.observableArrayList(lignes));
    }

    @FXML
    private void annuler() {
        Reservation r = reservationsTable.getSelectionModel().getSelectedItem();
        if (r == null) { messageLabel.setText("Sélectionnez une réservation."); return; }
        if (!r.peutEtreAnnulee()) { messageLabel.setText("Seule une réservation « Confirmée » peut être annulée."); return; }
        if (Alertes.confirmer("Annuler cette réservation ?")) {
            try {
                Controleurs.reservation().annuler(r.getId(), beneficiaire, "Annulée par le bénéficiaire");
                messageLabel.setText("Réservation annulée.");
            } catch (EcoFoodException e) {
                messageLabel.setText(e.getMessage());
            }
            rafraichir();
        }
    }

    @FXML private void actualiser() { Controleurs.reservation().expirerReservations(); rafraichir(); }
    @FXML private void retourCatalogue() { MainApp.changerEcran("catalogue.fxml"); }
    @FXML private void deconnecter() { Navigation.deconnexion(); }
}
