package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.ArieDAO;
import com.studiulindividualnr3.dao.BazaDeDate;
import com.studiulindividualnr3.dao.CompetentaDAO;
import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Competenta;
import com.studiulindividualnr3.service.ValidareService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.function.BooleanSupplier;

public class CompetenteController {
    private final ObservableList<Arie> listaArii = FXCollections.observableArrayList();
    private final ObservableList<Competenta> listaCompetente = FXCollections.observableArrayList();
    private final FilteredList<Competenta> competenteFiltrate = new FilteredList<>(listaCompetente, competenta -> true);
    private final TableView<Competenta> tabelCompetente = new TableView<>();
    private final VBox listaCapitole = new VBox(4);
    private final TextField campCautare = new TextField();
    private final Label titluLista = new Label();
    private final Label numarLista = new Label();
    private Paginare<Competenta> paginare;
    private int idArieSelectata = 0;

    public Node creeaza() {
        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");

        ImageView iconCapitol = Iconite.imagine(Iconite.FISIER_ADAUGA, 14);
        iconCapitol.setOpacity(0.8);
        Button butonCapitolNou = new Button("Capitol nou", iconCapitol);
        butonCapitolNou.getStyleClass().add("buton-actiune");
        butonCapitolNou.setOnAction(eveniment -> dialogCapitol(null));
        ImageView iconCompetenta = Iconite.imagine(Iconite.FISIER_ADAUGA, 14);
        iconCompetenta.setEffect(new ColorAdjust(0, 0, 1, 0));
        Button butonCompetentaNoua = new Button("Competență nouă", iconCompetenta);
        butonCompetentaNoua.getStyleClass().add("buton-principal-mic");
        butonCompetentaNoua.setOnAction(eveniment -> dialogCompetenta(null));
        HBox antet = new HBox(12, Componente.antet("Competențe",
                "Lista capitolelor și a competențelor digitale."),
                Componente.spatiu(), butonCapitolNou, butonCompetentaNoua);
        antet.setAlignment(Pos.CENTER_LEFT);
        pagina.getChildren().add(antet);

        Label titluCapitole = new Label("Capitole");
        titluCapitole.getStyleClass().add("titlu-card");
        VBox cardCapitole = new VBox(12, titluCapitole, listaCapitole);
        cardCapitole.getStyleClass().add("card");
        cardCapitole.setPrefWidth(330);
        cardCapitole.setMinWidth(330);

        titluLista.getStyleClass().add("titlu-card");
        numarLista.getStyleClass().add("subtitlu-card");
        campCautare.setPromptText("Caută după cod sau denumire");
        campCautare.textProperty().addListener((observabil, vechi, nou) -> aplicaFiltru());
        HBox cautare = new HBox(8, Iconite.icon(Iconite.CAUTARE, 16, null), campCautare);
        cautare.getStyleClass().add("camp-cautare");
        cautare.setPrefWidth(320);
        HBox.setHgrow(campCautare, Priority.ALWAYS);
        HBox antetLista = new HBox(new VBox(4, titluLista, numarLista), Componente.spatiu(), cautare);
        antetLista.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Competenta, String> coloanaCod = new TableColumn<>("Cod");
        coloanaCod.setCellValueFactory(date -> date.getValue().codProperty());
        coloanaCod.setMinWidth(70);
        coloanaCod.setMaxWidth(90);
        TableColumn<Competenta, String> coloanaDenumire = new TableColumn<>("Denumire competență");
        coloanaDenumire.setCellValueFactory(date -> date.getValue().denumireProperty());
        coloanaDenumire.setMinWidth(260);
        TableColumn<Competenta, String> coloanaArie = new TableColumn<>("Capitol");
        coloanaArie.setCellValueFactory(date -> date.getValue().denumireArieProperty());
        coloanaArie.setMinWidth(170);
        TableColumn<Competenta, Void> coloanaActiuni = new TableColumn<>("Acțiuni");
        coloanaActiuni.setSortable(false);
        coloanaActiuni.setMinWidth(80);
        coloanaActiuni.setMaxWidth(90);
        coloanaActiuni.setCellFactory(coloana -> new TableCell<>() {
            @Override
            protected void updateItem(Void valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Competenta competenta = getTableRow().getItem();
                Button butonEditeaza = Componente.butonTabel(Iconite.FISIER_EDITEAZA, "Editează");
                butonEditeaza.setOnAction(eveniment -> dialogCompetenta(competenta));
                HBox butoane = new HBox(butonEditeaza);
                butoane.setAlignment(Pos.CENTER_LEFT);
                setGraphic(butoane);
            }
        });
        tabelCompetente.getColumns().addAll(coloanaCod, coloanaDenumire, coloanaArie, coloanaActiuni);
        tabelCompetente.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelCompetente.setPlaceholder(new Label("Nu există competențe care să corespundă căutării."));
        paginare = new Paginare<>(tabelCompetente, competenteFiltrate, 8);

        VBox cardCompetente = new VBox(16, antetLista, tabelCompetente, paginare.getBara());
        cardCompetente.getStyleClass().add("card");
        HBox.setHgrow(cardCompetente, Priority.ALWAYS);

        HBox rand = new HBox(18, cardCapitole, cardCompetente);
        rand.setAlignment(Pos.TOP_LEFT);
        pagina.getChildren().add(rand);

        incarcaDate();
        return pagina;
    }

    private void incarcaDate() {
        try {
            listaArii.setAll(ArieDAO.toate());
            listaCompetente.setAll(CompetentaDAO.toate());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", "Nomenclatorul nu a putut fi încărcat: " + exceptie.getMessage());
        }
        boolean existaSelectia = false;
        for (Arie arie : listaArii) {
            if (arie.getId() == idArieSelectata) {
                existaSelectia = true;
            }
        }
        if (!existaSelectia) {
            idArieSelectata = 0;
        }
        construiesteListaCapitole();
        aplicaFiltru();
    }

    private void construiesteListaCapitole() {
        listaCapitole.getChildren().clear();
        listaCapitole.getChildren().add(randCapitol(null, "Toate capitolele", listaCompetente.size()));
        for (Arie arie : listaArii) {
            listaCapitole.getChildren().add(randCapitol(arie, arie.getDenumire(), arie.getNumarCompetente()));
        }
    }

    private HBox randCapitol(Arie arie, String denumire, int numar) {
        int idArie = 0;
        if (arie != null) {
            idArie = arie.getId();
        }
        Label eticheta = new Label(denumire);
        eticheta.getStyleClass().add("nume-capitol");
        eticheta.setWrapText(true);
        eticheta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(eticheta, Priority.ALWAYS);
        Label etichetaNumar = new Label(String.valueOf(numar));
        etichetaNumar.getStyleClass().add("numar-capitol");
        etichetaNumar.setMinWidth(24);

        HBox rand = new HBox(10, eticheta, etichetaNumar);
        rand.setAlignment(Pos.CENTER_LEFT);
        rand.getStyleClass().add("rand-capitol");
        if (idArie == idArieSelectata) {
            rand.getStyleClass().add("rand-capitol-activ");
        }
        if (arie != null) {
            Button butonEditeaza = Componente.butonTabel(Iconite.FISIER_EDITEAZA, "Redenumește");
            butonEditeaza.setOnAction(eveniment -> dialogCapitol(arie));
            rand.getChildren().add(butonEditeaza);
        }
        int idAles = idArie;
        rand.setOnMouseClicked(eveniment -> {
            idArieSelectata = idAles;
            construiesteListaCapitole();
            aplicaFiltru();
        });
        return rand;
    }

    private void aplicaFiltru() {
        String text = "";
        if (campCautare.getText() != null) {
            text = campCautare.getText().trim().toLowerCase();
        }
        String textCautat = text;
        competenteFiltrate.setPredicate(competenta -> {
            if (idArieSelectata != 0 && competenta.getIdArie() != idArieSelectata) {
                return false;
            }
            String continut = (competenta.getCod() + " " + competenta.getDenumire()).toLowerCase();
            return textCautat.isEmpty() || continut.contains(textCautat);
        });
        titluLista.setText("Toate competențele");
        for (Arie arie : listaArii) {
            if (arie.getId() == idArieSelectata) {
                titluLista.setText(arie.getDenumire());
            }
        }
        numarLista.setText(competenteFiltrate.size() + " competențe");
        if (paginare != null) {
            paginare.primaPagina();
        }
    }

    private void deschideDialog(String titlu, Node campuri, Label mesaj, BooleanSupplier salvare, BooleanSupplier stergere) {
        Stage fereastra = new Stage();
        fereastra.initModality(Modality.APPLICATION_MODAL);
        fereastra.setTitle(titlu);
        fereastra.getIcons().add(Iconite.imagineLogo());

        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-pagina");
        mesaj.setWrapText(true);

        Button butonAnuleaza = new Button("Anulează");
        butonAnuleaza.getStyleClass().add("buton-secundar");
        butonAnuleaza.setOnAction(eveniment -> fereastra.close());
        Button butonSalveaza = new Button("Salvează");
        butonSalveaza.getStyleClass().add("buton-principal");
        butonSalveaza.setDefaultButton(true);
        butonSalveaza.setOnAction(eveniment -> {
            if (salvare.getAsBoolean()) {
                fereastra.close();
            } else {
                fereastra.sizeToScene();
            }
        });
        HBox butoane = new HBox(12, Componente.spatiu(), butonAnuleaza, butonSalveaza);
        if (stergere != null) {
            Button butonSterge = new Button("Șterge", Iconite.imagine(Iconite.FISIER_STERGE, 14));
            butonSterge.getStyleClass().addAll("buton-secundar", "buton-sterge");
            butonSterge.setOnAction(eveniment -> {
                if (stergere.getAsBoolean()) {
                    fereastra.close();
                }
            });
            butoane.getChildren().add(0, butonSterge);
        }
        butoane.setAlignment(Pos.CENTER_RIGHT);

        VBox continut = new VBox(18, etichetaTitlu, campuri, mesaj, butoane);
        continut.getStyleClass().add("fereastra-despre");
        continut.setPrefWidth(520);
        Scene scena = new Scene(continut);
        scena.getStylesheets().add(CompetenteController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }

    private void dialogCapitol(Arie arieExistenta) {
        TextField campDenumire = new TextField();
        campDenumire.setPromptText("Denumirea capitolului");
        campDenumire.getStyleClass().add("camp");
        if (arieExistenta != null) {
            campDenumire.setText(arieExistenta.getDenumire());
        }
        Label mesaj = new Label();
        VBox campuri = new VBox(8, Componente.etichetaObligatorie("Denumire"), campDenumire);
        String titlu = "Capitol nou";
        if (arieExistenta != null) {
            titlu = "Redenumește capitolul";
        }
        BooleanSupplier stergere = null;
        if (arieExistenta != null) {
            stergere = () -> stergeArie(arieExistenta);
        }
        deschideDialog(titlu, campuri, mesaj, () -> salveazaCapitol(arieExistenta, campDenumire.getText().trim(), mesaj), stergere);
    }

    private boolean salveazaCapitol(Arie arieExistenta, String denumire, Label mesaj) {
        String eroare = ValidareService.valideazaArie(denumire);
        if (!eroare.isEmpty()) {
            Componente.mesaj(mesaj, eroare, false);
            return false;
        }
        try {
            int idExistent = ArieDAO.cautaId(denumire);
            if (idExistent != 0 && (arieExistenta == null || idExistent != arieExistenta.getId())) {
                Componente.mesaj(mesaj, "Capitolul „" + denumire + "” există deja.", false);
                return false;
            }
            if (arieExistenta == null) {
                idArieSelectata = ArieDAO.adauga(new Arie(0, denumire));
            } else {
                arieExistenta.setDenumire(denumire);
                ArieDAO.modifica(arieExistenta);
            }
            incarcaDate();
            return true;
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
            return false;
        }
    }

    private boolean stergeArie(Arie arie) {
        if (!Mesaje.confirma("Ștergere capitol", "Sigur doriți să ștergeți capitolul „" + arie.getDenumire() + "”?")) {
            return false;
        }
        try {
            ArieDAO.sterge(arie.getId());
            incarcaDate();
            return true;
        } catch (SQLException exceptie) {
            if (BazaDeDate.esteEroareCheieStraina(exceptie)) {
                Mesaje.eroare("Ștergere imposibilă", "Capitolul „" + arie.getDenumire()
                        + "” conține competențe. Ștergeți sau mutați mai întâi competențele lui.");
            } else {
                Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
            }
        }
        return false;
    }

    private void dialogCompetenta(Competenta competentaExistenta) {
        ComboBox<Arie> comboArie = new ComboBox<>(listaArii);
        comboArie.setPromptText("Selectați capitolul");
        comboArie.setMaxWidth(Double.MAX_VALUE);
        TextField campCod = new TextField();
        campCod.setPromptText("ex. 1.1");
        campCod.getStyleClass().add("camp");
        campCod.setPrefWidth(110);
        TextField campDenumire = new TextField();
        campDenumire.setPromptText("Denumirea competenței");
        campDenumire.getStyleClass().add("camp");

        int idArieImplicita = idArieSelectata;
        if (competentaExistenta != null) {
            idArieImplicita = competentaExistenta.getIdArie();
            campCod.setText(competentaExistenta.getCod());
            campDenumire.setText(competentaExistenta.getDenumire());
        }
        for (Arie arie : listaArii) {
            if (arie.getId() == idArieImplicita) {
                comboArie.setValue(arie);
            }
        }

        VBox campDenumireBox = new VBox(8, Componente.etichetaObligatorie("Denumire"), campDenumire);
        HBox.setHgrow(campDenumireBox, Priority.ALWAYS);
        HBox randCod = new HBox(16, new VBox(8, Componente.etichetaObligatorie("Cod"), campCod), campDenumireBox);
        VBox campuri = new VBox(16, new VBox(8, Componente.etichetaObligatorie("Capitol"), comboArie), randCod);
        Label mesaj = new Label();
        String titlu = "Competență nouă";
        if (competentaExistenta != null) {
            titlu = "Editează competența";
        }
        BooleanSupplier stergere = null;
        if (competentaExistenta != null) {
            stergere = () -> stergeCompetenta(competentaExistenta);
        }
        deschideDialog(titlu, campuri, mesaj, () -> salveazaCompetenta(competentaExistenta, comboArie.getValue(),
                campCod.getText().trim(), campDenumire.getText().trim(), mesaj), stergere);
    }

    private boolean salveazaCompetenta(Competenta competentaExistenta, Arie arie, String cod, String denumire, Label mesaj) {
        String erori = "";
        if (arie == null) {
            erori += "Selectați capitolul.\n";
        }
        erori += ValidareService.valideazaCompetenta(cod, denumire);
        if (!erori.trim().isEmpty()) {
            Componente.mesaj(mesaj, erori.trim(), false);
            return false;
        }
        try {
            int idExistent = CompetentaDAO.cautaIdDupaCod(cod);
            if (idExistent != 0 && (competentaExistenta == null || idExistent != competentaExistenta.getId())) {
                Componente.mesaj(mesaj, "Codul „" + cod + "” există deja în nomenclator.", false);
                return false;
            }
            if (competentaExistenta == null) {
                CompetentaDAO.adauga(new Competenta(0, arie.getId(), cod, denumire));
            } else {
                competentaExistenta.setIdArie(arie.getId());
                competentaExistenta.setCod(cod);
                competentaExistenta.setDenumire(denumire);
                CompetentaDAO.modifica(competentaExistenta);
            }
            incarcaDate();
            return true;
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
            return false;
        }
    }

    private boolean stergeCompetenta(Competenta competenta) {
        if (!Mesaje.confirma("Ștergere competență", "Sigur doriți să ștergeți competența " + competenta.getCod()
                + " – " + competenta.getDenumire() + "?")) {
            return false;
        }
        try {
            CompetentaDAO.sterge(competenta.getId());
            incarcaDate();
            return true;
        } catch (SQLException exceptie) {
            if (BazaDeDate.esteEroareCheieStraina(exceptie)) {
                Mesaje.eroare("Ștergere imposibilă", "Competența " + competenta.getCod()
                        + " are evaluări înregistrate și nu poate fi ștearsă.");
            } else {
                Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
            }
        }
        return false;
    }
}
