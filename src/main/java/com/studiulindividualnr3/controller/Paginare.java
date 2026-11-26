package com.studiulindividualnr3.controller;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

public class Paginare<T> {
    private static final double INALTIME_RAND = 44;
    private static final double INALTIME_ANTET = 42;

    private final SortedList<T> randuriSortate;
    private final ObservableList<T> randuriPagina = FXCollections.observableArrayList();
    private final int randuriPePagina;
    private final Label etichetaInterval = new Label();
    private final HBox numerePagini = new HBox(4);
    private final Button butonInapoi = new Button("Înapoi");
    private final Button butonInainte = new Button("Înainte");
    private final HBox bara;
    private int paginaCurenta = 0;

    public Paginare(TableView<T> tabel, ObservableList<T> randuri, int randuriPePagina) {
        this.randuriPePagina = randuriPePagina;
        randuriSortate = new SortedList<>(randuri);
        randuriSortate.comparatorProperty().bind(tabel.comparatorProperty());
        tabel.setSortPolicy(t -> true);
        tabel.setItems(randuriPagina);
        tabel.setFixedCellSize(INALTIME_RAND);
        tabel.setPrefHeight(INALTIME_ANTET + INALTIME_RAND * randuriPePagina + 2);
        tabel.setMinHeight(INALTIME_ANTET + INALTIME_RAND * randuriPePagina + 2);
        randuriSortate.addListener((ListChangeListener<T>) schimbare -> actualizeaza());

        butonInapoi.getStyleClass().add("legatura-pagina");
        butonInainte.getStyleClass().add("legatura-pagina");
        numerePagini.setAlignment(Pos.CENTER);
        butonInapoi.setOnAction(eveniment -> {
            paginaCurenta--;
            actualizeaza();
        });
        butonInainte.setOnAction(eveniment -> {
            paginaCurenta++;
            actualizeaza();
        });
        etichetaInterval.getStyleClass().add("text-paginare");

        bara = new HBox(8, etichetaInterval, Componente.spatiu(), butonInapoi, numerePagini, butonInainte);
        bara.setAlignment(Pos.CENTER_LEFT);
        bara.getStyleClass().add("bara-paginare");
        actualizeaza();
    }

    public HBox getBara() {
        return bara;
    }

    public void primaPagina() {
        paginaCurenta = 0;
        actualizeaza();
    }

    private void actualizeaza() {
        int total = randuriSortate.size();
        int numarPagini = (total + randuriPePagina - 1) / randuriPePagina;
        if (numarPagini == 0) {
            numarPagini = 1;
        }
        if (paginaCurenta >= numarPagini) {
            paginaCurenta = numarPagini - 1;
        }
        if (paginaCurenta < 0) {
            paginaCurenta = 0;
        }
        int inceput = paginaCurenta * randuriPePagina;
        int sfarsit = Math.min(inceput + randuriPePagina, total);
        randuriPagina.setAll(randuriSortate.subList(inceput, sfarsit));

        if (total == 0) {
            etichetaInterval.setText("0 rezultate");
        } else {
            etichetaInterval.setText((inceput + 1) + "–" + sfarsit + " din " + total);
        }
        numerePagini.getChildren().clear();
        for (int i = 0; i < numarPagini; i++) {
            Button butonNumar = new Button(String.valueOf(i + 1));
            butonNumar.getStyleClass().add("numar-pagina");
            if (i == paginaCurenta) {
                butonNumar.getStyleClass().add("numar-pagina-activ");
            }
            int paginaAleasa = i;
            butonNumar.setOnAction(eveniment -> {
                paginaCurenta = paginaAleasa;
                actualizeaza();
            });
            numerePagini.getChildren().add(butonNumar);
        }
        bara.setVisible(numarPagini > 1);
        bara.setManaged(numarPagini > 1);
        butonInapoi.setDisable(paginaCurenta == 0);
        butonInainte.setDisable(paginaCurenta >= numarPagini - 1);
    }
}
