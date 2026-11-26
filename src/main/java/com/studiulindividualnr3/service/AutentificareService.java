package com.studiulindividualnr3.service;

import com.studiulindividualnr3.dao.UtilizatorDAO;
import com.studiulindividualnr3.model.Utilizator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class AutentificareService {

    public static String calculeazaHash(String parola) {
        try {
            MessageDigest algoritm = MessageDigest.getInstance("SHA-256");
            byte[] octeti = algoritm.digest(parola.getBytes(StandardCharsets.UTF_8));
            String hash = "";
            for (byte octet : octeti) {
                hash += String.format("%02x", octet);
            }
            return hash;
        } catch (NoSuchAlgorithmException exceptie) {
            throw new IllegalStateException("Algoritmul SHA-256 nu este disponibil.", exceptie);
        }
    }

    public static String valideaza(String numeUtilizator, String parola) {
        String erori = "";
        if (numeUtilizator == null || numeUtilizator.trim().isEmpty()) {
            erori += "Introduceți numele de utilizator.\n";
        }
        if (parola == null || parola.isEmpty()) {
            erori += "Introduceți parola.\n";
        }
        return erori.trim();
    }

    public static String valideazaNumeComplet(String numeComplet) {
        if (numeComplet == null || numeComplet.trim().isEmpty()) {
            return "Introduceți numele complet.\n";
        }
        if (numeComplet.trim().length() > 100) {
            return "Numele complet poate avea cel mult 100 de caractere.\n";
        }
        return "";
    }

    public static String valideazaParolaNoua(String parolaCurenta, String parolaNoua, String confirmare) {
        String erori = "";
        if (parolaCurenta.isEmpty()) {
            erori += "Introduceți parola curentă.\n";
        }
        if (parolaNoua.length() < 6) {
            erori += "Parola nouă trebuie să aibă cel puțin 6 caractere.\n";
        }
        if (!parolaNoua.equals(confirmare)) {
            erori += "Confirmarea nu coincide cu parola nouă.\n";
        }
        if (!parolaCurenta.isEmpty() && parolaNoua.equals(parolaCurenta)) {
            erori += "Parola nouă trebuie să fie diferită de parola curentă.\n";
        }
        return erori;
    }

    public static String valideazaContNou(String numeComplet, String numeUtilizator, String parola, String confirmare) {
        String erori = valideazaNumeComplet(numeComplet);
        if (numeUtilizator == null || numeUtilizator.trim().isEmpty()) {
            erori += "Introduceți numele de utilizator.\n";
        } else if (!numeUtilizator.trim().matches("[A-Za-z0-9._-]{3,50}")) {
            erori += "Numele de utilizator are 3–50 caractere: litere fără diacritice, cifre, punct, cratimă sau _.\n";
        }
        if (parola.length() < 6) {
            erori += "Parola trebuie să aibă cel puțin 6 caractere.\n";
        }
        if (!parola.equals(confirmare)) {
            erori += "Confirmarea nu coincide cu parola.\n";
        }
        return erori;
    }

    public static Utilizator autentifica(String numeUtilizator, String parola) throws SQLException {
        return UtilizatorDAO.cauta(numeUtilizator.trim(), calculeazaHash(parola));
    }
}
