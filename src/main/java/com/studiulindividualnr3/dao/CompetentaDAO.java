package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Competenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CompetentaDAO {

    public static List<Competenta> toate() throws SQLException {
        String sql = "SELECT c.id_competenta, c.id_arie, c.cod, c.denumire, a.denumire AS denumire_arie "
                + "FROM competente c JOIN arii a ON a.id_arie = c.id_arie ORDER BY c.id_arie, c.cod";
        List<Competenta> competente = new ArrayList<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                Competenta competenta = new Competenta(rezultat.getInt("id_competenta"), rezultat.getInt("id_arie"),
                        rezultat.getString("cod"), rezultat.getString("denumire"));
                competenta.setDenumireArie(rezultat.getString("denumire_arie"));
                competente.add(competenta);
            }
        }
        return competente;
    }

    public static int adauga(Competenta competenta) throws SQLException {
        String sql = "INSERT INTO competente (id_arie, cod, denumire) VALUES (?, ?, ?)";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comanda.setInt(1, competenta.getIdArie());
            comanda.setString(2, competenta.getCod());
            comanda.setString(3, competenta.getDenumire());
            comanda.executeUpdate();
            try (ResultSet chei = comanda.getGeneratedKeys()) {
                if (chei.next()) {
                    competenta.setId(chei.getInt(1));
                }
            }
        }
        return competenta.getId();
    }

    public static void modifica(Competenta competenta) throws SQLException {
        String sql = "UPDATE competente SET id_arie = ?, cod = ?, denumire = ? WHERE id_competenta = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, competenta.getIdArie());
            comanda.setString(2, competenta.getCod());
            comanda.setString(3, competenta.getDenumire());
            comanda.setInt(4, competenta.getId());
            comanda.executeUpdate();
        }
    }

    public static void sterge(int idCompetenta) throws SQLException {
        String sql = "DELETE FROM competente WHERE id_competenta = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idCompetenta);
            comanda.executeUpdate();
        }
    }

    public static int cautaIdDupaCod(String cod) throws SQLException {
        String sql = "SELECT id_competenta FROM competente WHERE cod = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, cod);
            try (ResultSet rezultat = comanda.executeQuery()) {
                if (rezultat.next()) {
                    return rezultat.getInt("id_competenta");
                }
            }
        }
        return 0;
    }

    public static int numar() throws SQLException {
        return BazaDeDate.numara("SELECT COUNT(*) FROM competente");
    }
}
