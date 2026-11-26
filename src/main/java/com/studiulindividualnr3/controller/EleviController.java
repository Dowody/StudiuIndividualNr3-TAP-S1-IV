package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.BazaDeDate;
import com.studiulindividualnr3.dao.ArieDAO;
import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Elev;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class EleviController {
    private static final String TOATE_GRUPELE = "Toate grupele";

    private final MainController principal;
    private final String textCautareInitial;
    private final ObservableList<Elev> listaElevi = FXCollections.observableArrayList();
    private final FilteredList<Elev> eleviFiltrati = new FilteredList<>(listaElevi, elev -> true);
    private Paginare<Elev> paginare;
    private final TextField campCautare = new TextField();
    private final ComboBox<String> comboGrupa = new ComboBox<>();
    private final ComboBox<Arie> comboArie = new ComboBox<>();
    private final Spinner<Integer> spinnerNivel = new Spinner<>(1, 10, 1);
    private Set<Integer> eleviCuNivel = new HashSet<>();

    public EleviController(MainController principal, String textCautareInitial) {
        this.principal = principal;
        this.textCautareInitial = textCautareInitial;
    }

    public Node creeaza() {
        incarcaDate();

        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");

        ImageView iconAdauga = Iconite.imagine(Iconite.FISIER_ADAUGA_ELEV, 18);
        iconAdauga.setEffect(new ColorAdjust(0, 0, 1, 0));
        Button butonAdauga = new Button("Adaugă elev", iconAdauga);
        butonAdauga.getStyleClass().add("buton-principal");
        butonAdauga.setMinWidth(Region.USE_PREF_SIZE);
        butonAdauga.setOnAction(eveniment -> principal.afiseazaFormularElev(null));

        HBox antet = new HBox(22, Componente.antet("Elevi", "Gestionează lista elevilor și accesează profilurile digitale."),
                Componente.spatiu(), butonAdauga);
        antet.setAlignment(Pos.CENTER_LEFT);
        pagina.getChildren().add(antet);

        campCautare.setPromptText("Caută după nume");
        HBox cautare = new HBox(8, Iconite.icon(Iconite.CAUTARE, 16, null), campCautare);
        cautare.getStyleClass().add("camp-cautare");
        HBox.setHgrow(campCautare, Priority.ALWAYS);

        comboGrupa.setMaxWidth(Double.MAX_VALUE);
        comboGrupa.setMinWidth(170);
        comboArie.setMinWidth(220);
        comboArie.setMaxWidth(Double.MAX_VALUE);
        spinnerNivel.setPrefWidth(140);

        Button butonReseteaza = new Button("Resetează filtrele", Iconite.icon(Iconite.RESETARE, 20, null));
        butonReseteaza.getStyleClass().add("buton-secundar");
        butonReseteaza.setMinWidth(Region.USE_PREF_SIZE);
        butonReseteaza.setOnAction(eveniment -> reseteazaFiltre());

        VBox filtruCautare = new VBox(8, Componente.etichetaCamp(" "), cautare);
        VBox filtruGrupa = new VBox(8, Componente.etichetaCamp("Grupă"), comboGrupa);
        VBox filtruArie = new VBox(8, Componente.etichetaCamp("Domeniu de competență"), comboArie);
        VBox filtruNivel = new VBox(8, Componente.etichetaCamp("Nota minimă"), spinnerNivel);
        VBox filtruReset = new VBox(8, Componente.etichetaCamp(" "), butonReseteaza);
        HBox.setHgrow(filtruCautare, Priority.ALWAYS);
        HBox.setHgrow(filtruGrupa, Priority.ALWAYS);
        HBox.setHgrow(filtruArie, Priority.ALWAYS);
        HBox randFiltre = new HBox(24, filtruCautare, filtruGrupa, filtruArie, filtruNivel, filtruReset);
        randFiltre.setAlignment(Pos.BOTTOM_LEFT);

        VBox cardFiltre = Componente.card("Filtre", null);
        cardFiltre.getChildren().add(randFiltre);
        pagina.getChildren().add(cardFiltre);

        TableView<Elev> tabel = new TableView<>();

        TableColumn<Elev, String> coloanaNume = new TableColumn<>("Nume și prenume");
        coloanaNume.setCellValueFactory(date -> date.getValue().numeProperty().concat(" ").concat(date.getValue().prenumeProperty()));
        coloanaNume.setCellFactory(coloana -> Componente.celulaElev());
        coloanaNume.setMinWidth(200);
        TableColumn<Elev, String> coloanaGrupa = new TableColumn<>("Grupa");
        coloanaGrupa.setCellValueFactory(date -> date.getValue().grupaProperty());
        TableColumn<Elev, Number> coloanaCompetente = new TableColumn<>("Competențe evaluate");
        coloanaCompetente.setCellValueFactory(date -> date.getValue().competenteEvaluateProperty());
        coloanaCompetente.getStyleClass().add("coloana-centru");
        coloanaCompetente.setMinWidth(175);
        coloanaGrupa.setMinWidth(90);
        TableColumn<Elev, Number> coloanaNivel = new TableColumn<>("Nota medie");
        coloanaNivel.setCellValueFactory(date -> date.getValue().nivelMediuProperty());
        coloanaNivel.setCellFactory(coloana -> Componente.celulaNivel(true));
        coloanaNivel.setMinWidth(120);
        TableColumn<Elev, LocalDate> coloanaUltima = new TableColumn<>("Ultima evaluare");
        coloanaUltima.setCellValueFactory(date -> date.getValue().ultimaEvaluareProperty());
        coloanaUltima.setCellFactory(coloana -> Componente.celulaData());
        coloanaUltima.setMinWidth(145);
        TableColumn<Elev, Void> coloanaActiuni = new TableColumn<>("Acțiuni");
        coloanaActiuni.setSortable(false);
        coloanaActiuni.setMinWidth(150);
        coloanaActiuni.setCellFactory(coloana -> new TableCell<>() {
            @Override
            protected void updateItem(Void valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Elev elev = getTableRow().getItem();
                Button butonProfil = Componente.butonTabel(Iconite.FISIER_PROFIL, "Profil");
                butonProfil.setOnAction(eveniment -> principal.afiseazaProgres(elev));
                Button butonEditeaza = Componente.butonTabel(Iconite.FISIER_EDITEAZA, "Editează");
                butonEditeaza.setOnAction(eveniment -> principal.afiseazaFormularElev(elev));
                Button butonSterge = Componente.butonTabel(Iconite.FISIER_STERGE, "Șterge");
                butonSterge.setOnAction(eveniment -> stergeElev(elev));
                HBox butoane = new HBox(18, butonProfil, butonEditeaza, butonSterge);
                butoane.setAlignment(Pos.CENTER_LEFT);
                setGraphic(butoane);
            }
        });
        tabel.getColumns().addAll(coloanaNume, coloanaGrupa, coloanaCompetente, coloanaNivel, coloanaUltima, coloanaActiuni);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Nu există elevi care să corespundă filtrelor."));
        paginare = new Paginare<>(tabel, eleviFiltrati, 8);

        VBox cardTabel = Componente.card("Lista elevilor", "Vezi, editează și gestionează elevii din sistem.");
        cardTabel.getChildren().addAll(tabel, paginare.getBara());
        pagina.getChildren().add(cardTabel);

        campCautare.textProperty().addListener((observabil, vechi, nou) -> aplicaFiltre());
        comboGrupa.valueProperty().addListener((observabil, vechi, nou) -> aplicaFiltre());
        comboArie.valueProperty().addListener((observabil, vechi, nou) -> aplicaFiltre());
        spinnerNivel.valueProperty().addListener((observabil, vechi, nou) -> aplicaFiltre());

        if (textCautareInitial != null && !textCautareInitial.isEmpty()) {
            campCautare.setText(textCautareInitial);
        }
        aplicaFiltre();
        return pagina;
    }

    private void incarcaDate() {
        try {
            listaElevi.setAll(ElevDAO.toti());
            comboGrupa.getItems().clear();
            comboGrupa.getItems().add(TOATE_GRUPELE);
            comboGrupa.getItems().addAll(ElevDAO.grupe());
            comboGrupa.setValue(TOATE_GRUPELE);
            comboArie.getItems().clear();
            comboArie.getItems().add(new Arie(0, "Toate domeniile"));
            comboArie.getItems().addAll(ArieDAO.toate());
            comboArie.getSelectionModel().selectFirst();
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Lista elevilor nu a putut fi încărcată: " + exceptie.getMessage());
        }
    }

    private void aplicaFiltre() {
        String text = "";
        if (campCautare.getText() != null) {
            text = campCautare.getText().trim().toLowerCase();
        }
        String grupa = comboGrupa.getValue();
        int idArie = 0;
        if (comboArie.getValue() != null) {
            idArie = comboArie.getValue().getId();
        }
        int nivelMinim = spinnerNivel.getValue();
        boolean filtruNivel = idArie != 0 || nivelMinim > 1;
        if (filtruNivel) {
            try {
                eleviCuNivel = ElevDAO.eleviCuNivelMinim(idArie, nivelMinim);
            } catch (SQLException exceptie) {
                Mesaje.eroare("Eroare bază de date", "Filtrul nu a putut fi aplicat: " + exceptie.getMessage());
            }
        }

        String textCautat = text;
        eleviFiltrati.setPredicate(elev -> {
            String numePrenume = (elev.getNume() + " " + elev.getPrenume()).toLowerCase();
            String prenumeNume = (elev.getPrenume() + " " + elev.getNume()).toLowerCase();
            if (!textCautat.isEmpty() && !numePrenume.contains(textCautat) && !prenumeNume.contains(textCautat)) {
                return false;
            }
            if (grupa != null && !grupa.equals(TOATE_GRUPELE) && !grupa.equals(elev.getGrupa())) {
                return false;
            }
            if (filtruNivel && !eleviCuNivel.contains(elev.getId())) {
                return false;
            }
            return true;
        });
        if (paginare != null) {
            paginare.primaPagina();
        }
    }

    private void reseteazaFiltre() {
        campCautare.clear();
        comboGrupa.setValue(TOATE_GRUPELE);
        comboArie.getSelectionModel().selectFirst();
        spinnerNivel.getValueFactory().setValue(1);
        aplicaFiltre();
    }

    private void stergeElev(Elev elev) {
        boolean confirmat = Mesaje.confirma("Ștergere elev",
                "Sigur doriți să ștergeți elevul " + elev.getNumeComplet() + " (" + elev.getGrupa() + ")?");
        if (!confirmat) {
            return;
        }
        try {
            ElevDAO.sterge(elev.getId());
            listaElevi.remove(elev);
            Mesaje.info("Elev șters", "Elevul " + elev.getNumeComplet() + " a fost șters.");
        } catch (SQLException exceptie) {
            if (BazaDeDate.esteEroareCheieStraina(exceptie)) {
                Mesaje.eroare("Ștergere imposibilă", "Elevul " + elev.getNumeComplet()
                        + " are evaluări înregistrate și nu poate fi șters.\n"
                        + "Ștergeți mai întâi evaluările lui din secțiunea Evaluări.");
            } else {
                Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
            }
        }
    }
}
