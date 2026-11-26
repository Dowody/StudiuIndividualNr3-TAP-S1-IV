package com.studiulindividualnr3.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Competenta {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty idArie = new SimpleIntegerProperty();
    private final StringProperty denumireArie = new SimpleStringProperty();
    private final StringProperty cod = new SimpleStringProperty();
    private final StringProperty denumire = new SimpleStringProperty();

    public Competenta(int id, int idArie, String cod, String denumire) {
        this.id.set(id);
        this.idArie.set(idArie);
        this.cod.set(cod);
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

    public int getIdArie() {
        return idArie.get();
    }

    public void setIdArie(int valoare) {
        idArie.set(valoare);
    }

    public IntegerProperty idArieProperty() {
        return idArie;
    }

    public String getDenumireArie() {
        return denumireArie.get();
    }

    public void setDenumireArie(String valoare) {
        denumireArie.set(valoare);
    }

    public StringProperty denumireArieProperty() {
        return denumireArie;
    }

    public String getCod() {
        return cod.get();
    }

    public void setCod(String valoare) {
        cod.set(valoare);
    }

    public StringProperty codProperty() {
        return cod;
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

    @Override
    public String toString() {
        return getCod() + " – " + getDenumire();
    }
}
