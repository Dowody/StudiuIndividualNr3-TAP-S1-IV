package com.studiulindividualnr3.model;

import java.util.ArrayList;
import java.util.List;

public class RezultatImport {
    private int importate = 0;
    private int ignorate = 0;
    private final List<String> erori = new ArrayList<>();

    public void adaugaImportata() {
        importate++;
    }

    public void adaugaIgnorata() {
        ignorate++;
    }

    public void adaugaEroare(String mesaj) {
        erori.add(mesaj);
    }

    public int getImportate() {
        return importate;
    }

    public int getIgnorate() {
        return ignorate;
    }

    public List<String> getErori() {
        return erori;
    }
}
