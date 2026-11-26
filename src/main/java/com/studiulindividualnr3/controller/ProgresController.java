package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.ArieDAO;
import com.studiulindividualnr3.dao.CompetentaDAO;
import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.dao.EvaluareDAO;
import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Elev;
import com.studiulindividualnr3.model.Evaluare;
import com.studiulindividualnr3.model.ProgresArie;
import com.studiulindividualnr3.service.ProgresService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TableCell;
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
import java.util.Collections;
import java.util.List;

public class ProgresController {
    private final Elev elevInitial;
    private final ComboBox<Elev> comboElev = new ComboBox<>();
    private final Label valoareGrupa = new Label("–");
    private final Label valoareEvaluari = new Label("–");
    private final Label valoareCompetente = new Label("–");
    private final Label valoareNivel = new Label("–");
    private final VBox listaCapitole = new VBox(12);
    private final Label initiale = new Label("–");
    private final Label numeElev = new Label("–");
    private final Region umplereAcoperire = new Region();
    private final DoubleProperty procentAcoperire = new SimpleDoubleProperty(0);
    private final TableView<Evaluare> tabelIstoric = new TableView<>();
    private final ObservableList<Evaluare> randuriIstoric = FXCollections.observableArrayList();
    private Paginare<Evaluare> paginareIstoric;
    private List<Arie> arii = new ArrayList<>();
    private int totalCompetente = 0;

    public ProgresController(Elev elevInitial) {
        this.elevInitial = elevInitial;
    }

    public Node creeaza() {
        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");
        pagina.getChildren().add(Componente.antet("Progres și profil digital",
                "Profilul elevului, nota pe capitole și evoluția în timp."));

        try {
            arii = ArieDAO.toate();
            totalCompetente = CompetentaDAO.numar();
            comboElev.getItems().setAll(ElevDAO.toti());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Datele nu au putut fi încărcate: " + exceptie.getMessage());
        }
        comboElev.setPromptText("Selectați elevul");
        comboElev.setMaxWidth(Double.MAX_VALUE);
        comboElev.valueProperty().addListener((observabil, vechi, elev) -> afiseazaElev(elev));

        initiale.getStyleClass().add("initiale-elev");
        StackPane cercInitiale = new StackPane(initiale);
        cercInitiale.getStyleClass().add("cerc-initiale");
        numeElev.getStyleClass().add("nume-profil");
        numeElev.setWrapText(true);
        valoareGrupa.getStyleClass().add("grupa-profil");
        VBox identitate = new VBox(10, cercInitiale, numeElev, valoareGrupa);
        identitate.setAlignment(Pos.CENTER);

        Label titluNota = new Label("Nota medie curentă");
        titluNota.getStyleClass().add("titlu-statistica");
        valoareNivel.getStyleClass().add("nota-profil");
        Label titluEvaluari = new Label("Evaluări");
        titluEvaluari.getStyleClass().add("titlu-statistica");
        valoareEvaluari.getStyleClass().add("valoare-profil");
        VBox blocNota = new VBox(4, titluNota, valoareNivel);
        VBox blocEvaluari = new VBox(4, titluEvaluari, valoareEvaluari);
        blocEvaluari.setAlignment(Pos.TOP_RIGHT);
        HBox randCifre = new HBox(blocNota, Componente.spatiu(), blocEvaluari);

        Label titluAcoperire = new Label("Competențe evaluate");
        titluAcoperire.getStyleClass().add("titlu-statistica");
        valoareCompetente.getStyleClass().add("text-ajutor-mare");
        HBox antetAcoperire = new HBox(titluAcoperire, Componente.spatiu(), valoareCompetente);
        umplereAcoperire.getStyleClass().add("bara-umplere");
        umplereAcoperire.setMaxWidth(Region.USE_PREF_SIZE);
        StackPane baraAcoperire = new StackPane(umplereAcoperire);
        baraAcoperire.getStyleClass().add("bara-fundal");
        baraAcoperire.setAlignment(Pos.CENTER_LEFT);
        umplereAcoperire.prefWidthProperty().bind(baraAcoperire.widthProperty().multiply(procentAcoperire));

        Label titluCapitole = new Label("Note pe capitole");
        titluCapitole.getStyleClass().add("titlu-card");

        VBox panouProfil = new VBox(18, comboElev, identitate, new Separator(), randCifre,
                new VBox(8, antetAcoperire, baraAcoperire), new Separator(),
                titluCapitole, listaCapitole);
        panouProfil.getStyleClass().addAll("card", "panou-profil");
        panouProfil.setPrefWidth(360);
        panouProfil.setMinWidth(360);
        panouProfil.setMaxWidth(360);

        configureazaTabelEvaluari(tabelIstoric, "Nota");
        tabelIstoric.setPlaceholder(new Label("Elevul nu are evaluări."));
        paginareIstoric = new Paginare<>(tabelIstoric, randuriIstoric, 10);
        VBox.setVgrow(tabelIstoric, Priority.ALWAYS);

        Label titluTabele = new Label("Evaluările elevului");
        titluTabele.getStyleClass().add("titlu-card");
        VBox cardTabele = new VBox(16, titluTabele, tabelIstoric, paginareIstoric.getBara());
        cardTabele.getStyleClass().add("card");
        VBox.setVgrow(cardTabele, Priority.ALWAYS);
        VBox coloanaDreapta = new VBox(18, cardTabele);
        HBox.setHgrow(coloanaDreapta, Priority.ALWAYS);
        HBox continut = new HBox(18, panouProfil, coloanaDreapta);
        continut.setAlignment(Pos.TOP_LEFT);
        pagina.getChildren().add(continut);

        if (elevInitial != null) {
            for (Elev elev : comboElev.getItems()) {
                if (elev.getId() == elevInitial.getId()) {
                    comboElev.setValue(elev);
                }
            }
        } else if (!comboElev.getItems().isEmpty()) {
            comboElev.getSelectionModel().selectFirst();
        }
        return pagina;
    }

    private VBox randCapitol(ProgresArie rand) {
        Label nume = new Label(rand.getArie());
        nume.getStyleClass().add("nume-capitol");
        nume.setWrapText(true);
        nume.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nume, Priority.ALWAYS);

        if (rand.getNumarEvaluari() == 0) {
            nume.getStyleClass().add("capitol-gol");
            Label neevaluat = new Label("neevaluat");
            neevaluat.getStyleClass().add("text-neevaluat");
            neevaluat.setMinWidth(Region.USE_PREF_SIZE);
            HBox antet = new HBox(10, nume, neevaluat);
            antet.setAlignment(Pos.CENTER_LEFT);
            return new VBox(antet);
        }

        Label nota = new Label(Componente.formateazaNivel(rand.getNivelMediu()));
        nota.getStyleClass().add("nota-capitol");
        nota.setMinWidth(Region.USE_PREF_SIZE);
        HBox antet = new HBox(10, nume);
        antet.setAlignment(Pos.CENTER_LEFT);
        double schimbare = Math.round(rand.getSchimbareUltimulTest() * 10) / 10.0;
        if (schimbare > 0) {
            Label sus = new Label("↑ " + Componente.formateazaNivel(schimbare));
            sus.getStyleClass().addAll("schimbare-nota", "diferenta-pozitiva");
            sus.setMinWidth(Region.USE_PREF_SIZE);
            antet.getChildren().add(sus);
        } else if (schimbare < 0) {
            Label jos = new Label("↓ " + Componente.formateazaNivel(-schimbare));
            jos.getStyleClass().addAll("schimbare-nota", "diferenta-negativa");
            jos.setMinWidth(Region.USE_PREF_SIZE);
            antet.getChildren().add(jos);
        }
        antet.getChildren().add(nota);

        Region umplere = new Region();
        umplere.getStyleClass().add("bara-umplere-mica");
        umplere.setMaxWidth(Region.USE_PREF_SIZE);
        StackPane bara = new StackPane(umplere);
        bara.getStyleClass().add("bara-fundal-mica");
        bara.setAlignment(Pos.CENTER_LEFT);
        umplere.prefWidthProperty().bind(bara.widthProperty().multiply(rand.getNivelMediu() / 10));
        VBox randCapitol = new VBox(6, antet, bara);
        String explicatie = "Nota curentă: " + Componente.formateazaNivel(rand.getNivelMediu())
                + "\nPrima notă din capitol: " + rand.getPrimulNivel()
                + "\nUltima notă din capitol: " + rand.getUltimulNivel()
                + "\nProgres (ultima − prima): " + rand.getDiferenta();
        Tooltip.install(randCapitol, new Tooltip(explicatie));
        return randCapitol;
    }

    private void configureazaTabelEvaluari(TableView<Evaluare> tabel, String titluNivel) {
        TableColumn<Evaluare, String> coloanaCod = new TableColumn<>("Cod");
        coloanaCod.setCellValueFactory(date -> date.getValue().codCompetentaProperty());
        coloanaCod.setMinWidth(55);
        TableColumn<Evaluare, String> coloanaCompetenta = new TableColumn<>("Competență");
        coloanaCompetenta.setCellValueFactory(date -> date.getValue().denumireCompetentaProperty());
        coloanaCompetenta.setMinWidth(160);
        TableColumn<Evaluare, String> coloanaArie = new TableColumn<>("Capitol");
        coloanaArie.setCellValueFactory(date -> date.getValue().denumireArieProperty());
        coloanaArie.setMinWidth(130);
        TableColumn<Evaluare, Number> coloanaNivel = new TableColumn<>(titluNivel);
        coloanaNivel.setCellValueFactory(date -> date.getValue().nivelProperty());
        coloanaNivel.setCellFactory(coloana -> Componente.celulaNivel(false));
        coloanaNivel.setMinWidth(100);
        TableColumn<Evaluare, LocalDate> coloanaData = new TableColumn<>("Data");
        coloanaData.setCellValueFactory(date -> date.getValue().dataProperty());
        coloanaData.setCellFactory(coloana -> Componente.celulaData());
        coloanaData.setMinWidth(105);
        TableColumn<Evaluare, String> coloanaEvaluator = new TableColumn<>("Evaluator");
        coloanaEvaluator.setCellValueFactory(date -> date.getValue().evaluatorProperty());
        coloanaEvaluator.setMinWidth(140);
        tabel.getColumns().addAll(coloanaCod, coloanaCompetenta, coloanaArie, coloanaNivel, coloanaData, coloanaEvaluator);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void afiseazaElev(Elev elev) {
        if (elev == null) {
            return;
        }
        try {
            List<Evaluare> istoric = EvaluareDAO.istoricElev(elev.getId());
            List<Evaluare> profil = EvaluareDAO.profilCurent(elev.getId());
            List<ProgresArie> progres = ProgresService.calculeazaProgres(arii, istoric, profil);
            double nivelMediu = ProgresService.nivelMediu(profil);

            numeElev.setText(elev.getNume() + " " + elev.getPrenume());
            initiale.setText(elev.getNume().substring(0, 1).toUpperCase() + elev.getPrenume().substring(0, 1).toUpperCase());
            valoareGrupa.setText("Grupa " + elev.getGrupa());
            valoareEvaluari.setText(String.valueOf(istoric.size()));
            valoareCompetente.setText(profil.size() + " / " + totalCompetente);
            if (totalCompetente > 0) {
                procentAcoperire.set((double) profil.size() / totalCompetente);
            }
            if (nivelMediu > 0) {
                valoareNivel.setText(Componente.formateazaNivel(nivelMediu) + " / 10");
            } else {
                valoareNivel.setText("–");
            }

            listaCapitole.getChildren().clear();
            for (ProgresArie rand : progres) {
                listaCapitole.getChildren().add(randCapitol(rand));
            }
            List<Evaluare> istoricInvers = new ArrayList<>(istoric);
            Collections.reverse(istoricInvers);
            randuriIstoric.setAll(istoricInvers);
            paginareIstoric.primaPagina();
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Profilul nu a putut fi încărcat: " + exceptie.getMessage());
        }
    }
}
