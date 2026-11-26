package com.studiulindividualnr3.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Componente {
    public static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static VBox antet(String titlu, String subtitlu) {
        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-pagina");
        Label etichetaSubtitlu = new Label(subtitlu);
        etichetaSubtitlu.getStyleClass().add("subtitlu-pagina");
        etichetaSubtitlu.setWrapText(true);
        VBox antet = new VBox(4, etichetaTitlu);
        if (subtitlu != null) {
            antet.getChildren().add(etichetaSubtitlu);
        }
        antet.setMinWidth(0);
        return antet;
    }

    public static VBox card(String titlu, String subtitlu) {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        Label etichetaTitlu = new Label(titlu);
        etichetaTitlu.getStyleClass().add("titlu-card");
        etichetaTitlu.setWrapText(true);
        card.getChildren().add(etichetaTitlu);
        if (subtitlu != null) {
            Label etichetaSubtitlu = new Label(subtitlu);
            etichetaSubtitlu.getStyleClass().add("subtitlu-card");
            etichetaSubtitlu.setWrapText(true);
            card.getChildren().add(etichetaSubtitlu);
        }
        return card;
    }

    public static Button butonTabel(String fisierImagine, String descriere) {
        Button buton = new Button(null, Iconite.imagine(fisierImagine, 16));
        buton.getStyleClass().add("buton-tabel");
        buton.setTooltip(new Tooltip(descriere));
        return buton;
    }

    public static Region spatiu() {
        Region spatiu = new Region();
        HBox.setHgrow(spatiu, Priority.ALWAYS);
        return spatiu;
    }

    public static HBox etichetaObligatorie(String text) {
        Label eticheta = new Label(text);
        eticheta.getStyleClass().add("eticheta-camp");
        Label asterisc = new Label("*");
        asterisc.getStyleClass().add("asterisc");
        return new HBox(4, eticheta, asterisc);
    }

    public static Label etichetaCamp(String text) {
        Label eticheta = new Label(text);
        eticheta.getStyleClass().add("eticheta-filtru");
        return eticheta;
    }

    public static void mesaj(Label eticheta, String text, boolean succes) {
        eticheta.setText(text);
        eticheta.getStyleClass().removeAll("mesaj-succes", "mesaj-eroare");
        if (succes) {
            eticheta.getStyleClass().add("mesaj-succes");
        } else {
            eticheta.getStyleClass().add("mesaj-eroare");
        }
    }

    public static String formateazaNivel(double nivel) {
        return String.format("%.1f", nivel).replace('.', ',');
    }

    public static String formateazaData(LocalDate data) {
        if (data == null) {
            return "–";
        }
        return data.format(FORMAT_DATA);
    }

    public static String etichetaArie(String arie, double medie) {
        String text = "";
        String linie = "";
        for (String cuvant : arie.split(" ")) {
            if (linie.isEmpty()) {
                linie = cuvant;
            } else if ((linie + " " + cuvant).length() > 14) {
                text += linie + "\n";
                linie = cuvant;
            } else {
                linie += " " + cuvant;
            }
        }
        text += linie;
        if (medie > 0) {
            return text + "\n" + formateazaNivel(medie);
        }
        return text + "\n–";
    }

    public static Label insigna(double nivel, boolean cuZecimale) {
        Label insigna = new Label();
        insigna.getStyleClass().add("insigna");
        if (nivel <= 0) {
            insigna.setText("–");
            insigna.getStyleClass().add("insigna-gol");
            return insigna;
        }
        if (cuZecimale) {
            insigna.setText(formateazaNivel(nivel) + " / 10");
        } else {
            insigna.setText((int) nivel + " / 10");
        }
        insigna.getStyleClass().add("insigna-nivel");
        return insigna;
    }

    public static <T> TableCell<T, Number> celulaNivel(boolean cuZecimale) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number valoare, boolean gol) {
                super.updateItem(valoare, gol);
                setText(null);
                if (gol || valoare == null) {
                    setGraphic(null);
                } else {
                    setGraphic(insigna(valoare.doubleValue(), cuZecimale));
                }
            }
        };
    }

    public static <T> TableCell<T, LocalDate> celulaData() {
        return new TableCell<>() {
            @Override
            protected void updateItem(LocalDate valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol) {
                    setText(null);
                } else {
                    setText(formateazaData(valoare));
                }
            }
        };
    }

    public static <T> TableCell<T, Number> celulaNumar() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || valoare == null) {
                    setText(null);
                } else if (valoare.intValue() == 0) {
                    setText("–");
                } else {
                    setText(String.valueOf(valoare.intValue()));
                }
            }
        };
    }

    public static <T> TableCell<T, String> celulaElev() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String text, boolean gol) {
                super.updateItem(text, gol);
                setText(null);
                if (gol || text == null) {
                    setGraphic(null);
                    return;
                }
                Label eticheta = new Label(text);
                eticheta.getStyleClass().add("text-elev");
                ImageView iconElev = Iconite.imagine(Iconite.FISIER_PROFIL, 15);
                iconElev.setOpacity(0.55);
                HBox continut = new HBox(8, iconElev, eticheta);
                continut.setAlignment(Pos.CENTER_LEFT);
                setGraphic(continut);
            }
        };
    }
}
