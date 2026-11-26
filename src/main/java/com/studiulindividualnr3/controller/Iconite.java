package com.studiulindividualnr3.controller;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

import java.util.HashMap;
import java.util.Map;

public class Iconite {
    public static final String ACASA = "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z";
    public static final String ELEVI = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";
    public static final String EVALUARI = "M19 3h-4.18C14.4 1.84 13.3 1 12 1c-1.3 0-2.4.84-2.82 2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm2 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z";
    public static final String STRATURI = "M11.99 18.54l-7.37-5.73L3 14.07l9 7 9-7-1.63-1.27-7.38 5.74zM12 16l7.36-5.73L21 9l-9-7-9 7 1.63 1.27L12 16z";
    public static final String GRAFIC = "M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z";
    public static final String SCHIMB = "M6.99 11L3 15l3.99 4v-3H14v-2H6.99v-3zM21 9l-3.99-4v3H10v2h7.01v3L21 9z";
    public static final String AJUTOR = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 17h-2v-2h2v2zm2.07-7.75l-.9.92C13.45 12.9 13 13.5 13 15h-2v-.5c0-1.1.45-2.1 1.17-2.83l1.24-1.26c.37-.36.59-.86.59-1.41 0-1.1-.9-2-2-2s-2 .9-2 2H8c0-2.21 1.79-4 4-4s4 1.79 4 4c0 .88-.36 1.68-.93 2.25z";
    public static final String INFO = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z";
    public static final String CAUTARE = "M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";
    public static final String CLOPOTEL = "M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z";
    public static final String PERSOANA = "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z";
    public static final String PERSOANA_CONTUR = "M12 5.9c1.16 0 2.1.94 2.1 2.1s-.94 2.1-2.1 2.1S9.9 9.16 9.9 8s.94-2.1 2.1-2.1m0 9c2.97 0 6.1 1.46 6.1 2.1v1.1H5.9V17c0-.64 3.13-2.1 6.1-2.1M12 4C9.79 4 8 5.79 8 8s1.79 4 4 4 4-1.79 4-4-1.79-4-4-4zm0 9c-2.67 0-8 1.34-8 4v3h16v-3c0-2.66-5.33-4-8-4z";
    public static final String ADAUGA = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z";
    public static final String EDITEAZA = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    public static final String STERGE = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";
    public static final String RESETARE = "M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z";
    public static final String BIFA = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z";
    public static final String SAGEATA = "M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z";
    public static final String DOCUMENT = "M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
    public static final String DESCARCA = "M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z";
    public static final String IESIRE = "M10.09 15.59L11.5 17l5-5-5-5-1.41 1.41L12.67 11H3v2h9.67l-2.58 2.59zM19 3H5c-1.11 0-2 .9-2 2v4h2V5h14v14H5v-4H3v4c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z";
    public static final String INCARCA = "M9 16h6v-6h4l-7-7-7 7h4zm-4 2h14v2H5z";

    public static final String FISIER_LOGO = "/com/studiulindividualnr3/Logo2.png";

    public static final String FISIER_FUNDAL = "/com/studiulindividualnr3/pexels-ivan-s-5676744.jpg";
    private static final double RAZA_ESTOMPARE = 24;
    private static final BackgroundSize MARIME_ACOPERIRE = new BackgroundSize(100, 100, true, true, false, true);
    private static Background fundalEstompat;
    private static Background fundalClar;

    public static Background fundal(boolean estompat) {
        if (estompat && fundalEstompat != null) {
            return fundalEstompat;
        }
        if (!estompat && fundalClar != null) {
            return fundalClar;
        }
        Image imagine = new Image(Iconite.class.getResource(FISIER_FUNDAL).toExternalForm(), 1920, 0, true, true);
        if (estompat) {
            ImageView vizualizare = new ImageView(imagine);
            vizualizare.setEffect(new GaussianBlur(RAZA_ESTOMPARE));
            SnapshotParameters parametri = new SnapshotParameters();
            parametri.setViewport(new Rectangle2D(RAZA_ESTOMPARE, RAZA_ESTOMPARE,
                    imagine.getWidth() - 2 * RAZA_ESTOMPARE, imagine.getHeight() - 2 * RAZA_ESTOMPARE));
            WritableImage imagineEstompata = vizualizare.snapshot(parametri, null);
            fundalEstompat = new Background(new BackgroundImage(imagineEstompata, BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, MARIME_ACOPERIRE));
            return fundalEstompat;
        }
        fundalClar = new Background(new BackgroundImage(imagine, BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, MARIME_ACOPERIRE));
        return fundalClar;
    }

    public static final String FISIER_EDITEAZA = "/com/studiulindividualnr3/pencil.png";
    public static final String FISIER_STERGE = "/com/studiulindividualnr3/trash-bin.png";
    public static final String FISIER_PROFIL = "/com/studiulindividualnr3/user.png";
    public static final String FISIER_GRUP = "/com/studiulindividualnr3/group.png";
    public static final String FISIER_ADAUGA_ELEV = "/com/studiulindividualnr3/user-2.png";
    public static final String FISIER_ADAUGA = "/com/studiulindividualnr3/add.png";
    public static final String FISIER_INTREBARE = "/com/studiulindividualnr3/question.png";
    public static final String FISIER_IESIRE = "/com/studiulindividualnr3/logout.png";
    public static final String FISIER_SEMN_INTREBARE = "/com/studiulindividualnr3/question-sign.png";
    public static final String FISIER_DOCUMENT = "/com/studiulindividualnr3/file.png";
    private static final Map<String, Image> imaginiIncarcate = new HashMap<>();

    public static ImageView imagine(String fisier, double marime) {
        Image imagineIcon = imaginiIncarcate.get(fisier);
        if (imagineIcon == null) {
            imagineIcon = new Image(Iconite.class.getResource(fisier).toExternalForm(), 64, 64, true, true);
            imaginiIncarcate.put(fisier, imagineIcon);
        }
        ImageView vizualizare = new ImageView(imagineIcon);
        vizualizare.setFitWidth(marime);
        vizualizare.setFitHeight(marime);
        vizualizare.setPreserveRatio(true);
        vizualizare.setSmooth(true);
        return vizualizare;
    }

    public static Image imagineLogo() {
        return new Image(Iconite.class.getResource(FISIER_LOGO).toExternalForm());
    }

    public static ImageView logo(double latime) {
        Image imagine = new Image(Iconite.class.getResource(FISIER_LOGO).toExternalForm(), latime * 2, 0, true, true);
        ImageView vizualizare = new ImageView(imagine);
        vizualizare.setFitWidth(latime);
        vizualizare.setPreserveRatio(true);
        vizualizare.setSmooth(true);
        return vizualizare;
    }

    public static Region icon(String forma, double marime, String culoare) {
        SVGPath desen = new SVGPath();
        desen.setContent(forma);
        desen.getStyleClass().add("icon");
        if (culoare != null) {
            desen.setStyle("-fx-fill: " + culoare + ";");
        }
        double latura = Math.max(desen.getLayoutBounds().getWidth(), desen.getLayoutBounds().getHeight());
        desen.setScaleX(marime / latura);
        desen.setScaleY(marime / latura);
        StackPane icon = new StackPane(new Group(desen));
        icon.setMinSize(marime, marime);
        icon.setPrefSize(marime, marime);
        icon.setMaxSize(marime, marime);
        return icon;
    }
}
