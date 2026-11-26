package com.studiulindividualnr3.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Arie {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty denumire = new SimpleStringProperty();
    private final IntegerProperty numarCompetente = new SimpleIntegerProperty();

    public Arie(int id, String denumire) {
        this.id.set(id);
        this.denumire.set(denumire);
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

    public String getDenumire() {
        return denumire.get();
    }

    public void setDenumire(String valoare) {
        denumire.set(valoare);
    }

    public StringProperty denumireProperty() {
        return denumire;
    }

    public int getNumarCompetente() {
        return numarCompetente.get();
    }

    public void setNumarCompetente(int valoare) {
        numarCompetente.set(valoare);
    }

    public IntegerProperty numarCompetenteProperty() {
        return numarCompetente;
    }

    @Override
    public String toString() {
        return getDenumire();
    }
}
