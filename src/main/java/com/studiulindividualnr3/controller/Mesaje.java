package com.studiulindividualnr3.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class Mesaje {

    public static void info(String titlu, String text) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titlu);
        alerta.setHeaderText(titlu);
        alerta.setContentText(text);
        alerta.showAndWait();
    }

    public static void eroare(String titlu, String text) {
        System.out.println("EROARE: " + titlu + " - " + text);
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titlu);
        alerta.setHeaderText(titlu);
        alerta.setContentText(text);
        alerta.showAndWait();
    }

    public static boolean confirma(String titlu, String text) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titlu);
        alerta.setHeaderText(titlu);
        alerta.setContentText(text);
        Optional<ButtonType> raspuns = alerta.showAndWait();
        return raspuns.isPresent() && raspuns.get() == ButtonType.OK;
    }
}
