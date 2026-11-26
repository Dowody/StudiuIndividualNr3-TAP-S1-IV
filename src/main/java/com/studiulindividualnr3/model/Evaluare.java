package com.studiulindividualnr3.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Evaluare {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty idElev = new SimpleIntegerProperty();
    private final StringProperty numeElev = new SimpleStringProperty();
    private final StringProperty numeFamilie = new SimpleStringProperty();
    private final StringProperty prenume = new SimpleStringProperty();
    private final StringProperty grupa = new SimpleStringProperty();
    private final IntegerProperty idCompetenta = new SimpleIntegerProperty();
    private final StringProperty codCompetenta = new SimpleStringProperty();
    private final StringProperty denumireCompetenta = new SimpleStringProperty();
    private final StringProperty denumireArie = new SimpleStringProperty();
    private final IntegerProperty nivel = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> data = new SimpleObjectProperty<>();
    private final StringProperty evaluator = new SimpleStringProperty();

    public Evaluare(int id, int idElev, int idCompetenta, int nivel, LocalDate data, String evaluator) {
        this.id.set(id);
        this.idElev.set(idElev);
        this.idCompetenta.set(idCompetenta);
        this.nivel.set(nivel);
        this.data.set(data);
        this.evaluator.set(evaluator);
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

    public int getIdElev() {
        return idElev.get();
    }

    public void setIdElev(int valoare) {
        idElev.set(valoare);
    }

    public IntegerProperty idElevProperty() {
        return idElev;
    }

    public String getNumeElev() {
        return numeElev.get();
    }

    public void setNumeElev(String valoare) {
        numeElev.set(valoare);
    }

    public StringProperty numeElevProperty() {
        return numeElev;
    }

    public String getNumeFamilie() {
        return numeFamilie.get();
    }

    public void setNumeFamilie(String valoare) {
        numeFamilie.set(valoare);
    }

    public String getPrenume() {
        return prenume.get();
    }

    public void setPrenume(String valoare) {
        prenume.set(valoare);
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

    public int getIdCompetenta() {
        return idCompetenta.get();
    }

    public void setIdCompetenta(int valoare) {
        idCompetenta.set(valoare);
    }

    public IntegerProperty idCompetentaProperty() {
        return idCompetenta;
    }

    public String getCodCompetenta() {
        return codCompetenta.get();
    }

    public void setCodCompetenta(String valoare) {
        codCompetenta.set(valoare);
    }

    public StringProperty codCompetentaProperty() {
        return codCompetenta;
    }

    public String getDenumireCompetenta() {
        return denumireCompetenta.get();
    }

    public void setDenumireCompetenta(String valoare) {
        denumireCompetenta.set(valoare);
    }

    public StringProperty denumireCompetentaProperty() {
        return denumireCompetenta;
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

    public int getNivel() {
        return nivel.get();
    }

    public void setNivel(int valoare) {
        nivel.set(valoare);
    }

    public IntegerProperty nivelProperty() {
        return nivel;
    }

    public LocalDate getData() {
        return data.get();
    }

    public void setData(LocalDate valoare) {
        data.set(valoare);
    }

    public ObjectProperty<LocalDate> dataProperty() {
        return data;
    }

    public String getEvaluator() {
        return evaluator.get();
    }

    public void setEvaluator(String valoare) {
        evaluator.set(valoare);
    }

    public StringProperty evaluatorProperty() {
        return evaluator;
    }
}
