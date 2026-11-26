package com.studiulindividualnr3.controller;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;

public class AjutorController {
    public static final String LINK_JAVAFX = "https://openjfx.io/javadoc/21/";
    public static final String LINK_MYSQL = "https://dev.mysql.com/doc/";
    public static final String LINK_JSON = "https://github.com/stleary/JSON-java";
    public static final String LINK_DIGCOMP = "https://joint-research-centre.ec.europa.eu/digcomp_en";
    public static final String LINK_DEPOZIT = "https://github.com/";

    private final MainController principal;

    public AjutorController(MainController principal) {
        this.principal = principal;
    }

    public Node creeaza() {
        VBox pagina = new VBox(24);
        pagina.getStyleClass().add("pagina");
        pagina.getChildren().add(Componente.antet("Ajutor", "Răspunsuri rapide și ghidul complet al aplicației."));

        Label titluGhid = new Label("Ghidul utilizatorului");
        titluGhid.getStyleClass().add("titlu-card");
        Label textGhid = new Label("Instalare, fiecare secțiune pas cu pas, formatul fișierelor de import și exemple.");
        textGhid.getStyleClass().add("subtitlu-card");
        textGhid.setWrapText(true);
        VBox texteGhid = new VBox(4, titluGhid, textGhid);
        HBox.setHgrow(texteGhid, Priority.ALWAYS);
        Button butonGhid = new Button("Deschide ghidul");
        butonGhid.getStyleClass().add("buton-principal-mic");
        butonGhid.setMinWidth(Region.USE_PREF_SIZE);
        butonGhid.setOnAction(eveniment -> deschideGhid());
        HBox bannerGhid = new HBox(20, texteGhid, butonGhid);
        bannerGhid.setAlignment(Pos.CENTER_LEFT);
        bannerGhid.getStyleClass().addAll("card", "banner-ghid");
        pagina.getChildren().add(bannerGhid);

        String[][] probleme = {
                {"Apare „Nu se poate conecta la serverul MySQL”. Ce fac?",
                        "Porniți MySQL din XAMPP (Manage Servers → MySQL Database → Start), apoi încercați din nou."},
                {"Cum adaug mai multe note deodată?",
                        "În Import / Export alegeți „Note din fișier” și un fișier JSON. Un exemplu este samples/note_import_corect.json."},
                {"Cum se calculează nota curentă a unui elev?",
                        "Pentru fiecare competență contează cea mai recentă notă. Nota medie din Progres este media acestor note."},
                {"Pot pune două note aceeași zi la aceeași competență?",
                        "Nu. Modificați nota existentă cu iconița creion din Evaluări."},
                {"De ce nu pot șterge un elev?",
                        "Elevul are note înregistrate. Ștergeți-le mai întâi din Evaluări, apoi ștergeți elevul."},
                {"De ce nu pot șterge o competență sau un capitol?",
                        "O competență cu note sau un capitol care mai conține competențe nu pot fi șterse. Ștergerea se face din fereastra de editare."},
                {"Cum îmi schimb parola sau fotografia?",
                        "Apăsați pe contul din partea de jos a meniului lateral și completați câmpurile din fereastra „Contul meu”."}
        };
        VBox cardProbleme = Componente.card("Întrebări frecvente", null);
        for (int i = 0; i < probleme.length; i++) {
            Label intrebare = new Label(probleme[i][0]);
            intrebare.getStyleClass().add("text-elev");
            Label raspuns = new Label(probleme[i][1]);
            raspuns.getStyleClass().add("subtitlu-card");
            raspuns.setWrapText(true);
            ImageView iconIntrebare = Iconite.imagine(Iconite.FISIER_INTREBARE, 18);
            iconIntrebare.setOpacity(0.55);
            HBox randIntrebare = new HBox(10, iconIntrebare, new VBox(4, intrebare, raspuns));
            randIntrebare.setAlignment(Pos.TOP_LEFT);
            cardProbleme.getChildren().add(randIntrebare);
            if (i < probleme.length - 1) {
                cardProbleme.getChildren().add(new Separator());
            }
        }
        HBox.setHgrow(cardProbleme, Priority.ALWAYS);

        VBox cardLegaturi = Componente.card("Legături utile", null);
        cardLegaturi.getChildren().addAll(
                legaturaExterna("Documentația JavaFX 21", LINK_JAVAFX),
                legaturaExterna("Documentația MySQL", LINK_MYSQL),
                legaturaExterna("Biblioteca org.json", LINK_JSON),
                legaturaExterna("Cadrul european al competențelor digitale", LINK_DIGCOMP),
                legaturaExterna("Depozitul Git al proiectului", LINK_DEPOZIT));
        cardLegaturi.setPrefWidth(320);
        cardLegaturi.setMinWidth(320);

        HBox rand = new HBox(18, cardProbleme, cardLegaturi);
        rand.setAlignment(Pos.TOP_LEFT);
        pagina.getChildren().add(rand);
        return pagina;
    }

    private Hyperlink legaturaExterna(String text, String adresa) {
        ImageView iconDocument = Iconite.imagine(Iconite.FISIER_DOCUMENT, 16);
        iconDocument.setOpacity(0.55);
        Hyperlink legatura = new Hyperlink(text, iconDocument);
        legatura.setGraphicTextGap(10);
        legatura.setWrapText(true);
        legatura.getStyleClass().add("legatura-simpla");
        legatura.setOnAction(eveniment -> {
            principal.getServiciiGazda().showDocument(adresa);
        });
        return legatura;
    }

    private void deschideGhid() {
        File ghid = new File("docs/ghid_utilizator.html");
        if (!ghid.exists()) {
            Mesaje.eroare("Ghid indisponibil", "Fișierul " + ghid.getAbsolutePath() + " nu a fost găsit.");
            return;
        }
        principal.getServiciiGazda().showDocument(ghid.toURI().toString());
    }
}
