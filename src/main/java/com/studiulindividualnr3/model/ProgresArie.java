package com.studiulindividualnr3.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ProgresArie {
    private final StringProperty arie = new SimpleStringProperty();
    private final IntegerProperty primulNivel = new SimpleIntegerProperty();
    private final IntegerProperty ultimulNivel = new SimpleIntegerProperty();
    private final IntegerProperty diferenta = new SimpleIntegerProperty();
    private final IntegerProperty numarEvaluari = new SimpleIntegerProperty();
    private final DoubleProperty nivelMediu = new SimpleDoubleProperty();
    private double schimbareUltimulTest;

    public ProgresArie(String arie, int primulNivel, int ultimulNivel, int numarEvaluari, double nivelMediu) {
        this.arie.set(arie);
        this.primulNivel.set(primulNivel);
        this.ultimulNivel.set(ultimulNivel);
        this.diferenta.set(ultimulNivel - primulNivel);
        this.numarEvaluari.set(numarEvaluari);
        this.nivelMediu.set(nivelMediu);
    }

    public String getArie() {
        return arie.get();
    }

    public StringProperty arieProperty() {
        return arie;
    }

    public int getPrimulNivel() {
        return primulNivel.get();
    }

    public IntegerProperty primulNivelProperty() {
        return primulNivel;
    }

    public int getUltimulNivel() {
        return ultimulNivel.get();
    }

    public IntegerProperty ultimulNivelProperty() {
        return ultimulNivel;
    }

    public int getDiferenta() {
        return diferenta.get();
    }

    public IntegerProperty diferentaProperty() {
        return diferenta;
    }

    public int getNumarEvaluari() {
        return numarEvaluari.get();
    }

    public IntegerProperty numarEvaluariProperty() {
        return numarEvaluari;
    }

    public double getNivelMediu() {
        return nivelMediu.get();
    }

    public DoubleProperty nivelMediuProperty() {
        return nivelMediu;
    }

    public double getSchimbareUltimulTest() {
        return schimbareUltimulTest;
    }

    public void setSchimbareUltimulTest(double valoare) {
        schimbareUltimulTest = valoare;
    }
}
