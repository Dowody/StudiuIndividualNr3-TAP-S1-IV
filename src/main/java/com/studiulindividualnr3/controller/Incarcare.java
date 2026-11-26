package com.studiulindividualnr3.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class Incarcare {

    public static void porneste(Scene scena) {
        Parent continut = scena.getRoot();

        ImageView logo = Iconite.logo(420);
        logo.setOpacity(0);
        logo.setScaleX(0.8);
        logo.setScaleY(0.8);
        StackPane ecranIncarcare = new StackPane(logo);
        ecranIncarcare.setStyle("-fx-background-color: #ffffff;");

        StackPane radacina = new StackPane(continut, ecranIncarcare);
        scena.setRoot(radacina);

        ScaleTransition marire = new ScaleTransition(Duration.millis(2000), logo);
        marire.setToX(1.1);
        marire.setToY(1.1);
        FadeTransition aparitieLogo = new FadeTransition(Duration.millis(500), logo);
        aparitieLogo.setToValue(1);
        FadeTransition disparitieEcran = new FadeTransition(Duration.millis(700), ecranIncarcare);
        disparitieEcran.setDelay(Duration.millis(1300));
        disparitieEcran.setToValue(0);

        ParallelTransition animatie = new ParallelTransition(marire, aparitieLogo, disparitieEcran);
        animatie.setOnFinished(eveniment -> radacina.getChildren().remove(ecranIncarcare));
        animatie.play();
    }
}
