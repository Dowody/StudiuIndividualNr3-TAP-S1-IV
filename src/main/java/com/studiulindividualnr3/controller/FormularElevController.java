package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.model.Elev;
import com.studiulindividualnr3.service.ValidareService;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularElevController {
    private final MainController principal;
    private final Elev elevExistent;
    private final Stage fereastra = new Stage();
    private final TextField campNume = new TextField();
    private final TextField campPrenume = new TextField();
    private final ComboBox<String> comboGrupa = new ComboBox<>();
    private final Label mesaj = new Label();

    public FormularElevController(MainController principal, Elev elevExistent) {
        this.principal = principal;
        this.elevExistent = elevExistent;
    }

    public void deschide() {
        String titlu = "Elev nou";
        if (elevExistent != null) {
            titlu = "Editează elevul";
        }
        fereastra.initModality(Modality.APPLICATION_MODAL);
        fereastra.setTitle(titlu);
        fereastra.getIcons().add(Iconite.imagineLogo());

        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-pagina");

        comboGrupa.setEditable(true);
        comboGrupa.setMaxWidth(Double.MAX_VALUE);
        try {
            comboGrupa.getItems().addAll(ElevDAO.grupe());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Lista grupelor nu a putut fi încărcată: " + exceptie.getMessage());
        }
        campNume.getStyleClass().add("camp");
        campPrenume.getStyleClass().add("camp");
        campNume.setPromptText("ex. Rusu");
        campPrenume.setPromptText("ex. Maria");
        comboGrupa.setPromptText("ex. P-2311");
        if (elevExistent != null) {
            campNume.setText(elevExistent.getNume());
            campPrenume.setText(elevExistent.getPrenume());
            comboGrupa.getEditor().setText(elevExistent.getGrupa());
        }

        VBox campNumeBox = new VBox(8, Componente.etichetaObligatorie("Nume"), campNume);
        VBox campPrenumeBox = new VBox(8, Componente.etichetaObligatorie("Prenume"), campPrenume);
        HBox.setHgrow(campNumeBox, Priority.ALWAYS);
        HBox.setHgrow(campPrenumeBox, Priority.ALWAYS);
        HBox randNume = new HBox(16, campNumeBox, campPrenumeBox);
        VBox campuri = new VBox(16, randNume, new VBox(8, Componente.etichetaObligatorie("Grupa"), comboGrupa));

        mesaj.setWrapText(true);

        Button butonAnuleaza = new Button("Anulează");
        butonAnuleaza.getStyleClass().add("buton-secundar");
        butonAnuleaza.setOnAction(eveniment -> fereastra.close());
        Button butonSalveaza = new Button("Salvează");
        butonSalveaza.getStyleClass().add("buton-principal");
        butonSalveaza.setDefaultButton(true);
        butonSalveaza.setOnAction(eveniment -> salveaza());
        HBox butoane = new HBox(12, Componente.spatiu(), butonAnuleaza, butonSalveaza);
        butoane.setAlignment(Pos.CENTER_RIGHT);

        VBox continut = new VBox(18, etichetaTitlu, campuri, mesaj, butoane);
        continut.getStyleClass().add("fereastra-despre");
        continut.setPrefWidth(520);
        Scene scena = new Scene(continut);
        scena.getStylesheets().add(FormularElevController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }

    private void salveaza() {
        String nume = campNume.getText().trim();
        String prenume = campPrenume.getText().trim();
        String grupa = comboGrupa.getEditor().getText().trim();
        String erori = ValidareService.valideazaElev(nume, prenume, grupa);
        if (!erori.isEmpty()) {
            Componente.mesaj(mesaj, erori, false);
            fereastra.sizeToScene();
            return;
        }
        try {
            int idExistent = ElevDAO.cautaId(nume, prenume, grupa);
            if (idExistent != 0 && (elevExistent == null || idExistent != elevExistent.getId())) {
                Componente.mesaj(mesaj, "Există deja elevul " + nume + " " + prenume + " în grupa " + grupa + ".", false);
                fereastra.sizeToScene();
                return;
            }
            if (elevExistent == null) {
                ElevDAO.adauga(new Elev(0, nume, prenume, grupa));
            } else {
                elevExistent.setNume(nume);
                elevExistent.setPrenume(prenume);
                elevExistent.setGrupa(grupa);
                ElevDAO.modifica(elevExistent);
            }
            fereastra.close();
            principal.afiseazaElevi("");
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Elevul nu a putut fi salvat: " + exceptie.getMessage());
        }
    }
}
