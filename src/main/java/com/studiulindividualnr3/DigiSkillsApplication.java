package com.studiulindividualnr3;

import com.studiulindividualnr3.controller.Iconite;
import com.studiulindividualnr3.controller.Incarcare;
import com.studiulindividualnr3.controller.LoginController;
import com.studiulindividualnr3.dao.BazaDeDate;
import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.SQLException;

public class DigiSkillsApplication extends Application {

    @Override
    public void start(Stage fereastra) {
        try {
            BazaDeDate.initializeaza();
        } catch (SQLException exceptie) {
            System.out.println("Baza de date MySQL nu este disponibilă: " + exceptie.getMessage());
        }

        fereastra.setResizable(false);
        fereastra.getIcons().add(Iconite.imagineLogo());
        new LoginController(fereastra, getHostServices()).afiseaza();
        Incarcare.porneste(fereastra.getScene());
        fereastra.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
