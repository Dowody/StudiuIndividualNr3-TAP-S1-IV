package com.studiulindividualnr3.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Elev {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nume = new SimpleStringProperty();
    private final StringProperty prenume = new SimpleStringProperty();
    private final StringProperty grupa = new SimpleStringProperty();
    private final IntegerProperty competenteEvaluate = new SimpleIntegerProperty();
    private final DoubleProperty nivelMediu = new SimpleDoubleProperty();
    private final ObjectProperty<LocalDate> ultimaEvaluare = new SimpleObjectProperty<>();

    public Elev(int id, String nume, String prenume, String grupa) {
        this.id.set(id);
        this.nume.set(nume);
        this.prenume.set(prenume);
        this.grupa.set(grupa);
    }

    public int getId() {
        return id.get();
    }

    public void setId(int valoare) {
        id.set(valoare);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public String getNume() {
        return nume.get();
    }

    public void setNume(String valoare) {
        nume.set(valoare);
    }

    public StringProperty numeProperty() {
        return nume;
    }

    public String getPrenume() {
        return prenume.get();
    }

    public void setPrenume(String valoare) {
        prenume.set(valoare);
    }

    public StringProperty prenumeProperty() {
        return prenume;
    }

    public String getGrupa() {
        return grupa.get();
    }

    public void setGrupa(String valoare) {
        grupa.set(valoare);
    }

    public StringProperty grupaProperty() {
        return grupa;
    }

    public int getCompetenteEvaluate() {
        return competenteEvaluate.get();
    }

    public void setCompetenteEvaluate(int valoare) {
        competenteEvaluate.set(valoare);
    }

    public IntegerProperty competenteEvaluateProperty() {
        return competenteEvaluate;
    }

    public double getNivelMediu() {
        return nivelMediu.get();
    }

    public void setNivelMediu(double valoare) {
        nivelMediu.set(valoare);
    }

    public DoubleProperty nivelMediuProperty() {
        return nivelMediu;
    }

    public LocalDate getUltimaEvaluare() {
        return ultimaEvaluare.get();
    }

    public void setUltimaEvaluare(LocalDate valoare) {
        ultimaEvaluare.set(valoare);
    }

    public ObjectProperty<LocalDate> ultimaEvaluareProperty() {
        return ultimaEvaluare;
    }

    public String getNumeComplet() {
        return getNume() + " " + getPrenume();
    }

    @Override
    public String toString() {
        return getNumeComplet() + " (" + getGrupa() + ")";
    }
}
