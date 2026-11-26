package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Evaluare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EvaluareDAO {
    private static final String SELECTIE = "SELECT v.id_evaluare, v.id_elev, e.nume, e.prenume, e.grupa, "
            + "v.id_competenta, c.cod, c.denumire AS denumire_competenta, a.denumire AS denumire_arie, "
            + "v.nivel, v.data, v.evaluator "
            + "FROM evaluari v "
            + "JOIN elevi e ON e.id_elev = v.id_elev "
            + "JOIN competente c ON c.id_competenta = v.id_competenta "
            + "JOIN arii a ON a.id_arie = c.id_arie ";

    private static final String CONDITIE_NIVEL_CURENT = "v.data = (SELECT MAX(v2.data) FROM evaluari v2 "
            + "WHERE v2.id_elev = v.id_elev AND v2.id_competenta = v.id_competenta)";

    private static List<Evaluare> citeste(PreparedStatement comanda) throws SQLException {
        List<Evaluare> evaluari = new ArrayList<>();
        try (ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                Evaluare evaluare = new Evaluare(rezultat.getInt("id_evaluare"), rezultat.getInt("id_elev"),
                        rezultat.getInt("id_competenta"), rezultat.getInt("nivel"),
                        LocalDate.parse(rezultat.getString("data")), rezultat.getString("evaluator"));
                evaluare.setNumeElev(rezultat.getString("nume") + " " + rezultat.getString("prenume"));
                evaluare.setNumeFamilie(rezultat.getString("nume"));
                evaluare.setPrenume(rezultat.getString("prenume"));
                evaluare.setGrupa(rezultat.getString("grupa"));
                evaluare.setCodCompetenta(rezultat.getString("cod"));
                evaluare.setDenumireCompetenta(rezultat.getString("denumire_competenta"));
                evaluare.setDenumireArie(rezultat.getString("denumire_arie"));
                evaluari.add(evaluare);
            }
        }
        return evaluari;
    }

    public static List<Evaluare> toate() throws SQLException {
        String sql = SELECTIE + "ORDER BY v.data DESC, v.id_evaluare DESC";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            return citeste(comanda);
        }
    }

    public static List<Evaluare> recente(int limita) throws SQLException {
        String sql = SELECTIE + "ORDER BY v.data DESC, v.id_evaluare DESC LIMIT ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, limita);
            return citeste(comanda);
        }
    }

    public static List<Evaluare> istoricElev(int idElev) throws SQLException {
        String sql = SELECTIE + "WHERE v.id_elev = ? ORDER BY v.data ASC, v.id_evaluare ASC";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idElev);
            return citeste(comanda);
        }
    }

    public static List<Evaluare> profilCurent(int idElev) throws SQLException {
        String sql = SELECTIE + "WHERE v.id_elev = ? AND " + CONDITIE_NIVEL_CURENT + " ORDER BY c.id_arie, c.cod";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idElev);
            return citeste(comanda);
        }
    }

    public static List<Evaluare> profiluriToti() throws SQLException {
        String sql = SELECTIE + "WHERE " + CONDITIE_NIVEL_CURENT + " ORDER BY e.nume, e.prenume, c.id_arie, c.cod";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            return citeste(comanda);
        }
    }

    public static void adauga(Evaluare evaluare) throws SQLException {
        String sql = "INSERT INTO evaluari (id_elev, id_competenta, nivel, data, evaluator) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, evaluare.getIdElev());
            comanda.setInt(2, evaluare.getIdCompetenta());
            comanda.setInt(3, evaluare.getNivel());
            comanda.setString(4, evaluare.getData().toString());
            comanda.setString(5, evaluare.getEvaluator());
            comanda.executeUpdate();
        }
    }

    public static void modifica(Evaluare evaluare) throws SQLException {
        String sql = "UPDATE evaluari SET id_elev = ?, id_competenta = ?, nivel = ?, data = ?, evaluator = ? WHERE id_evaluare = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, evaluare.getIdElev());
            comanda.setInt(2, evaluare.getIdCompetenta());
            comanda.setInt(3, evaluare.getNivel());
            comanda.setString(4, evaluare.getData().toString());
            comanda.setString(5, evaluare.getEvaluator());
            comanda.setInt(6, evaluare.getId());
            comanda.executeUpdate();
        }
    }

    public static void sterge(int idEvaluare) throws SQLException {
        String sql = "DELETE FROM evaluari WHERE id_evaluare = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idEvaluare);
            comanda.executeUpdate();
        }
    }

    public static boolean exista(int idElev, int idCompetenta, LocalDate data, int idExclus) throws SQLException {
        String sql = "SELECT COUNT(*) FROM evaluari WHERE id_elev = ? AND id_competenta = ? AND data = ? AND id_evaluare <> ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idElev);
            comanda.setInt(2, idCompetenta);
            comanda.setString(3, data.toString());
            comanda.setInt(4, idExclus);
            try (ResultSet rezultat = comanda.executeQuery()) {
                if (rezultat.next()) {
                    return rezultat.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public static int numar() throws SQLException {
        return BazaDeDate.numara("SELECT COUNT(*) FROM evaluari");
    }

    public static double nivelMediuGeneral() throws SQLException {
        String sql = "SELECT AVG(v.nivel) FROM evaluari v WHERE " + CONDITIE_NIVEL_CURENT;
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            if (rezultat.next()) {
                return rezultat.getDouble(1);
            }
        }
        return 0;
    }

    public static Map<String, Double> nivelMediuPeArii() throws SQLException {
        String sql = "SELECT a.denumire, AVG(v.nivel) AS medie FROM arii a "
                + "LEFT JOIN competente c ON c.id_arie = a.id_arie "
                + "LEFT JOIN evaluari v ON v.id_competenta = c.id_competenta AND " + CONDITIE_NIVEL_CURENT + " "
                + "GROUP BY a.id_arie, a.denumire ORDER BY a.id_arie";
        Map<String, Double> medii = new LinkedHashMap<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                medii.put(rezultat.getString("denumire"), rezultat.getDouble("medie"));
            }
        }
        return medii;
    }
}
