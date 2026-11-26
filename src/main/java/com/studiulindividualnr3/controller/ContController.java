package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.UtilizatorDAO;
import com.studiulindividualnr3.model.Utilizator;
import com.studiulindividualnr3.service.AutentificareService;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class ContController {
    private static final long MARIME_MAXIMA_FISIER = 10 * 1024 * 1024;
    private static final int LATURA_POZA = 256;

    private final MainController principal;
    private final Utilizator utilizator;
    private final Stage fereastra = new Stage();
    private final StackPane zonaPoza = new StackPane();
    private final Button butonEliminaPoza = new Button("Elimină", Iconite.icon(Iconite.STERGE, 16, null));
    private final TextField campNume = new TextField();
    private final PasswordField campParolaCurenta = new PasswordField();
    private final PasswordField campParolaNoua = new PasswordField();
    private final PasswordField campConfirmare = new PasswordField();
    private final Label mesaj = new Label();
    private byte[] pozaNoua;
    private boolean pozaModificata = false;

    public ContController(MainController principal) {
        this.principal = principal;
        this.utilizator = principal.getUtilizatorCurent();
        this.pozaNoua = utilizator.getPoza();
    }

    public static Node avatar(byte[] poza, double marime) {
        if (poza == null) {
            StackPane avatar = new StackPane(Iconite.icon(Iconite.PERSOANA, marime / 2, null));
            avatar.getStyleClass().add("avatar");
            avatar.setMinSize(marime, marime);
            avatar.setPrefSize(marime, marime);
            avatar.setMaxSize(marime, marime);
            return avatar;
        }
        ImageView imagine = new ImageView(new Image(new ByteArrayInputStream(poza)));
        imagine.setFitWidth(marime);
        imagine.setFitHeight(marime);
        imagine.setSmooth(true);
        imagine.setClip(new Circle(marime / 2, marime / 2, marime / 2));
        return imagine;
    }

    public void deschide() {
        fereastra.initModality(Modality.APPLICATION_MODAL);
        fereastra.setTitle("Contul meu");
        fereastra.getIcons().add(Iconite.imagineLogo());

        Label titlu = new Label("Contul meu");
        titlu.getStyleClass().add("titlu-pagina");
        Label subtitlu = new Label("Modificați fotografia, numele afișat și parola contului.");
        subtitlu.getStyleClass().add("subtitlu-card");

        Button butonAlegePoza = new Button("Alege fotografia", Iconite.icon(Iconite.INCARCA, 16, null));
        butonAlegePoza.getStyleClass().add("buton-secundar");
        butonAlegePoza.setOnAction(eveniment -> alegePoza());
        butonEliminaPoza.getStyleClass().addAll("buton-secundar", "buton-sterge");
        butonEliminaPoza.setOnAction(eveniment -> {
            pozaNoua = null;
            pozaModificata = true;
            afiseazaPoza();
        });
        Label ajutorPoza = new Label("PNG, JPG, GIF sau BMP, maxim 10 MB.");
        ajutorPoza.getStyleClass().add("text-ajutor");
        ajutorPoza.setWrapText(true);
        Label etichetaUtilizator = new Label("Utilizator: " + utilizator.getNumeUtilizator());
        etichetaUtilizator.getStyleClass().add("text-elev");
        VBox detaliiPoza = new VBox(8, etichetaUtilizator, new HBox(8, butonAlegePoza, butonEliminaPoza), ajutorPoza);
        HBox.setHgrow(detaliiPoza, Priority.ALWAYS);
        HBox randPoza = new HBox(20, zonaPoza, detaliiPoza);
        randPoza.setAlignment(Pos.CENTER_LEFT);
        afiseazaPoza();

        campNume.setText(utilizator.getNumeComplet());
        campNume.getStyleClass().add("camp");
        VBox cardDate = Componente.card("Date personale", null);
        cardDate.getChildren().addAll(Componente.etichetaObligatorie("Nume afișat"), campNume);

        campParolaCurenta.setPromptText("Parola curentă");
        campParolaNoua.setPromptText("Cel puțin 6 caractere");
        campConfirmare.setPromptText("Repetați parola nouă");
        campParolaCurenta.getStyleClass().add("camp");
        campParolaNoua.getStyleClass().add("camp");
        campConfirmare.getStyleClass().add("camp");
        VBox cardParola = Componente.card("Schimbă parola", "Completați doar dacă doriți să schimbați parola.");
        cardParola.getChildren().addAll(
                Componente.etichetaCamp("Parola curentă"), campParolaCurenta,
                Componente.etichetaCamp("Parola nouă"), campParolaNoua,
                Componente.etichetaCamp("Confirmă parola nouă"), campConfirmare);

        mesaj.setWrapText(true);

        Button butonAnuleaza = new Button("Anulează");
        butonAnuleaza.getStyleClass().add("buton-secundar");
        butonAnuleaza.setOnAction(eveniment -> fereastra.close());
        Button butonSalveaza = new Button("Salvează modificările");
        butonSalveaza.getStyleClass().add("buton-principal");
        butonSalveaza.setDefaultButton(true);
        butonSalveaza.setOnAction(eveniment -> salveaza());
        HBox butoane = new HBox(12, Componente.spatiu(), butonAnuleaza, butonSalveaza);
        butoane.setAlignment(Pos.CENTER_RIGHT);

        VBox continut = new VBox(16, new VBox(4, titlu, subtitlu), randPoza, cardDate, cardParola, mesaj, butoane);
        continut.getStyleClass().add("fereastra-despre");

        continut.setPrefWidth(560);
        Scene scena = new Scene(continut);
        scena.getStylesheets().add(ContController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }

    private void afiseazaPoza() {
        zonaPoza.getChildren().setAll(avatar(pozaNoua, 96));
        butonEliminaPoza.setDisable(pozaNoua == null);
    }

    private void alegePoza() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Alegeți fotografia contului");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imagini (PNG, JPG, GIF, BMP)", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File fisier = selector.showOpenDialog(fereastra);
        if (fisier == null) {
            return;
        }
        if (fisier.length() > MARIME_MAXIMA_FISIER) {
            Componente.mesaj(mesaj, "Fișierul este prea mare. Alegeți o imagine de cel mult 10 MB.", false);
            return;
        }
        byte[] poza = pregatestePoza(fisier);
        if (poza == null) {
            Componente.mesaj(mesaj, "Fișierul ales nu este o imagine validă.", false);
            return;
        }
        pozaNoua = poza;
        pozaModificata = true;
        afiseazaPoza();
        mesaj.setText("");
    }

    private byte[] pregatestePoza(File fisier) {
        String adresa = fisier.toURI().toString();
        Image originala = new Image(adresa);
        if (originala.isError() || originala.getWidth() == 0) {
            return null;
        }
        double scara = LATURA_POZA / Math.min(originala.getWidth(), originala.getHeight());
        if (scara > 1) {
            scara = 1;
        }
        Image redusa = new Image(adresa, Math.round(originala.getWidth() * scara),
                Math.round(originala.getHeight() * scara), false, true);
        int latime = (int) redusa.getWidth();
        int inaltime = (int) redusa.getHeight();
        int latura = Math.min(latime, inaltime);
        int startX = (latime - latura) / 2;
        int startY = (inaltime - latura) / 2;

        PixelReader cititor = redusa.getPixelReader();
        BufferedImage decupata = new BufferedImage(latura, latura, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < latura; y++) {
            for (int x = 0; x < latura; x++) {
                decupata.setRGB(x, y, cititor.getArgb(startX + x, startY + y));
            }
        }
        try {
            ByteArrayOutputStream iesire = new ByteArrayOutputStream();
            ImageIO.write(decupata, "png", iesire);
            return iesire.toByteArray();
        } catch (IOException exceptie) {
            System.out.println("Imaginea nu a putut fi procesată: " + exceptie.getMessage());
            return null;
        }
    }

    private void salveaza() {
        String nume = campNume.getText().trim();
        String parolaCurenta = campParolaCurenta.getText();
        String parolaNoua = campParolaNoua.getText();
        String confirmare = campConfirmare.getText();
        boolean schimbaParola = !parolaCurenta.isEmpty() || !parolaNoua.isEmpty() || !confirmare.isEmpty();

        String erori = AutentificareService.valideazaNumeComplet(nume);
        if (schimbaParola) {
            erori += AutentificareService.valideazaParolaNoua(parolaCurenta, parolaNoua, confirmare);
        }
        if (!erori.isEmpty()) {
            Componente.mesaj(mesaj, erori.trim(), false);
            return;
        }

        try {
            if (schimbaParola && !UtilizatorDAO.verificaParola(utilizator.getId(),
                    AutentificareService.calculeazaHash(parolaCurenta))) {
                Componente.mesaj(mesaj, "Parola curentă este incorectă.", false);
                campParolaCurenta.clear();
                return;
            }
            UtilizatorDAO.modificaNume(utilizator.getId(), nume);
            if (pozaModificata) {
                UtilizatorDAO.modificaPoza(utilizator.getId(), pozaNoua);
            }
            if (schimbaParola) {
                UtilizatorDAO.modificaParola(utilizator.getId(), parolaNoua);
            }
        } catch (SQLException exceptie) {
            System.out.println("Eroare MySQL: " + exceptie.getMessage());
            Componente.mesaj(mesaj, "Modificările nu au putut fi salvate: " + exceptie.getMessage(), false);
            return;
        }

        utilizator.setNumeComplet(nume);
        utilizator.setPoza(pozaNoua);
        fereastra.close();
        principal.actualizeazaCont();
        Mesaje.info("Cont actualizat", "Modificările contului au fost salvate.");
    }
}
