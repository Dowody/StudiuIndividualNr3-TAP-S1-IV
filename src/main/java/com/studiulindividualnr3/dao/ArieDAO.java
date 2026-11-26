package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Arie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ArieDAO {

    public static List<Arie> toate() throws SQLException {
        String sql = "SELECT a.id_arie, a.denumire, COUNT(c.id_competenta) AS numar_competente "
                + "FROM arii a LEFT JOIN competente c ON c.id_arie = a.id_arie "
                + "GROUP BY a.id_arie, a.denumire ORDER BY a.id_arie";
        List<Arie> arii = new ArrayList<>();
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            while (rezultat.next()) {
                Arie arie = new Arie(rezultat.getInt("id_arie"), rezultat.getString("denumire"));
                arie.setNumarCompetente(rezultat.getInt("numar_competente"));
                arii.add(arie);
            }
        }
        return arii;
    }

    public static int adauga(Arie arie) throws SQLException {
        String sql = "INSERT INTO arii (denumire) VALUES (?)";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comanda.setString(1, arie.getDenumire());
            comanda.executeUpdate();
            try (ResultSet chei = comanda.getGeneratedKeys()) {
                if (chei.next()) {
                    arie.setId(chei.getInt(1));
                }
            }
        }
        return arie.getId();
    }

    public static void modifica(Arie arie) throws SQLException {
        String sql = "UPDATE arii SET denumire = ? WHERE id_arie = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, arie.getDenumire());
            comanda.setInt(2, arie.getId());
            comanda.executeUpdate();
        }
    }

    public static void sterge(int idArie) throws SQLException {
        String sql = "DELETE FROM arii WHERE id_arie = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setInt(1, idArie);
            comanda.executeUpdate();
        }
    }

    public static int cautaId(String denumire) throws SQLException {
        String sql = "SELECT id_arie FROM arii WHERE denumire = ?";
        try (Connection conexiune = BazaDeDate.conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql)) {
            comanda.setString(1, denumire);
            try (ResultSet rezultat = comanda.executeQuery()) {
                if (rezultat.next()) {
                    return rezultat.getInt("id_arie");
                }
            }
        }
        return 0;
    }

    public static int numar() throws SQLException {
        return BazaDeDate.numara("SELECT COUNT(*) FROM arii");
    }
}
