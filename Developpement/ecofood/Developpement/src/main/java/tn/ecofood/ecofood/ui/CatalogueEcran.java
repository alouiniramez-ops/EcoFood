package tn.ecofood.ecofood.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import tn.ecofood.ecofood.MainApp;
import tn.ecofood.ecofood.controleur.Controleurs;
import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.service.DataStore;
import tn.ecofood.ecofood.service.Session;

import java.util.ArrayList;


public class CatalogueEcran {
    private static final String TOUTES = "Toutes les catégories";

    @FXML private Label utilisateurLabel;
    @FXML private Button panierBtn;
    @FXML private TextField rechercheField;
    @FXML private ComboBox<String> categorieCombo;

    @FXML private TableView<OffreAlimentaire> offresTable;
    @FXML private TableColumn<OffreAlimentaire, String> colTitre;
    @FXML private TableColumn<OffreAlimentaire, String> colCommerce;
    @FXML private TableColumn<OffreAlimentaire, String> colType;
    @FXML private TableColumn<OffreAlimentaire, String> colPrixInitial;
    @FXML private TableColumn<OffreAlimentaire, String> colPrixFinal;
    @FXML private TableColumn<OffreAlimentaire, String> colStock;
    @FXML private TableColumn<OffreAlimentaire, String> colFin;

    @FXML private Label detailTitre;
    @FXML private Label detailDescription;
    @FXML private Label detailPrix;
    @FXML private Label detailRetrait;
    @FXML private Label detailAdresse;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private Button ajouterBtn;
    @FXML private Button localiserBtn;
    @FXML private Label messageLabel;

    private Beneficiaire beneficiaire;

    @FXML
    public void initialize() {
        beneficiaire = (Beneficiaire) Session.get();
        utilisateurLabel.setText(beneficiaire.getNomAffiche() + " · " + beneficiaire.getRole());

        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colCommerce.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCommercant().getNomAffiche()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(Format.typeOffre(c.getValue())));
        colPrixInitial.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().getPrixInitial())));
        // polymorphisme : getPrixFinal() appelle la version de la sous-classe (don, anti-gaspi, promotion)
        colPrixFinal.setCellValueFactory(c -> new SimpleStringProperty(Format.prix(c.getValue().getPrixFinal())));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantiteDisponible())));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(Format.date(c.getValue().getDateLimite())));

        ArrayList<String> categories = new ArrayList<String>();
        categories.add(TOUTES);
        for (CategorieProduit c : CategorieProduit.values()) categories.add(c.name());
        categorieCombo.setItems(FXCollections.observableArrayList(categories));
        categorieCombo.getSelectionModel().selectFirst();

        rechercheField.textProperty().addListener((obs, a, n) -> rafraichir());
        categorieCombo.valueProperty().addListener((obs, a, n) -> rafraichir());
        offresTable.getSelectionModel().selectedItemProperty().addListener((obs, a, n) -> afficherDetail(n));

        detailAdresse.managedProperty().bind(detailAdresse.visibleProperty());
        rafraichir();
        afficherDetail(null);
        majPanierBtn();
    }
    private void rafraichir() {
        String texte = "";
        if (rechercheField.getText() != null) {
            texte = rechercheField.getText().toLowerCase();
        }
        String cat = categorieCombo.getValue();
        ArrayList<OffreAlimentaire> catalogue = DataStore.getCatalogue(beneficiaire);
        ArrayList<OffreAlimentaire> resultat = new ArrayList<OffreAlimentaire>();
        for (int i = 0; i < catalogue.size(); i++) {
            OffreAlimentaire o = catalogue.get(i);
            boolean texteOk = o.getTitre().toLowerCase().contains(texte)
                    || o.getCommercant().getNomAffiche().toLowerCase().contains(texte);
            boolean categorieOk = cat == null || TOUTES.equals(cat)
                    || o.getProduit().getCategorie().name().equals(cat);
            if (texteOk && categorieOk) {
                resultat.add(o);
            }
        }
        offresTable.setItems(FXCollections.observableArrayList(resultat));
    }

    private void afficherDetail(OffreAlimentaire o) {
        messageLabel.setText("");
        if (o == null) {
            detailTitre.setText("Sélectionnez une offre");
            detailDescription.setText("");
            detailPrix.setText("");
            detailRetrait.setText("");
            detailAdresse.setVisible(false);
            quantiteSpinner.setDisable(true);
            ajouterBtn.setDisable(true);
            localiserBtn.setDisable(true);
            return;
        }
        detailTitre.setText(o.getTitre());
        localiserBtn.setDisable(o.getCommercant().getLocalisation() == null);
        detailDescription.setText(o.getDescription() + "\nProduit : " + o.getProduit().getNom()
                + "\nCommerce : " + o.getCommercant().getNomAffiche());
        detailPrix.setText(Format.prix(o.getPrixFinal()) + "  (au lieu de " + Format.prix(o.getPrixInitial()) + ")");

        if (o instanceof PromotionGrandeSurface) {
            PromotionGrandeSurface promo = (PromotionGrandeSurface) o;      // transtypage explicite
            // F3 : l'adresse d'une promotion de grande surface est visible par les clients
            detailRetrait.setText("Promotion -" + promo.getTauxReduction() + "% valable jusqu'au "
                    + Format.date(promo.getDateLimite()));
            detailAdresse.setText("Adresse : " + promo.getAdresseMagasin());
            detailAdresse.setVisible(true);
            quantiteSpinner.setDisable(true);
            ajouterBtn.setDisable(true);
            messageLabel.setText("Promotion en magasin : pas de réservation, rendez-vous à l'adresse indiquée.");
        } else if (o instanceof OffreReservable) {
            OffreReservable r = (OffreReservable) o;
            detailRetrait.setText("Retrait : du " + Format.date(r.getDebutRetrait()) + " au "
                    + Format.date(r.getFinRetrait()) + "\nDisponible : " + r.getQuantiteDisponible());
            detailAdresse.setVisible(false);
            quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                    1, Math.max(1, r.getQuantiteDisponible()), 1));
            quantiteSpinner.setDisable(false);
            ajouterBtn.setDisable(false);
        }
    }

    @FXML
    private void ajouterAuPanier() {
        OffreAlimentaire o = offresTable.getSelectionModel().getSelectedItem();
        if (!(o instanceof OffreReservable)) {
            return;
        }
        OffreReservable r = (OffreReservable) o;
        int q = quantiteSpinner.getValue();
        Controleurs.panier().ajouter(beneficiaire, r, q);
        messageLabel.setText(q + " × « " + r.getTitre() + " » ajouté(s) au panier.");
        majPanierBtn();
    }

    private void majPanierBtn() {
        int n = beneficiaire.getPanier().getLignes().size();
        panierBtn.setText("Mon panier (" + n + ")");
    }

    @FXML
    private void localiser() {
        OffreAlimentaire o = offresTable.getSelectionModel().getSelectedItem();
        if (o == null || o.getCommercant().getLocalisation() == null) return;
        MainApp.ouvrirLien(o.getCommercant().getLocalisation().urlGoogleMaps());
    }

    @FXML private void allerPanier() { MainApp.changerEcran("panier.fxml"); }
    @FXML private void allerReservations() { MainApp.changerEcran("mes-reservations.fxml"); }
    @FXML private void deconnecter() { Navigation.deconnexion(); }
}
