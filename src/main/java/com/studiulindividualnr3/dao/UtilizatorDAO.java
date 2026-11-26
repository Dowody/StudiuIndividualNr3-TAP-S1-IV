package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Utilizator;
import com.studiulindividualnr3.service.AutentificareService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilizatorDAO {

    public static Utilizator cauta(String numeUtilizator, String parolaHash) throws SQLException {
        String sql = "SELECT id_utilizator, nume_utilizator, nume_complet, poza FROM utilizatori "
                + "WHERE nume_utilizator = ? AND parola_hash = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, numeUtilizator);
            comanda.setString(2, parolaHash);
            try (ResultSet rezultat = comanda.executeQuery()) {
                if (rezultat.next()) {
                    Utilizator utilizator = new Utilizator(rezultat.getInt("id_utilizator"),
                            rezultat.getString("nume_utilizator"), rezultat.getString("nume_complet"));
                    utilizator.setPoza(rezultat.getBytes("poza"));
                    return utilizator;
                }
            }
        }
        return null;
    }

    public static boolean exista(String numeUtilizator) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilizatori WHERE nume_utilizator = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, numeUtilizator);
            try (ResultSet rezultat = comanda.executeQuery()) {
                return rezultat.next() && rezultat.getInt(1) > 0;
            }
        }
    }

    public static void adauga(String numeUtilizator, String parola, String numeComplet) throws SQLException {
        String sql = "INSERT INTO utilizatori (nume_utilizator, parola_hash, nume_complet) VALUES (?, ?, ?)";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, numeUtilizator);
            comanda.setString(2, AutentificareService.calculeazaHash(parola));
            comanda.setString(3, numeComplet);
            comanda.executeUpdate();
        }
    }

    public static boolean verificaParola(int idUtilizator, String parolaHash) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilizatori WHERE id_utilizator = ? AND parola_hash = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idUtilizator);
            comanda.setString(2, parolaHash);
            try (ResultSet rezultat = comanda.executeQuery()) {
                return rezultat.next() && rezultat.getInt(1) == 1;
            }
        }
    }

    public static void modificaNume(int idUtilizator, String numeComplet) throws SQLException {
        String sql = "UPDATE utilizatori SET nume_complet = ? WHERE id_utilizator = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, numeComplet);
            comanda.setInt(2, idUtilizator);
            comanda.executeUpdate();
        }
    }

    public static void modificaParola(int idUtilizator, String parolaNoua) throws SQLException {
        String sql = "UPDATE utilizatori SET parola_hash = ? WHERE id_utilizator = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, AutentificareService.calculeazaHash(parolaNoua));
            comanda.setInt(2, idUtilizator);
            comanda.executeUpdate();
        }
    }

    public static void modificaPoza(int idUtilizator, byte[] poza) throws SQLException {
        String sql = "UPDATE utilizatori SET poza = ? WHERE id_utilizator = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setBytes(1, poza);
            comanda.setInt(2, idUtilizator);
            comanda.executeUpdate();
        }
    }

    public static int numar() throws SQLException {
        return BazaDeDate.numara("SELECT COUNT(*) FROM utilizatori");
    }
}
