package com.studiulindividualnr3.service;

import com.studiulindividualnr3.model.Competenta;
import com.studiulindividualnr3.model.Elev;

import java.time.LocalDate;

public class ValidareService {

    public static String valideazaElev(String nume, String prenume, String grupa) {
        String erori = "";
        if (nume == null || nume.trim().isEmpty()) {
            erori += "Numele este obligatoriu.\n";
        } else if (nume.trim().length() > 50) {
            erori += "Numele poate avea maximum 50 de caractere.\n";
        } else if (!nume.trim().matches("[\\p{L} '\\-]+")) {
            erori += "Numele poate conține doar litere, spații și cratimă.\n";
        }

        if (prenume == null || prenume.trim().isEmpty()) {
            erori += "Prenumele este obligatoriu.\n";
        } else if (prenume.trim().length() > 50) {
            erori += "Prenumele poate avea maximum 50 de caractere.\n";
        } else if (!prenume.trim().matches("[\\p{L} '\\-]+")) {
            erori += "Prenumele poate conține doar litere, spații și cratimă.\n";
        }

        if (grupa == null || grupa.trim().isEmpty()) {
            erori += "Grupa este obligatorie.\n";
        } else if (grupa.trim().length() > 10) {
            erori += "Grupa poate avea maximum 10 caractere.\n";
        } else if (!grupa.trim().matches("[\\p{L}0-9\\-]+")) {
            erori += "Grupa poate conține doar litere, cifre și cratimă (ex. P-2311).\n";
        }
        return erori.trim();
    }

    public static String valideazaEvaluare(Elev elev, Competenta competenta, int nivel, LocalDate data, String evaluator) {
        String erori = "";
        if (elev == null) {
            erori += "Selectați elevul.\n";
        }
        if (competenta == null) {
            erori += "Selectați competența.\n";
        }
        if (nivel < 1 || nivel > 10) {
            erori += "Nota trebuie să fie între 1 și 10.\n";
        }
        if (data == null) {
            erori += "Data este obligatorie și trebuie să aibă formatul zz.ll.aaaa.\n";
        } else if (data.isAfter(LocalDate.now())) {
            erori += "Data evaluării nu poate fi în viitor.\n";
        }
        if (evaluator == null || evaluator.trim().isEmpty()) {
            erori += "Evaluatorul este obligatoriu.\n";
        } else if (evaluator.trim().length() > 100) {
            erori += "Numele evaluatorului poate avea maximum 100 de caractere.\n";
        }
        return erori.trim();
    }

    public static String valideazaArie(String denumire) {
        if (denumire == null || denumire.trim().isEmpty()) {
            return "Denumirea capitolului este obligatorie.";
        }
        if (denumire.trim().length() > 100) {
            return "Denumirea capitolului poate avea maximum 100 de caractere.";
        }
        return "";
    }

    public static String valideazaCompetenta(String cod, String denumire) {
        String erori = "";
        if (cod == null || cod.trim().isEmpty()) {
            erori += "Codul competenței este obligatoriu.\n";
        } else if (!cod.trim().matches("\\d{1,2}\\.\\d{1,2}")) {
            erori += "Codul „" + cod.trim() + "” trebuie să aibă formatul X.Y (ex. 1.1).\n";
        }
        if (denumire == null || denumire.trim().isEmpty()) {
            erori += "Denumirea competenței este obligatorie.\n";
        } else if (denumire.trim().length() > 150) {
            erori += "Denumirea competenței poate avea maximum 150 de caractere.\n";
        }
        return erori.trim();
    }

    public static int citesteNivel(String text) {
        if (text == null) {
            return 0;
        }
        try {
            int nivel = Integer.parseInt(text.trim());
            if (nivel >= 1 && nivel <= 10) {
                return nivel;
            }
        } catch (NumberFormatException exceptie) {
            return 0;
        }
        return 0;
    }
}
