package com.studiulindividualnr3.controller;

import com.studiulindividualnr3.dao.BazaDeDate;
import com.studiulindividualnr3.dao.UtilizatorDAO;
import com.studiulindividualnr3.model.Utilizator;
import com.studiulindividualnr3.service.AutentificareService;
import javafx.application.HostServices;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LoginController {
    private final Stage fereastra;
    private final HostServices serviciiGazda;
    private final TextField campUtilizator = new TextField();
    private final PasswordField campParola = new PasswordField();
    private final Label mesaj = new Label();
    private final VBox card = new VBox(10);
    private final TextField campNume = new TextField();
    private final TextField campUtilizatorNou = new TextField();
    private final PasswordField campParolaNoua = new PasswordField();
    private final PasswordField campConfirmare = new PasswordField();
    private final Label mesajCont = new Label();

    public LoginController(Stage fereastra, HostServices serviciiGazda) {
        this.fereastra = fereastra;
        this.serviciiGazda = serviciiGazda;
    }

    public void afiseaza() {
        Scene scena = new Scene(creeazaInterfata(), 1440, 920);
        scena.getStylesheets().add(LoginController.class.getResource(MainController.FISIER_STIL).toExternalForm());
        fereastra.setScene(scena);
    }

    private Parent creeazaInterfata() {
        campUtilizator.setPromptText("Nume de utilizator");
        campUtilizator.getStyleClass().add("camp");
        campParola.setPromptText("Parola");
        campParola.getStyleClass().add("camp");
        campUtilizator.setOnAction(eveniment -> campParola.requestFocus());
        campParola.setOnAction(eveniment -> conectare());
        mesaj.setWrapText(true);
        mesaj.setMaxWidth(Double.MAX_VALUE);

        campNume.setPromptText("Numele afișat în aplicație");
        campNume.getStyleClass().add("camp");
        campUtilizatorNou.setPromptText("Numele cu care vă veți conecta");
        campUtilizatorNou.getStyleClass().add("camp");
        campParolaNoua.setPromptText("Cel puțin 6 caractere");
        campParolaNoua.getStyleClass().add("camp");
        campConfirmare.setPromptText("Repetați parola");
        campConfirmare.getStyleClass().add("camp");
        campNume.setOnAction(eveniment -> campUtilizatorNou.requestFocus());
        campUtilizatorNou.setOnAction(eveniment -> campParolaNoua.requestFocus());
        campParolaNoua.setOnAction(eveniment -> campConfirmare.requestFocus());
        campConfirmare.setOnAction(eveniment -> creeazaCont());
        mesajCont.setWrapText(true);
        mesajCont.setMaxWidth(Double.MAX_VALUE);

        card.getStyleClass().addAll("card", "card-login");
        card.setMaxWidth(480);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        arataConectare();

        Region umbra = new Region();
        umbra.getStyleClass().add("umbra-login");

        StackPane fundal = new StackPane(umbra, card);
        fundal.getStyleClass().add("fundal-login");
        fundal.setBackground(Iconite.fundal(false));
        return new StackPane(fundal);
    }

    private void arataConectare() {
        HBox logo = new HBox(Iconite.logo(330));
        logo.setAlignment(Pos.CENTER);
        Label titlu = new Label("Autentificare");
        titlu.getStyleClass().add("titlu-pagina");
        Label subtitlu = new Label("Conectați-vă pentru a gestiona competențele digitale ale elevilor.");
        subtitlu.getStyleClass().add("subtitlu-card");
        subtitlu.setWrapText(true);

        Button butonConectare = new Button("Conectare");
        butonConectare.getStyleClass().add("buton-principal");
        butonConectare.setMaxWidth(Double.MAX_VALUE);
        butonConectare.setOnAction(eveniment -> conectare());

        card.getChildren().setAll(logo, titlu, subtitlu, new Label(" "),
                Componente.etichetaObligatorie("Utilizator"), campUtilizator,
                Componente.etichetaObligatorie("Parolă"), campParola,
                mesaj, butonConectare,
                randLegatura("Nu aveți cont?", "Creați un cont", () -> arataInregistrare()));
        fereastra.setTitle("DigiSkills – autentificare");
        campUtilizator.requestFocus();
    }

    private void arataInregistrare() {
        HBox logo = new HBox(Iconite.logo(330));
        logo.setAlignment(Pos.CENTER);
        Label titlu = new Label("Cont nou");
        titlu.getStyleClass().add("titlu-pagina");
        Label subtitlu = new Label("Creați un cont de profesor pentru a evalua elevii.");
        subtitlu.getStyleClass().add("subtitlu-card");
        subtitlu.setWrapText(true);

        VBox campParolaBox = new VBox(8, Componente.etichetaObligatorie("Parolă"), campParolaNoua);
        VBox campConfirmareBox = new VBox(8, Componente.etichetaObligatorie("Confirmă parola"), campConfirmare);
        HBox.setHgrow(campParolaBox, Priority.ALWAYS);
        HBox.setHgrow(campConfirmareBox, Priority.ALWAYS);

        Button butonCreeaza = new Button("Creează contul");
        butonCreeaza.getStyleClass().add("buton-principal");
        butonCreeaza.setMaxWidth(Double.MAX_VALUE);
        butonCreeaza.setOnAction(eveniment -> creeazaCont());

        mesajCont.setText("");
        card.getChildren().setAll(logo, titlu, subtitlu, new Label(" "),
                Componente.etichetaObligatorie("Nume complet"), campNume,
                Componente.etichetaObligatorie("Nume de utilizator"), campUtilizatorNou,
                new HBox(16, campParolaBox, campConfirmareBox),
                mesajCont, butonCreeaza,
                randLegatura("Aveți deja cont?", "Conectați-vă", () -> arataConectare()));
        fereastra.setTitle("DigiSkills – cont nou");
        campNume.requestFocus();
    }

    private HBox randLegatura(String intrebare, String textLegatura, Runnable actiune) {
        Label etichetaIntrebare = new Label(intrebare);
        etichetaIntrebare.getStyleClass().add("subtitlu-card");
        Hyperlink legatura = new Hyperlink(textLegatura);
        legatura.getStyleClass().add("legatura-simpla");
        legatura.setOnAction(eveniment -> actiune.run());
        HBox rand = new HBox(4, etichetaIntrebare, legatura);
        rand.setAlignment(Pos.CENTER);
        return rand;
    }

    private void conectare() {
        String numeUtilizator = campUtilizator.getText();
        String parola = campParola.getText();
        String erori = AutentificareService.valideaza(numeUtilizator, parola);
        if (!erori.isEmpty()) {
            Componente.mesaj(mesaj, erori, false);
            return;
        }
        try {
            BazaDeDate.initializeaza();
            Utilizator utilizator = AutentificareService.autentifica(numeUtilizator, parola);
            if (utilizator == null) {
                Componente.mesaj(mesaj, "Utilizator sau parolă incorectă.", false);
                campParola.clear();
                return;
            }
            MainController principal = new MainController(fereastra, serviciiGazda, utilizator);
            principal.afiseaza();
            Incarcare.porneste(fereastra.getScene());
        } catch (SQLException exceptie) {
            afiseazaEroareMysql(exceptie);
        }
    }

    private void creeazaCont() {
        String numeComplet = campNume.getText().trim();
        String numeUtilizator = campUtilizatorNou.getText().trim();
        String erori = AutentificareService.valideazaContNou(numeComplet, numeUtilizator,
                campParolaNoua.getText(), campConfirmare.getText());
        if (!erori.isEmpty()) {
            Componente.mesaj(mesajCont, erori.trim(), false);
            return;
        }
        try {
            BazaDeDate.initializeaza();
            if (UtilizatorDAO.exista(numeUtilizator)) {
                Componente.mesaj(mesajCont, "Numele de utilizator „" + numeUtilizator + "” este deja folosit.", false);
                return;
            }
            UtilizatorDAO.adauga(numeUtilizator, campParolaNoua.getText(), numeComplet);
            campNume.clear();
            campUtilizatorNou.clear();
            campParolaNoua.clear();
            campConfirmare.clear();
            campUtilizator.setText(numeUtilizator);
            campParola.clear();
            arataConectare();
            campParola.requestFocus();
            Componente.mesaj(mesaj, "Contul a fost creat. Introduceți parola pentru a vă conecta.", true);
        } catch (SQLException exceptie) {
            System.out.println("Eroare MySQL: " + exceptie.getMessage());
            Componente.mesaj(mesajCont, "Contul nu a putut fi creat. Verificați dacă MySQL este pornit.", false);
        }
    }

    private void afiseazaEroareMysql(SQLException exceptie) {
        System.out.println("Eroare MySQL: " + exceptie.getMessage());
        String stare = exceptie.getSQLState();
        if (stare != null && stare.startsWith("08")) {
            Componente.mesaj(mesaj, "Nu se poate conecta la serverul MySQL. Porniți MySQL (de ex. din XAMPP) și încercați din nou.", false);
        } else if (stare != null && stare.startsWith("28")) {
            Componente.mesaj(mesaj, "MySQL a refuzat accesul. Verificați utilizatorul și parola MySQL din clasa BazaDeDate.", false);
        } else {
            Componente.mesaj(mesaj, "Eroare bază de date: " + exceptie.getMessage(), false);
        }
    }
}
