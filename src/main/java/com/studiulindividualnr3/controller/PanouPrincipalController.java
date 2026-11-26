package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.CompetentaDAO;
import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.dao.EvaluareDAO;
import com.studiulindividualnr3.model.Evaluare;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PanouPrincipalController {
    private final MainController principal;

    public PanouPrincipalController(MainController principal) {
        this.principal = principal;
    }

    public Node creeaza() {
        int totalElevi = 0;
        int totalEvaluari = 0;
        int totalCompetente = 0;
        double nivelMediu = 0;
        Map<String, Double> mediiArii = new LinkedHashMap<>();
        List<Evaluare> recente = new ArrayList<>();
        try {
            totalElevi = ElevDAO.numar();
            totalEvaluari = EvaluareDAO.numar();
            totalCompetente = CompetentaDAO.numar();
            nivelMediu = EvaluareDAO.nivelMediuGeneral();
            mediiArii = EvaluareDAO.nivelMediuPeArii();
            recente = EvaluareDAO.recente(5);
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Datele panoului nu au putut fi încărcate: " + exceptie.getMessage());
        }

        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");
        pagina.getChildren().add(Componente.antet("Bun venit, " + principal.getUtilizatorCurent().getNumeComplet(),
                null));

        String textNivel = "–";
        if (nivelMediu > 0) {
            textNivel = Componente.formateazaNivel(nivelMediu) + " / 10";
        }
        HBox carduri = new HBox(18,
                cardStatistic("Total elevi", String.valueOf(totalElevi), Iconite.ELEVI, true),
                cardStatistic("Evaluări înregistrate", String.valueOf(totalEvaluari), Iconite.EVALUARI, false),
                cardStatistic("Competențe digitale", String.valueOf(totalCompetente), Iconite.STRATURI, false),
                cardStatistic("Nota medie", textNivel, Iconite.GRAFIC, false));
        pagina.getChildren().add(carduri);

        VBox grafic = new VBox(14);
        for (String arie : mediiArii.keySet()) {
            double medie = mediiArii.get(arie);
            Label numeArie = new Label(arie);
            numeArie.getStyleClass().add("eticheta-arie");
            numeArie.setMinWidth(320);
            numeArie.setPrefWidth(320);
            Label valoare = new Label(Componente.formateazaNivel(medie) + " / 10");
            valoare.getStyleClass().add("valoare-arie");
            valoare.setMinWidth(50);

            Region umplere = new Region();
            umplere.getStyleClass().add("bara-umplere");
            umplere.setMaxWidth(Region.USE_PREF_SIZE);
            StackPane bara = new StackPane(umplere);
            bara.getStyleClass().add("bara-fundal");
            bara.setAlignment(Pos.CENTER_LEFT);
            umplere.prefWidthProperty().bind(bara.widthProperty().multiply(medie / 10));
            HBox.setHgrow(bara, Priority.ALWAYS);

            HBox randArie = new HBox(16, numeArie, bara, valoare);
            randArie.setAlignment(Pos.CENTER_LEFT);
            randArie.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(randArie, Priority.ALWAYS);
            grafic.getChildren().add(randArie);
        }
        if (mediiArii.isEmpty()) {
            Label gol = new Label("Nu există evaluări înregistrate.");
            gol.getStyleClass().add("subtitlu-card");
            grafic.getChildren().add(gol);
        }
        VBox cardGrafic = Componente.card("Nota medie pe capitole (1–10)", null);
        cardGrafic.getChildren().add(grafic);
        VBox.setVgrow(grafic, Priority.ALWAYS);
        HBox.setHgrow(cardGrafic, Priority.ALWAYS);

        VBox cardActiuni = Componente.card("Acțiuni rapide", null);
        cardActiuni.getChildren().addAll(
                actiuneRapida("Adaugă elev", Iconite.FISIER_ADAUGA_ELEV,
                        () -> principal.afiseazaFormularElev(null)),
                actiuneRapida("Înregistrează evaluare", Iconite.FISIER_EDITEAZA,
                        () -> principal.afiseazaEvaluari()),
                actiuneRapida("Vezi profilurile elevilor", Iconite.FISIER_GRUP,
                        () -> principal.afiseazaProgres(null)));
        cardActiuni.setMinWidth(380);
        cardActiuni.setPrefWidth(380);

        HBox randGrafic = new HBox(18, cardGrafic, cardActiuni);
        pagina.getChildren().add(randGrafic);

        TableView<Evaluare> tabel = new TableView<>(FXCollections.observableArrayList(recente));
        TableColumn<Evaluare, String> coloanaElev = new TableColumn<>("Elev");
        coloanaElev.setCellValueFactory(date -> date.getValue().numeElevProperty());
        coloanaElev.setCellFactory(coloana -> Componente.celulaElev());
        TableColumn<Evaluare, String> coloanaGrupa = new TableColumn<>("Grupa");
        coloanaGrupa.setCellValueFactory(date -> date.getValue().grupaProperty());
        coloanaElev.setMinWidth(190);
        coloanaGrupa.setMinWidth(80);
        TableColumn<Evaluare, String> coloanaCompetenta = new TableColumn<>("Competență");
        coloanaCompetenta.setCellValueFactory(date -> date.getValue().denumireCompetentaProperty());
        TableColumn<Evaluare, Number> coloanaNivel = new TableColumn<>("Nota");
        coloanaNivel.setCellValueFactory(date -> date.getValue().nivelProperty());
        coloanaNivel.setCellFactory(coloana -> Componente.celulaNivel(false));
        coloanaNivel.setMinWidth(90);
        TableColumn<Evaluare, LocalDate> coloanaData = new TableColumn<>("Data evaluării");
        coloanaData.setCellValueFactory(date -> date.getValue().dataProperty());
        coloanaData.setCellFactory(coloana -> Componente.celulaData());
        TableColumn<Evaluare, String> coloanaEvaluator = new TableColumn<>("Evaluator");
        coloanaEvaluator.setCellValueFactory(date -> date.getValue().evaluatorProperty());
        coloanaData.setMinWidth(130);
        coloanaEvaluator.setMinWidth(170);
        tabel.getColumns().addAll(coloanaElev, coloanaGrupa, coloanaCompetenta, coloanaNivel, coloanaData, coloanaEvaluator);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Nu există evaluări. Importați fișierul samples/note_import_corect.json din secțiunea Import / Export."));
        tabel.setPrefHeight(290);

        Label titluRecente = new Label("Evaluări recente");
        titluRecente.getStyleClass().add("titlu-card");
        Hyperlink linkToate = new Hyperlink("Toate evaluările");
        linkToate.getStyleClass().add("legatura-simpla");
        linkToate.setOnAction(eveniment -> principal.afiseazaEvaluari());
        HBox antetRecente = new HBox(titluRecente, Componente.spatiu(), linkToate);
        antetRecente.setAlignment(Pos.CENTER_LEFT);

        VBox cardRecente = new VBox(16, antetRecente, tabel);
        cardRecente.getStyleClass().add("card");
        pagina.getChildren().add(cardRecente);

        return pagina;
    }

    private VBox cardStatistic(String titlu, String valoare, String forma, boolean principalCard) {
        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-statistica");
        etichetaTitlu.setWrapText(true);
        StackPane cerc = new StackPane(Iconite.icon(forma, 16, null));
        cerc.getStyleClass().add("cerc-icon");
        HBox sus = new HBox(etichetaTitlu, Componente.spatiu(), cerc);
        sus.setAlignment(Pos.TOP_LEFT);

        Label etichetaValoare = new Label(valoare);
        etichetaValoare.getStyleClass().add("valoare-statistica");

        VBox card = new VBox(8, sus, etichetaValoare);
        card.getStyleClass().addAll("card", "card-statistic");
        card.setPrefWidth(0);
        HBox.setHgrow(card, Priority.ALWAYS);
        if (principalCard) {
            card.getStyleClass().add("card-statistic-principal");
        }
        return card;
    }

    private HBox actiuneRapida(String titlu, String fisierImagine, Runnable actiune) {
        StackPane patrat = new StackPane(Iconite.imagine(fisierImagine, 18));
        patrat.getStyleClass().add("patrat-icon");

        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-actiune");
        etichetaTitlu.setWrapText(true);
        etichetaTitlu.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(etichetaTitlu, Priority.ALWAYS);

        StackPane sageata = new StackPane(Iconite.icon(Iconite.SAGEATA, 16, null));
        sageata.getStyleClass().add("cerc-sageata");

        HBox rand = new HBox(16, patrat, etichetaTitlu, sageata);
        rand.setAlignment(Pos.CENTER_LEFT);
        rand.getStyleClass().add("actiune-rapida");
        rand.setOnMouseClicked(eveniment -> actiune.run());
        rand.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(rand, Priority.ALWAYS);
        return rand;
    }
}
