package tn.ecofood.ecofood.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import tn.ecofood.ecofood.controleur.Controleurs;
import tn.ecofood.ecofood.exception.EcoFoodException;
import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.enums.TypeOffre;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.reservation.LigneReservation;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;
import tn.ecofood.ecofood.service.DataStore;
import tn.ecofood.ecofood.service.DonneesOffre;
import tn.ecofood.ecofood.service.Session;

import java.math.BigDecimal;
import java.util.ArrayList;

/** Écran Espace commerçant : réservations reçues (UC06), offres (UC02), statistiques (F11). */
public class EspaceCommercantEcran {
    private static final String TYPE_PROMO = "Offre anti-gaspillage";
    private static final String TYPE_DON = "Don";
    private static final String TYPE_PROMO_GS = "Promotion magasin";

    @FXML private Label utilisateurLabel;

    // Onglet réservations
    @FXML private Tab reservationsTab;
    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> colResDate;
    @FXML private TableColumn<Reservation, String> colResBeneficiaire;
    @FXML private TableColumn<Reservation, String> colResStatut;
    @FXML private TableColumn<Reservation, String> colResTotal;
    @FXML private ListView<String> lignesList;
    @FXML private Label messageReservation;

    // Onglet offres
    @FXML private TableView<OffreAlimentaire> offresTable;
    @FXML private TableColumn<OffreAlimentaire, String> colOffTitre;
    @FXML private TableColumn<OffreAlimentaire, String> colOffType;
    @FXML private TableColumn<OffreAlimentaire, String> colOffPrix;
    @FXML private TableColumn<OffreAlimentaire, String> colOffStock;
    @FXML private TableColumn<OffreAlimentaire, String> colOffStatut;
    @FXML private Label autorisationLabel;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField titreField;
    @FXML private TextField descriptionField;
    @FXML private TextField produitField;
    @FXML private ComboBox<CategorieProduit> categorieCombo;
    @FXML private TextField poidsField;
    @FXML private TextField prixInitialField;
    @FXML private Label prixReduitLabel;
    @FXML private TextField prixReduitField;
    @FXML private TextField quantiteField;
    @FXML private TextField dureeField;
    @FXML private ComboBox<PublicCible> publicCombo;
    @FXML private Button publierBtn;
    @FXML private Label messageOffre;

    // Onglet statistiques
    @FXML private Label statsLabel;
    @FXML private ListView<String> notificationsList;

    private Commercant commercant;

    @FXML
    public void initialize() {
        commercant = (Commercant) Session.get();
        utilisateurLabel.setText(commercant.getNomAffiche() + " · " + commercant.getTypeEtablissement());

        colResDate.setCellValueFactory(c -> new SimpleStringProperty(Format.date(c.getValue().getDateCreation())));
        colResBeneficiaire.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBeneficiaire().getNomAffiche()));
        colResStatut.setCellValueFactory(c -> new SimpleStringProperty(Format.statut(c.getValue().getStatut())));
        colResTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().total())));
        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, a, r) -> afficherLignes(r));

        colOffTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colOffType.setCellValueFactory(c -> new SimpleStringProperty(Format.typeOffre(c.getValue())));
        colOffPrix.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().getPrixFinal())));
        colOffStock.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuantiteDisponible() + " / " + c.getValue().getQuantiteInitiale()));
        colOffStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut().name()));
        offresTable.getSelectionModel().selectedItemProperty().addListener((obs, a, o) -> remplirFormulaire(o));

        categorieCombo.setItems(FXCollections.observableArrayList(CategorieProduit.values()));
        categorieCombo.getSelectionModel().selectFirst();
        publicCombo.setItems(FXCollections.observableArrayList(PublicCible.values()));
        publicCombo.getSelectionModel().select(PublicCible.TOUS);

        if (commercant instanceof GrandeSurface) {
            reservationsTab.setDisable(true);       // une grande surface ne reçoit pas de réservation (RG11)
            typeCombo.setItems(FXCollections.observableArrayList(TYPE_PROMO_GS));
            prixReduitLabel.setText("Taux de réduction (%)");
            publicCombo.getSelectionModel().select(PublicCible.CLIENT);
            publicCombo.setDisable(true);
        } else {
            typeCombo.setItems(FXCollections.observableArrayList(TYPE_PROMO, TYPE_DON));
            typeCombo.valueProperty().addListener((obs, a, n) -> prixReduitField.setDisable(TYPE_DON.equals(n)));
        }
        typeCombo.getSelectionModel().selectFirst();

        if (!commercant.isAutorise()) {
            autorisationLabel.setText("⚠ Votre commerce attend la validation de l'administrateur.");
            publierBtn.setDisable(true);
        } else {
            autorisationLabel.setText("");
        }
        messageOffre.setText("");
        messageReservation.setText("");

        Controleurs.reservation().expirerReservations();
        rafraichir();
    }

    private void rafraichir() {
        if (commercant instanceof CommercantReservable) {
            CommercantReservable cr = (CommercantReservable) commercant;
            reservationsTable.setItems(FXCollections.observableArrayList(DataStore.getReservationsRecues(cr)));
            reservationsTable.refresh();
        }
        offresTable.setItems(FXCollections.observableArrayList(commercant.getOffres()));
        offresTable.refresh();
        statsLabel.setText("Impact global de la plateforme :\n" + DataStore.getStatistiques());
        ArrayList<String> notifs = DataStore.getNotifications().getNotifications(commercant);
        notificationsList.setItems(FXCollections.observableArrayList(notifs));
    }

    private void afficherLignes(Reservation r) {
        if (r == null) { lignesList.getItems().clear(); return; }
        ArrayList<String> lignes = new ArrayList<String>();
        ArrayList<LigneReservation> lr = r.getLignes();
        for (int i = 0; i < lr.size(); i++) {
            lignes.add(lr.get(i).getQuantite() + " × " + lr.get(i).getOffre().getTitre());
        }
        lignesList.setItems(FXCollections.observableArrayList(lignes));
    }

    // ---------- Traiter une réservation (UC06) ----------
    @FXML private void demarrerPreparation() { changerEtat(StatutReservation.EN_PREPARATION, "Préparation démarrée."); }
    @FXML private void marquerPrete() { changerEtat(StatutReservation.PRETE, "Réservation prête : le client a été notifié."); }
    @FXML private void confirmerRecuperation() { changerEtat(StatutReservation.RECUPEREE, "Récupération confirmée, statistiques mises à jour."); }

    private void changerEtat(StatutReservation cible, String succes) {
        Reservation r = reservationsTable.getSelectionModel().getSelectedItem();
        if (r == null) { messageReservation.setText("Sélectionnez une réservation."); return; }
        try {
            Controleurs.reservation().changerEtat(r.getId(), cible, (CommercantReservable) commercant);
            messageReservation.setText(succes);
        } catch (EcoFoodException e) {
            messageReservation.setText(e.getMessage());     // afficher le message d'erreur
        }
        rafraichir();
    }

    /** Le commerçant propriétaire peut refuser une réservation jusqu'à PRETE ; motif obligatoire (D07). */
    @FXML
    private void refuserReservation() {
        Reservation r = reservationsTable.getSelectionModel().getSelectedItem();
        if (r == null) { messageReservation.setText("Sélectionnez une réservation."); return; }
        String motif = Alertes.saisir("Motif du refus :");
        if (motif == null) {
            return;
        }
        try {
            Controleurs.reservation().annuler(r.getId(), commercant, motif);
            messageReservation.setText("Réservation refusée, le client a été notifié.");
        } catch (EcoFoodException e) {
            messageReservation.setText(e.getMessage());
        }
        rafraichir();
    }

    // ---------- Gérer ses offres (UC02) ----------
    @FXML
    private void publierOffre() {
        try {
            DonneesOffre donnees = new DonneesOffre(
                    typeChoisi(), titreField.getText().trim(), descriptionField.getText().trim(),
                    produitField.getText().trim(), categorieCombo.getValue(), nombreOuNull(poidsField),
                    nombre(prixInitialField), prixReduitSaisi(),
                    Integer.parseInt(quantiteField.getText().trim()), Long.parseLong(dureeField.getText().trim()),
                    publicCombo.getValue());
            OffreAlimentaire offre = Controleurs.offre().publier(commercant, donnees);
            messageOffre.setText("Offre « " + offre.getTitre() + " » publiée.");
            viderFormulaire();
            rafraichir();
        } catch (NumberFormatException e) {
            messageOffre.setText("Vérifiez les nombres (prix, quantité, durée en heures).");
        } catch (EcoFoodException e) {
            messageOffre.setText(e.getMessage());     // afficher les champs en erreur
        }
    }

    /** Modifie le titre, la description et, pour un invendu, le prix réduit de l'offre sélectionnée. */
    @FXML
    private void modifierOffre() {
        OffreAlimentaire o = offresTable.getSelectionModel().getSelectedItem();
        if (o == null) { messageOffre.setText("Sélectionnez une offre à modifier."); return; }
        try {
            BigDecimal prix = nombreOuNull(prixReduitField);
            Controleurs.offre().modifier(commercant, o, titreField.getText().trim(),
                    descriptionField.getText().trim(), prix);
            messageOffre.setText("Offre « " + o.getTitre() + " » modifiée.");
            rafraichir();
        } catch (NumberFormatException e) {
            messageOffre.setText("Vérifiez le prix réduit.");
        } catch (EcoFoodException e) {
            messageOffre.setText(e.getMessage());
        }
    }

    @FXML
    private void retirerOffre() {
        OffreAlimentaire o = offresTable.getSelectionModel().getSelectedItem();
        if (o == null) { messageOffre.setText("Sélectionnez une offre."); return; }
        try {
            Controleurs.offre().retirer(commercant, o);
            messageOffre.setText("Offre « " + o.getTitre() + " » retirée du catalogue.");
        } catch (EcoFoodException e) {
            messageOffre.setText(e.getMessage());
        }
        rafraichir();
    }

    private void remplirFormulaire(OffreAlimentaire o) {
        if (o == null) return;
        titreField.setText(o.getTitre());
        descriptionField.setText(o.getDescription());
        prixReduitField.setText(o.getPrixReduit().toPlainString());
    }

    /** Pour un don, le prix réduit vaut 0 (RG06). */
    private BigDecimal prixReduitSaisi() {
        if (TYPE_DON.equals(typeCombo.getValue())) {
            return BigDecimal.ZERO;
        }
        return nombre(prixReduitField);
    }

    private TypeOffre typeChoisi() {
        if (commercant instanceof GrandeSurface) return TypeOffre.PROMOTION_GRANDE_SURFACE;
        if (TYPE_DON.equals(typeCombo.getValue())) {
            return TypeOffre.DON;
        }
        return TypeOffre.PROMOTION_RESERVABLE;
    }

    private static BigDecimal nombre(TextField f) {
        return new BigDecimal(f.getText().trim().replace(',', '.'));
    }

    private static BigDecimal nombreOuNull(TextField f) {
        if (f.getText().trim().isEmpty()) {
            return null;
        }
        return nombre(f);
    }

    private void viderFormulaire() {
        titreField.clear();
        descriptionField.clear();
        produitField.clear();
        poidsField.clear();
        prixInitialField.clear();
        prixReduitField.clear();
        quantiteField.clear();
        dureeField.clear();
    }

    @FXML private void actualiser() { Controleurs.reservation().expirerReservations(); rafraichir(); }
    @FXML private void deconnecter() { Navigation.deconnexion(); }
}
