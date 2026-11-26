package com.studiulindividualnr3.model;

public class Utilizator {
    private final int id;
    private final String numeUtilizator;
    private String numeComplet;
    private byte[] poza;

    public Utilizator(int id, String numeUtilizator, String numeComplet) {
        this.id = id;
        this.numeUtilizator = numeUtilizator;
        this.numeComplet = numeComplet;
    }

    public int getId() {
        return id;
    }

    public String getNumeUtilizator() {
        return numeUtilizator;
    }

    public String getNumeComplet() {
        return numeComplet;
    }

    public void setNumeComplet(String numeComplet) {
        this.numeComplet = numeComplet;
    }

    public byte[] getPoza() {
        return poza;
    }

    public void setPoza(byte[] poza) {
        this.poza = poza;
    }
}
