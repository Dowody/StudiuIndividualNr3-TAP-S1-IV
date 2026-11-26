package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.CompetentaDAO;
import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.dao.EvaluareDAO;
import com.studiulindividualnr3.model.Competenta;
import com.studiulindividualnr3.model.Elev;
import com.studiulindividualnr3.model.Evaluare;
import com.studiulindividualnr3.service.ValidareService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EvaluariController {
    private final MainController principal;
    private final ObservableList<Evaluare> listaEvaluari = FXCollections.observableArrayList();
    private final FilteredList<Evaluare> evaluariFiltrate = new FilteredList<>(listaEvaluari, evaluare -> true);
    private Paginare<Evaluare> paginare;
    private final ComboBox<Elev> comboElev = new ComboBox<>();
    private final ComboBox<Competenta> comboCompetenta = new ComboBox<>();
    private final ComboBox<Integer> comboNota = new ComboBox<>();
    private final DatePicker alegereData = new DatePicker(LocalDate.now());
    private final TextField campEvaluator = new TextField();
    private final TextField campCautare = new TextField();
    private final Label titluFormular = new Label("Înregistrează evaluare");
    private final Label mesaj = new Label();
    private final Button butonSalveaza = new Button("Salvează evaluarea");
    private Evaluare evaluareEditata = null;

    public EvaluariController(MainController principal) {
        this.principal = principal;
    }

    public Node creeaza() {
        incarcaDate();

        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");

        pagina.getChildren().add(Componente.antet("Evaluări", "Înregistrează evaluările competențelor digitale și consultă istoricul."));

        alegereData.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate data) {
                if (data == null) {
                    return "";
                }
                return data.format(Componente.FORMAT_DATA);
            }

            @Override
            public LocalDate fromString(String text) {
                if (text == null || text.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDate.parse(text.trim(), Componente.FORMAT_DATA);
                } catch (DateTimeParseException exceptie) {
                    return null;
                }
            }
        });
        alegereData.setPromptText("zz.ll.aaaa");
        campEvaluator.setPromptText("ex. Ionescu Maria");
        campEvaluator.getStyleClass().add("camp");
        comboElev.setPromptText("Selectați elevul");
        comboCompetenta.setPromptText("Selectați competența");
        comboElev.setMaxWidth(Double.MAX_VALUE);
        comboCompetenta.setMaxWidth(Double.MAX_VALUE);
        for (int nota = 10; nota >= 1; nota--) {
            comboNota.getItems().add(nota);
        }
        comboNota.setPromptText("Selectați nota");
        comboNota.setMaxWidth(Double.MAX_VALUE);
        alegereData.setMaxWidth(Double.MAX_VALUE);

        GridPane grila = new GridPane();
        grila.setHgap(22);
        grila.setVgap(16);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints coloana = new ColumnConstraints();
            coloana.setPercentWidth(33.3);
            grila.getColumnConstraints().add(coloana);
        }
        grila.add(new VBox(8, Componente.etichetaObligatorie("Elev"), comboElev), 0, 0);
        grila.add(new VBox(8, Componente.etichetaObligatorie("Competență"), comboCompetenta), 1, 0);
        grila.add(new VBox(8, Componente.etichetaObligatorie("Nota"), comboNota), 2, 0);
        grila.add(new VBox(8, Componente.etichetaObligatorie("Data evaluării"), alegereData), 0, 1);
        grila.add(new VBox(8, Componente.etichetaObligatorie("Evaluator"), campEvaluator), 1, 1);

        butonSalveaza.getStyleClass().add("buton-principal-mic");
        butonSalveaza.setPrefHeight(36);
        butonSalveaza.setMinWidth(Region.USE_PREF_SIZE);
        butonSalveaza.setOnAction(eveniment -> salveaza());
        Button butonGoleste = new Button("Anulează");
        butonGoleste.getStyleClass().add("buton-secundar");
        butonGoleste.setMinWidth(Region.USE_PREF_SIZE);
        butonGoleste.setOnAction(eveniment -> golesteFormular());
        HBox butoane = new HBox(14, butonGoleste, butonSalveaza);
        butoane.setAlignment(Pos.BOTTOM_RIGHT);
        grila.add(butoane, 2, 1);

        titluFormular.getStyleClass().add("titlu-card");
        mesaj.setWrapText(true);
        VBox cardFormular = new VBox(18, titluFormular, grila, mesaj);
        cardFormular.getStyleClass().add("card");
        pagina.getChildren().add(cardFormular);

        campCautare.setPromptText("Caută după elev, competență sau evaluator");
        HBox cautare = new HBox(8, Iconite.icon(Iconite.CAUTARE, 16, null), campCautare);
        cautare.getStyleClass().add("camp-cautare");
        cautare.setPrefWidth(460);
        HBox.setHgrow(campCautare, Priority.ALWAYS);
        campCautare.textProperty().addListener((observabil, vechi, nou) -> aplicaFiltru());

        TableView<Evaluare> tabel = new TableView<>();

        TableColumn<Evaluare, String> coloanaElev = new TableColumn<>("Elev");
        coloanaElev.setCellValueFactory(date -> date.getValue().numeElevProperty());
        coloanaElev.setCellFactory(coloana -> Componente.celulaElev());
        coloanaElev.setMinWidth(175);
        TableColumn<Evaluare, String> coloanaGrupa = new TableColumn<>("Grupa");
        coloanaGrupa.setCellValueFactory(date -> date.getValue().grupaProperty());
        coloanaGrupa.setMinWidth(85);
        TableColumn<Evaluare, String> coloanaCompetenta = new TableColumn<>("Competență");
        coloanaCompetenta.setCellValueFactory(date -> date.getValue().codCompetentaProperty().concat(" – ").concat(date.getValue().denumireCompetentaProperty()));
        coloanaCompetenta.setMinWidth(150);
        TableColumn<Evaluare, Number> coloanaNivel = new TableColumn<>("Nota");
        coloanaNivel.setCellValueFactory(date -> date.getValue().nivelProperty());
        coloanaNivel.setCellFactory(coloana -> Componente.celulaNivel(false));
        coloanaNivel.setMinWidth(90);
        TableColumn<Evaluare, LocalDate> coloanaData = new TableColumn<>("Data");
        coloanaData.setCellValueFactory(date -> date.getValue().dataProperty());
        coloanaData.setCellFactory(coloana -> Componente.celulaData());
        coloanaData.setMinWidth(115);
        TableColumn<Evaluare, String> coloanaEvaluator = new TableColumn<>("Evaluator");
        coloanaEvaluator.setCellValueFactory(date -> date.getValue().evaluatorProperty());
        coloanaEvaluator.setMinWidth(155);
        TableColumn<Evaluare, Void> coloanaActiuni = new TableColumn<>("Acțiuni");
        coloanaActiuni.setSortable(false);
        coloanaActiuni.setMinWidth(110);
        coloanaActiuni.setCellFactory(coloana -> new TableCell<>() {
            @Override
            protected void updateItem(Void valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Evaluare evaluare = getTableRow().getItem();
                Button butonEditeaza = Componente.butonTabel(Iconite.FISIER_EDITEAZA, "Editează");
                butonEditeaza.setOnAction(eveniment -> incarcaInFormular(evaluare));
                Button butonSterge = Componente.butonTabel(Iconite.FISIER_STERGE, "Șterge");
                butonSterge.setOnAction(eveniment -> stergeEvaluare(evaluare));
                HBox butoane = new HBox(18, butonEditeaza, butonSterge);
                butoane.setAlignment(Pos.CENTER_LEFT);
                setGraphic(butoane);
            }
        });
        tabel.getColumns().addAll(coloanaElev, coloanaGrupa, coloanaCompetenta, coloanaNivel,
                coloanaData, coloanaEvaluator, coloanaActiuni);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Nu există evaluări."));
        paginare = new Paginare<>(tabel, evaluariFiltrate, 8);

        Label titluTabel = new Label("Istoricul evaluărilor");
        titluTabel.getStyleClass().add("titlu-card");
        HBox antetTabel = new HBox(titluTabel, Componente.spatiu(), cautare);
        antetTabel.setAlignment(Pos.CENTER_LEFT);
        VBox cardTabel = new VBox(16, antetTabel, tabel, paginare.getBara());
        cardTabel.getStyleClass().add("card");
        pagina.getChildren().add(cardTabel);

        return pagina;
    }

    private void incarcaDate() {
        try {
            listaEvaluari.setAll(EvaluareDAO.toate());
            comboElev.getItems().setAll(ElevDAO.toti());
            comboCompetenta.getItems().setAll(CompetentaDAO.toate());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Evaluările nu au putut fi încărcate: " + exceptie.getMessage());
        }
    }

    private void aplicaFiltru() {
        String text = campCautare.getText().trim().toLowerCase();
        evaluariFiltrate.setPredicate(evaluare -> {
            if (text.isEmpty()) {
                return true;
            }
            String continut = (evaluare.getNumeElev() + " " + evaluare.getCodCompetenta() + " "
                    + evaluare.getDenumireCompetenta() + " " + evaluare.getEvaluator() + " " + evaluare.getGrupa()).toLowerCase();
            return continut.contains(text);
        });
        if (paginare != null) {
            paginare.primaPagina();
        }
    }

    private void incarcaInFormular(Evaluare evaluare) {
        evaluareEditata = evaluare;
        for (Elev elev : comboElev.getItems()) {
            if (elev.getId() == evaluare.getIdElev()) {
                comboElev.setValue(elev);
            }
        }
        for (Competenta competenta : comboCompetenta.getItems()) {
            if (competenta.getId() == evaluare.getIdCompetenta()) {
                comboCompetenta.setValue(competenta);
            }
        }
        comboNota.setValue(evaluare.getNivel());
        alegereData.setValue(evaluare.getData());
        campEvaluator.setText(evaluare.getEvaluator());
        titluFormular.setText("Editează evaluarea");
        butonSalveaza.setText("Salvează modificările");
        mesaj.setText("");
    }

    private void golesteFormular() {
        evaluareEditata = null;
        comboElev.setValue(null);
        comboCompetenta.setValue(null);
        comboNota.setValue(null);
        alegereData.setValue(LocalDate.now());
        campEvaluator.clear();
        titluFormular.setText("Înregistrează evaluare");
        butonSalveaza.setText("Salvează evaluarea");
    }

    private void salveaza() {
        Elev elev = comboElev.getValue();
        Competenta competenta = comboCompetenta.getValue();
        int nivel = 0;
        if (comboNota.getValue() != null) {
            nivel = comboNota.getValue();
        }
        LocalDate data = alegereData.getConverter().fromString(alegereData.getEditor().getText());
        String evaluator = campEvaluator.getText();

        String erori = ValidareService.valideazaEvaluare(elev, competenta, nivel, data, evaluator);
        try {
            if (erori.isEmpty()) {
                int idExclus = 0;
                if (evaluareEditata != null) {
                    idExclus = evaluareEditata.getId();
                }
                if (EvaluareDAO.exista(elev.getId(), competenta.getId(), data, idExclus)) {
                    erori = "Există deja o evaluare pentru acest elev, această competență și această dată.";
                }
            }
            if (!erori.isEmpty()) {
                Componente.mesaj(mesaj, erori, false);
                return;
            }

            if (evaluareEditata == null) {
                EvaluareDAO.adauga(new Evaluare(0, elev.getId(), competenta.getId(), nivel, data, evaluator.trim()));
                Componente.mesaj(mesaj, "Evaluarea a fost salvată.", true);
            } else {
                evaluareEditata.setIdElev(elev.getId());
                evaluareEditata.setIdCompetenta(competenta.getId());
                evaluareEditata.setNivel(nivel);
                evaluareEditata.setData(data);
                evaluareEditata.setEvaluator(evaluator.trim());
                EvaluareDAO.modifica(evaluareEditata);
                Componente.mesaj(mesaj, "Evaluarea a fost actualizată.", true);
            }
            listaEvaluari.setAll(EvaluareDAO.toate());
            golesteFormular();
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Evaluarea nu a putut fi salvată: " + exceptie.getMessage());
        }
    }

    private void stergeEvaluare(Evaluare evaluare) {
        boolean confirmat = Mesaje.confirma("Ștergere evaluare", "Sigur doriți să ștergeți evaluarea elevului "
                + evaluare.getNumeElev() + " la competența " + evaluare.getCodCompetenta() + " din "
                + Componente.formateazaData(evaluare.getData()) + "?");
        if (!confirmat) {
            return;
        }
        try {
            EvaluareDAO.sterge(evaluare.getId());
            listaEvaluari.remove(evaluare);
            if (evaluareEditata == evaluare) {
                golesteFormular();
            }
            Componente.mesaj(mesaj, "Evaluarea a fost ștearsă.", true);
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Evaluarea nu a putut fi ștearsă: " + exceptie.getMessage());
        }
    }
}
