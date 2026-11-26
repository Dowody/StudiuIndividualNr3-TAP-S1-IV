package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Elev;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ElevDAO {

    public static List<Elev> toti() throws SQLException {
        String sql = "SELECT e.id_elev, e.nume, e.prenume, e.grupa, "
                + "(SELECT COUNT(DISTINCT v.id_competenta) FROM evaluari v WHERE v.id_elev = e.id_elev) AS numar_competente, "
                + "(SELECT AVG(v.nivel) FROM evaluari v WHERE v.id_elev = e.id_elev AND v.data = "
                + "(SELECT MAX(v2.data) FROM evaluari v2 WHERE v2.id_elev = v.id_elev AND v2.id_competenta = v.id_competenta)) AS nivel_mediu, "
                + "(SELECT MAX(v.data) FROM evaluari v WHERE v.id_elev = e.id_elev) AS ultima_evaluare "
                + "FROM elevi e ORDER BY e.nume, e.prenume";
        List<Elev> elevi = new ArrayList<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                Elev elev = new Elev(rezultat.getInt("id_elev"), rezultat.getString("nume"),
                        rezultat.getString("prenume"), rezultat.getString("grupa"));
                elev.setCompetenteEvaluate(rezultat.getInt("numar_competente"));
                elev.setNivelMediu(rezultat.getDouble("nivel_mediu"));
                String ultimaEvaluare = rezultat.getString("ultima_evaluare");
                if (ultimaEvaluare != null) {
                    elev.setUltimaEvaluare(LocalDate.parse(ultimaEvaluare));
                }
                elevi.add(elev);
            }
        }
        return elevi;
    }

    public static int adauga(Elev elev) throws SQLException {
        String sql = "INSERT INTO elevi (nume, prenume, grupa) VALUES (?, ?, ?)";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comanda.setString(1, elev.getNume());
            comanda.setString(2, elev.getPrenume());
            comanda.setString(3, elev.getGrupa());
            comanda.executeUpdate();
            try (ResultSet chei = comanda.getGeneratedKeys()) {
                if (chei.next()) {
                    elev.setId(chei.getInt(1));
                }
            }
        }
        return elev.getId();
    }

    public static void modifica(Elev elev) throws SQLException {
        String sql = "UPDATE elevi SET nume = ?, prenume = ?, grupa = ? WHERE id_elev = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, elev.getNume());
            comanda.setString(2, elev.getPrenume());
            comanda.setString(3, elev.getGrupa());
            comanda.setInt(4, elev.getId());
            comanda.executeUpdate();
        }
    }

    public static void sterge(int idElev) throws SQLException {
        String sql = "DELETE FROM elevi WHERE id_elev = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idElev);
            comanda.executeUpdate();
        }
    }

    public static int cautaId(String nume, String prenume, String grupa) throws SQLException {
        String sql = "SELECT id_elev FROM elevi WHERE nume = ? AND prenume = ? AND grupa = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, nume);
            comanda.setString(2, prenume);
            comanda.setString(3, grupa);
            try (ResultSet rezultat = comanda.executeQuery()) {
                if (rezultat.next()) {
                    return rezultat.getInt("id_elev");
                }
            }
        }
        return 0;
    }

    public static List<String> grupe() throws SQLException {
        String sql = "SELECT DISTINCT grupa FROM elevi ORDER BY grupa";
        List<String> grupe = new ArrayList<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                grupe.add(rezultat.getString("grupa"));
            }
        }
        return grupe;
    }

    public static Set<Integer> eleviCuNivelMinim(int idArie, int nivelMinim) throws SQLException {
        String sql = "SELECT DISTINCT v.id_elev FROM evaluari v "
                + "JOIN competente c ON c.id_competenta = v.id_competenta "
                + "WHERE v.nivel >= ? AND (? = 0 OR c.id_arie = ?) "
                + "AND v.data = (SELECT MAX(v2.data) FROM evaluari v2 "
                + "WHERE v2.id_elev = v.id_elev AND v2.id_competenta = v.id_competenta)";
        Set<Integer> iduri = new HashSet<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, nivelMinim);
            comanda.setInt(2, idArie);
            comanda.setInt(3, idArie);
            try (ResultSet rezultat = comanda.executeQuery()) {
                while (rezultat.next()) {
                    iduri.add(rezultat.getInt("id_elev"));
                }
            }
        }
        return iduri;
    }

    public static int numar() throws SQLException {
        return BazaDeDate.numara("SELECT COUNT(*) FROM elevi");
    }
}
