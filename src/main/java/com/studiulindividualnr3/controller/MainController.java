package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.model.Elev;
import com.studiulindividualnr3.model.Utilizator;
import javafx.application.HostServices;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainController {
    public static final String FISIER_STIL = "/com/studiulindividualnr3/stil.css";

    private final Stage fereastra;
    private final HostServices serviciiGazda;
    private final Utilizator utilizatorCurent;
    private final BorderPane radacina = new BorderPane();
    private final ScrollPane zonaContinut = new ScrollPane();
    private final List<Button> butoaneMeniu = new ArrayList<>();
    private final ImageView iconElevi = Iconite.imagine(Iconite.FISIER_GRUP, 17);
    private final HBox cont = new HBox(10);
    private int paginaActiva = 0;

    public MainController(Stage fereastra, HostServices serviciiGazda, Utilizator utilizatorCurent) {
        this.fereastra = fereastra;
        this.serviciiGazda = serviciiGazda;
        this.utilizatorCurent = utilizatorCurent;
    }

    public void afiseaza() {
        Scene scena = new Scene(creeazaInterfata(), 1440, 920);
        scena.getStylesheets().add(MainController.class.getResource(FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setTitle("DigiSkills – evidența competențelor digitale");
        afiseazaPanou();
    }

    public Utilizator getUtilizatorCurent() {
        return utilizatorCurent;
    }

    private void deconectare() {
        if (!Mesaje.confirma("Deconectare", "Sigur doriți să vă deconectați?")) {
            return;
        }
        new LoginController(fereastra, serviciiGazda).afiseaza();
    }

    public HostServices getServiciiGazda() {
        return serviciiGazda;
    }

    public Parent creeazaInterfata() {
        VBox meniu = new VBox(6);
        meniu.getStyleClass().add("meniu-lateral");

        HBox logo = new HBox(Iconite.logo(180));
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.getStyleClass().add("logo");
        meniu.getChildren().add(logo);

        String[] titluri = {"Panou principal", "Elevi", "Evaluări", "Competențe", "Progres",
                "Import / Export", "Ajutor", "Despre aplicație"};
        String[] forme = {Iconite.ACASA, Iconite.ELEVI, Iconite.EVALUARI, Iconite.STRATURI, Iconite.GRAFIC,
                Iconite.SCHIMB, Iconite.AJUTOR, Iconite.INFO};
        for (int i = 0; i < titluri.length; i++) {
            Button buton = new Button(titluri[i], Iconite.icon(forme[i], 16, null));
            if (i == 1) {
                buton.setGraphic(iconElevi);
            }
            buton.getStyleClass().add("buton-meniu");
            buton.setMaxWidth(Double.MAX_VALUE);
            buton.setAlignment(Pos.CENTER_LEFT);
            buton.setGraphicTextGap(12);
            int index = i;
            buton.setOnAction(eveniment -> navigheaza(index));
            butoaneMeniu.add(buton);
            meniu.getChildren().add(buton);
        }

        Region spatiuMeniu = new Region();
        VBox.setVgrow(spatiuMeniu, Priority.ALWAYS);
        ImageView iconDeconectare = Iconite.imagine(Iconite.FISIER_IESIRE, 17);
        iconDeconectare.setOpacity(0.6);
        Button butonDeconectare = new Button("Deconectare", iconDeconectare);
        butonDeconectare.getStyleClass().add("buton-meniu");
        butonDeconectare.setMaxWidth(Double.MAX_VALUE);
        butonDeconectare.setAlignment(Pos.CENTER_LEFT);
        butonDeconectare.setGraphicTextGap(12);
        butonDeconectare.setOnAction(eveniment -> deconectare());
        cont.setAlignment(Pos.CENTER_LEFT);
        cont.getStyleClass().add("cont-utilizator");
        cont.setOnMouseClicked(eveniment -> new ContController(this).deschide());
        actualizeazaCont();

        meniu.getChildren().addAll(spatiuMeniu, cont, butonDeconectare);

        zonaContinut.setFitToWidth(true);
        zonaContinut.getStyleClass().add("zona-continut");

        Region umbra = new Region();
        umbra.getStyleClass().add("umbra-aplicatie");
        StackPane fundal = new StackPane(umbra, zonaContinut);
        fundal.setBackground(Iconite.fundal(true));

        radacina.setLeft(meniu);
        radacina.setCenter(fundal);
        return radacina;
    }

    private void navigheaza(int index) {
        if (index == 0) {
            afiseazaPanou();
        } else if (index == 1) {
            afiseazaElevi("");
        } else if (index == 2) {
            afiseazaEvaluari();
        } else if (index == 3) {
            afiseazaCompetente();
        } else if (index == 4) {
            afiseazaProgres(null);
        } else if (index == 5) {
            afiseazaImportExport();
        } else if (index == 6) {
            afiseazaAjutor();
        } else if (index == 7) {
            new DespreController(this).deschide();
        }
    }

    public void actualizeazaCont() {
        Label numeUtilizator = new Label(utilizatorCurent.getNumeComplet());
        numeUtilizator.getStyleClass().add("nume-utilizator");
        Label contUtilizator = new Label(utilizatorCurent.getNumeUtilizator());
        contUtilizator.getStyleClass().add("text-ajutor");
        VBox texte = new VBox(2, numeUtilizator, contUtilizator);
        HBox.setHgrow(texte, Priority.ALWAYS);
        cont.getChildren().setAll(ContController.avatar(utilizatorCurent.getPoza(), 36), texte,
                Iconite.icon(Iconite.EDITEAZA, 14, null));
        if (paginaActiva == 0 && zonaContinut.getContent() != null) {
            afiseazaPanou();
        }
    }

    private void seteazaPagina(Node pagina, int indexActiv, String numePagina) {
        paginaActiva = indexActiv;
        zonaContinut.setContent(pagina);
        zonaContinut.setVvalue(0);
        for (int i = 0; i < butoaneMeniu.size(); i++) {
            butoaneMeniu.get(i).getStyleClass().remove("activ");
        }
        butoaneMeniu.get(indexActiv).getStyleClass().add("activ");
        if (indexActiv == 1) {
            iconElevi.setEffect(new ColorAdjust(0, 0, 1, 0));
            iconElevi.setOpacity(1);
        } else {
            iconElevi.setEffect(null);
            iconElevi.setOpacity(0.6);
        }
    }

    public void afiseazaPanou() {
        seteazaPagina(new PanouPrincipalController(this).creeaza(), 0, "Panou principal");
    }

    public void afiseazaElevi(String textCautare) {
        seteazaPagina(new EleviController(this, textCautare).creeaza(), 1, "Elevi");
    }

    public void afiseazaFormularElev(Elev elev) {
        new FormularElevController(this, elev).deschide();
    }

    public void afiseazaEvaluari() {
        seteazaPagina(new EvaluariController(this).creeaza(), 2, "Evaluări");
    }

    public void afiseazaCompetente() {
        seteazaPagina(new CompetenteController().creeaza(), 3, "Competențe");
    }

    public void afiseazaProgres(Elev elev) {
        seteazaPagina(new ProgresController(elev).creeaza(), 4, "Progres");
    }

    public void afiseazaImportExport() {
        seteazaPagina(new ImportExportController().creeaza(), 5, "Import / Export");
    }

    public void afiseazaAjutor() {
        seteazaPagina(new AjutorController(this).creeaza(), 6, "Ajutor");
    }
}
