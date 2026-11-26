package com.studiulindividualnr3.controller;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DespreController {
    private final MainController principal;

    public DespreController(MainController principal) {
        this.principal = principal;
    }

    public void deschide() {
        Stage fereastra = new Stage();
        fereastra.initModality(Modality.APPLICATION_MODAL);
        fereastra.setTitle("Despre aplicație");
        fereastra.getIcons().add(Iconite.imagineLogo());

        Label versiune = new Label("Versiunea 1.0");
        versiune.getStyleClass().add("eticheta-versiune");

        Label descriere = new Label("Evidența competențelor digitale ale elevilor: "
                + "note de la 1 la 10, profilul curent al fiecărui elev și progresul în timp.");
        descriere.getStyleClass().add("subtitlu-card");
        descriere.setWrapText(true);
        descriere.setMaxWidth(440);
        descriere.setStyle("-fx-text-alignment: center;");

        VBox antet = new VBox(12, Iconite.logo(240), versiune, descriere);
        antet.setAlignment(Pos.CENTER);

        String[][] detalii = {
                {"Tehnologii", "JDK 21, JavaFX 21"},
                {"Bază de date", "MySQL (mysql-connector-j 9.1.0)"},
                {"Import / export", "JSON (org.json), CSV"},
                {"Disciplina", "Tehnologii avansate de programare, CEITI"}
        };
        GridPane grila = new GridPane();
        grila.setHgap(24);
        grila.setVgap(10);
        for (int i = 0; i < detalii.length; i++) {
            Label cheie = new Label(detalii[i][0]);
            cheie.getStyleClass().add("subtitlu-card");
            Label valoare = new Label(detalii[i][1]);
            grila.add(cheie, 0, i);
            grila.add(valoare, 1, i);
        }

        Hyperlink linkGhid = new Hyperlink("Ghidul utilizatorului");
        linkGhid.getStyleClass().add("legatura-simpla");
        linkGhid.setOnAction(eveniment -> {
            fereastra.close();
            principal.afiseazaAjutor();
        });

        Button butonInchide = new Button("Închide");
        butonInchide.getStyleClass().add("buton-principal-mic");
        butonInchide.setDefaultButton(true);
        butonInchide.setOnAction(eveniment -> fereastra.close());
        HBox subsol = new HBox(12, linkGhid, Componente.spatiu(), butonInchide);
        subsol.setAlignment(Pos.CENTER_LEFT);

        VBox continut = new VBox(20, antet, new Separator(), grila, new Separator(), subsol);
        continut.getStyleClass().add("fereastra-despre");
        continut.setPrefWidth(520);

        Scene scena = new Scene(continut);
        scena.getStylesheets().add(DespreController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }
}
