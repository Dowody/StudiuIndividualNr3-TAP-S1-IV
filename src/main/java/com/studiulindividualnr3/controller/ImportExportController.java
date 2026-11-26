package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.model.RezultatImport;
import com.studiulindividualnr3.service.ExportService;
import com.studiulindividualnr3.service.ImportService;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class ImportExportController {
    private static final String[] FORMAT_NOMENCLATOR = {
            "Fișier JSON cu cheia „arii”. Fiecare capitol are o denumire și o listă de competențe.",
            "{\n"
                    + "  \"arii\": [\n"
                    + "    {\n"
                    + "      \"denumire\": \"Grafică pe calculator\",\n"
                    + "      \"competente\": [\n"
                    + "        { \"cod\": \"6.1\", \"denumire\": \"Prelucrarea imaginilor raster\" },\n"
                    + "        { \"cod\": \"6.2\", \"denumire\": \"Desenarea în grafică vectorială\" }\n"
                    + "      ]\n"
                    + "    }\n"
                    + "  ]\n"
                    + "}",
            "• Codul are formatul X.Y (de exemplu 6.1) și este unic.\n"
                    + "• Capitolele și codurile care există deja sunt ignorate.\n"
                    + "• Exemplu: samples/capitole_import.json (adaugă 2 capitole noi)"
    };
    private static final String[] FORMAT_EVALUARI = {
            "Fișier JSON cu cheia „evaluari”. Fiecare element este o notă pentru un elev la o competență.",
            "{\n"
                    + "  \"evaluari\": [\n"
                    + "    {\n"
                    + "      \"nume\": \"Vrabie\",\n"
                    + "      \"prenume\": \"Alexandru\",\n"
                    + "      \"grupa\": \"P-2311\",\n"
                    + "      \"cod_competenta\": \"1.1\",\n"
                    + "      \"nota\": 9,\n"
                    + "      \"data\": \"2026-11-20\",\n"
                    + "      \"evaluator\": \"Ceban Svetlana\"\n"
                    + "    }\n"
                    + "  ]\n"
                    + "}",
            "• Nota este un număr întreg între 1 și 10.\n"
                    + "• Data are formatul aaaa-ll-zz și nu poate fi în viitor.\n"
                    + "• Codul competenței trebuie să existe în secțiunea Competențe.\n"
                    + "• Elevii care nu există sunt creați automat.\n"
                    + "• Rândurile greșite sunt raportate, cele corecte se importă.\n"
                    + "• Exemple: samples/note_import_corect.json, samples/note_import_cu_erori.json"
    };
    private static final String[] FORMAT_CSV = {
            "Fișierul CSV creat de butonul „Exportă CSV”. Coloanele sunt separate prin „;”.",
            ExportService.ANTET_CSV + "\n"
                    + "Vrabie;Alexandru;P-2311;Algoritmi și programare;1.1;Elaborarea algoritmilor...;9;2026-11-20;Ceban Svetlana",
            "• Prima linie este exact antetul de mai sus.\n"
                    + "• Fiecare rând are 9 coloane.\n"
                    + "• Notele care există deja sunt ignorate.\n"
                    + "• Exemplu: samples/note_reimport.csv"
    };

    private final TextArea zonaRaport = new TextArea();
    private final VBox cardRaport = Componente.card("Rezultatul ultimei operații", null);

    public Node creeaza() {
        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");
        pagina.getChildren().add(Componente.antet("Import / Export",
                "Aduceți date din fișiere JSON sau CSV și salvați profilurile elevilor."));

        Label titluImport = new Label("Import");
        titluImport.getStyleClass().add("titlu-sectiune");
        Label titluExport = new Label("Export");
        titluExport.getStyleClass().add("titlu-sectiune");

        VBox card = new VBox(6,
                titluImport,
                randOperatie(Iconite.STRATURI, "Capitole și competențe", "Adaugă în secțiunea Competențe lista de capitole și competențe dintr-un fișier JSON.",
                        "Alege JSON", eveniment -> importaNomenclator(), FORMAT_NOMENCLATOR),
                new Separator(),
                randOperatie(Iconite.EVALUARI, "Note din fișier", "Adaugă multe note deodată dintr-un fișier JSON, în loc să le introduceți pe rând.",
                        "Alege JSON", eveniment -> importaEvaluariJson(), FORMAT_EVALUARI),
                new Separator(),
                randOperatie(Iconite.INCARCA, "Note dintr-un export", "Readuce notele dintr-un fișier CSV salvat anterior cu „Exportă CSV”.",
                        "Alege CSV", eveniment -> importaEvaluariCsv(), FORMAT_CSV),
                titluExport,
                randOperatie(Iconite.DESCARCA, "Notele elevilor (Excel)", "Tabel .xlsx formatat, cu nota curentă a fiecărui elev pe fiecare competență.",
                        "Exportă Excel", eveniment -> exportaExcel(), null),
                new Separator(),
                randOperatie(Iconite.DESCARCA, "Notele elevilor (CSV)", "Același conținut în format CSV; poate fi readus cu „Note dintr-un export”.",
                        "Exportă CSV", eveniment -> exportaProfiluri(), null));
        card.getStyleClass().add("card");
        card.setMaxWidth(900);
        pagina.getChildren().add(card);


        zonaRaport.setEditable(false);
        zonaRaport.setWrapText(true);
        zonaRaport.setPrefHeight(220);
        zonaRaport.getStyleClass().add("zona-raport");
        cardRaport.getChildren().add(zonaRaport);
        cardRaport.setMaxWidth(900);
        cardRaport.setVisible(false);
        cardRaport.setManaged(false);
        pagina.getChildren().add(cardRaport);
        return pagina;
    }

    private HBox randOperatie(String forma, String titlu, String descriere, String textButon,
                              EventHandler<ActionEvent> actiune, String[] format) {
        StackPane patrat = new StackPane(Iconite.icon(forma, 18, null));
        patrat.getStyleClass().add("patrat-icon");
        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-actiune");
        Label etichetaDescriere = new Label(descriere);
        etichetaDescriere.getStyleClass().add("subtitlu-card");
        etichetaDescriere.setWrapText(true);
        VBox texte = new VBox(2, etichetaTitlu, etichetaDescriere);
        HBox.setHgrow(texte, Priority.ALWAYS);
        Button buton = new Button(textButon);
        buton.getStyleClass().add("buton-actiune");
        buton.setMinWidth(Region.USE_PREF_SIZE);
        buton.setOnAction(actiune);
        HBox rand = new HBox(16, patrat, texte, buton);
        if (format != null) {
            ImageView iconAjutor = Iconite.imagine(Iconite.FISIER_SEMN_INTREBARE, 16);
            iconAjutor.setOpacity(0.6);
            Button butonFormat = new Button(null, iconAjutor);
            butonFormat.getStyleClass().add("buton-actiune");
            butonFormat.setTooltip(new Tooltip("Cum trebuie să arate fișierul"));
            butonFormat.setOnAction(eveniment -> arataFormat(titlu, format));
            rand.getChildren().add(2, butonFormat);
        }
        rand.setAlignment(Pos.CENTER_LEFT);
        rand.getStyleClass().add("rand-operatie");
        return rand;
    }

    private void arataFormat(String titlu, String[] format) {
        Stage fereastra = new Stage();
        fereastra.initModality(Modality.APPLICATION_MODAL);
        fereastra.setTitle("Formatul fișierului");
        fereastra.getIcons().add(Iconite.imagineLogo());

        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-pagina");
        Label descriere = new Label(format[0]);
        descriere.getStyleClass().add("subtitlu-card");
        descriere.setWrapText(true);
        Label exemplu = new Label(format[1]);
        exemplu.getStyleClass().add("cod-exemplu");
        exemplu.setMaxWidth(Double.MAX_VALUE);
        Label reguli = new Label(format[2]);
        reguli.setWrapText(true);

        Button butonInchide = new Button("Am înțeles");
        butonInchide.getStyleClass().add("buton-principal");
        butonInchide.setDefaultButton(true);
        butonInchide.setOnAction(eveniment -> fereastra.close());
        HBox butoane = new HBox(Componente.spatiu(), butonInchide);

        VBox continut = new VBox(16, etichetaTitlu, descriere, exemplu, reguli, butoane);
        continut.getStyleClass().add("fereastra-despre");
        continut.setPrefWidth(640);
        Scene scena = new Scene(continut);
        scena.getStylesheets().add(ImportExportController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }

    private void arataRaport(String text) {
        zonaRaport.setText(text);
        cardRaport.setVisible(true);
        cardRaport.setManaged(true);
    }

    private File alegeFisier(String titlu, String descriere, String extensie) {
        FileChooser alegator = new FileChooser();
        alegator.setTitle(titlu);
        alegator.getExtensionFilters().add(new FileChooser.ExtensionFilter(descriere, extensie));
        File dosarExemple = new File("samples");
        if (dosarExemple.isDirectory()) {
            alegator.setInitialDirectory(dosarExemple);
        }
        return alegator.showOpenDialog(zonaRaport.getScene().getWindow());
    }

    private void importaNomenclator() {
        File fisier = alegeFisier("Alege fișierul cu capitole și competențe", "Fișiere JSON", "*.json");
        if (fisier == null) {
            return;
        }
        try {
            afiseazaRezultat("Import nomenclator", fisier, ImportService.importaNomenclator(fisier));
        } catch (IOException exceptie) {
            Mesaje.eroare("Eroare la citirea fișierului", exceptie.getMessage());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
        }
    }

    private void importaEvaluariJson() {
        File fisier = alegeFisier("Alege fișierul cu evaluări", "Fișiere JSON", "*.json");
        if (fisier == null) {
            return;
        }
        try {
            afiseazaRezultat("Import evaluări JSON", fisier, ImportService.importaEvaluariJson(fisier));
        } catch (IOException exceptie) {
            Mesaje.eroare("Eroare la citirea fișierului", exceptie.getMessage());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
        }
    }

    private void importaEvaluariCsv() {
        File fisier = alegeFisier("Alege fișierul CSV exportat", "Fișiere CSV", "*.csv");
        if (fisier == null) {
            return;
        }
        try {
            afiseazaRezultat("Reimport CSV", fisier, ImportService.importaEvaluariCsv(fisier));
        } catch (IOException exceptie) {
            Mesaje.eroare("Eroare la citirea fișierului", exceptie.getMessage());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
        }
    }

    private void exportaExcel() {
        FileChooser alegator = new FileChooser();
        alegator.setTitle("Salvează notele elevilor");
        alegator.getExtensionFilters().add(new FileChooser.ExtensionFilter("Registru Excel", "*.xlsx"));
        alegator.setInitialFileName("note_elevi_" + LocalDate.now() + ".xlsx");
        File fisier = alegator.showSaveDialog(zonaRaport.getScene().getWindow());
        if (fisier == null) {
            return;
        }
        try {
            int numarRanduri = ExportService.exportaExcel(fisier);
            arataRaport("Export Excel\nFișier: " + fisier.getAbsolutePath()
                    + "\nRânduri exportate: " + numarRanduri);
            Mesaje.info("Export reușit", numarRanduri + " rânduri au fost salvate în " + fisier.getName() + ".");
        } catch (IOException exceptie) {
            Mesaje.eroare("Eroare la scrierea fișierului", exceptie.getMessage());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
        }
    }

    private void exportaProfiluri() {
        FileChooser alegator = new FileChooser();
        alegator.setTitle("Salvează profilurile elevilor");
        alegator.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fișiere CSV", "*.csv"));
        alegator.setInitialFileName("profiluri_elevi_" + LocalDate.now() + ".csv");
        File fisier = alegator.showSaveDialog(zonaRaport.getScene().getWindow());
        if (fisier == null) {
            return;
        }
        try {
            int numarRanduri = ExportService.exportaProfiluri(fisier);
            arataRaport("Export profiluri CSV\nFișier: " + fisier.getAbsolutePath()
                    + "\nRânduri exportate: " + numarRanduri);
            Mesaje.info("Export reușit", numarRanduri + " rânduri au fost salvate în " + fisier.getName() + ".");
        } catch (IOException exceptie) {
            Mesaje.eroare("Eroare la scrierea fișierului", exceptie.getMessage());
        } catch (SQLException exceptie) {
            Mesaje.eroare("Eroare bază de date", exceptie.getMessage());
        }
    }

    private void afiseazaRezultat(String operatie, File fisier, RezultatImport rezultat) {
        String raport = operatie + "\nFișier: " + fisier.getName()
                + "\nÎnregistrări importate: " + rezultat.getImportate()
                + "\nÎnregistrări ignorate (existau deja): " + rezultat.getIgnorate()
                + "\nRânduri cu erori: " + rezultat.getErori().size();
        if (!rezultat.getErori().isEmpty()) {
            raport += "\n\nErori:";
            for (String eroare : rezultat.getErori()) {
                raport += "\n • " + eroare;
            }
        }
        arataRaport(raport);

        String rezumat = "Importate: " + rezultat.getImportate() + "\nIgnorate: " + rezultat.getIgnorate()
                + "\nErori: " + rezultat.getErori().size();
        if (rezultat.getErori().isEmpty()) {
            Mesaje.info(operatie + " reușit", rezumat);
        } else {
            Mesaje.eroare(operatie + " finalizat cu erori", rezumat + "\n\nDetaliile sunt afișate pe pagină, sub listă.");
        }
    }
}
