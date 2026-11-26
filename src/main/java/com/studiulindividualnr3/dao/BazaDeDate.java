package com.studiulindividualnr3.dao;

import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Competenta;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BazaDeDate {
    private static final String SERVER = "localhost";
    private static final int PORT = 3306;
    private static final String NUME_BAZA = "digiskills";
    private static final String UTILIZATOR = "root";
    private static final String PAROLA = "";

    private static final String ADRESA = "jdbc:mysql://" + SERVER + ":" + PORT + "/" + NUME_BAZA
            + "?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";

    public static Connection conectare() throws SQLException {
        return DriverManager.getConnection(ADRESA, UTILIZATOR, PAROLA);
    }

    public static String getDescriere() {
        return "MySQL " + SERVER + ":" + PORT + "/" + NUME_BAZA + " (utilizator " + UTILIZATOR + ")";
    }

    public static int numara(String sql) throws SQLException {
        try (Connection conexiune = conectare();
             PreparedStatement comanda = conexiune.prepareStatement(sql);
             ResultSet rezultat = comanda.executeQuery()) {
            if (rezultat.next()) {
                return rezultat.getInt(1);
            }
        }
        return 0;
    }

    public static void initializeaza() throws SQLException {
        String[] tabele = {
                "CREATE TABLE IF NOT EXISTS utilizatori ("
                        + "id_utilizator INT PRIMARY KEY AUTO_INCREMENT, "
                        + "nume_utilizator VARCHAR(50) NOT NULL UNIQUE, "
                        + "parola_hash CHAR(64) NOT NULL, "
                        + "nume_complet VARCHAR(100) NOT NULL, "
                        + "poza MEDIUMBLOB NULL"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                "CREATE TABLE IF NOT EXISTS elevi ("
                        + "id_elev INT PRIMARY KEY AUTO_INCREMENT, "
                        + "nume VARCHAR(50) NOT NULL, "
                        + "prenume VARCHAR(50) NOT NULL, "
                        + "grupa VARCHAR(10) NOT NULL"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                "CREATE TABLE IF NOT EXISTS arii ("
                        + "id_arie INT PRIMARY KEY AUTO_INCREMENT, "
                        + "denumire VARCHAR(100) NOT NULL UNIQUE"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                "CREATE TABLE IF NOT EXISTS competente ("
                        + "id_competenta INT PRIMARY KEY AUTO_INCREMENT, "
                        + "id_arie INT NOT NULL, "
                        + "cod VARCHAR(5) NOT NULL UNIQUE, "
                        + "denumire VARCHAR(150) NOT NULL, "
                        + "FOREIGN KEY (id_arie) REFERENCES arii(id_arie)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                "CREATE TABLE IF NOT EXISTS evaluari ("
                        + "id_evaluare INT PRIMARY KEY AUTO_INCREMENT, "
                        + "id_elev INT NOT NULL, "
                        + "id_competenta INT NOT NULL, "
                        + "nivel INT NOT NULL, "
                        + "data DATE NOT NULL, "
                        + "evaluator VARCHAR(100) NOT NULL, "
                        + "FOREIGN KEY (id_elev) REFERENCES elevi(id_elev), "
                        + "FOREIGN KEY (id_competenta) REFERENCES competente(id_competenta), "
                        + "UNIQUE (id_elev, id_competenta, data), "
                        + "CONSTRAINT chk_nota CHECK (nivel BETWEEN 1 AND 10)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        };
        try (Connection conexiune = conectare();
             Statement comanda = conexiune.createStatement()) {
            for (String sql : tabele) {
                comanda.execute(sql);
            }
            ResultSet coloana = comanda.executeQuery("SELECT COUNT(*) FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'utilizatori' AND COLUMN_NAME = 'poza'");
            coloana.next();
            int existaPoza = coloana.getInt(1);
            coloana.close();
            if (existaPoza == 0) {
                comanda.execute("ALTER TABLE utilizatori ADD COLUMN poza MEDIUMBLOB NULL");
            }
            actualizeazaVerificareNota(comanda);
        }

        if (UtilizatorDAO.numar() == 0) {
            UtilizatorDAO.adauga("admin", "admin123", "Administrator");
        }
        if (ArieDAO.numar() == 0) {
            adaugaNomenclatorDigComp();
        }
    }

    private static void actualizeazaVerificareNota(Statement comanda) throws SQLException {
        ResultSet existaNota = comanda.executeQuery("SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'evaluari' AND CONSTRAINT_NAME = 'chk_nota'");
        existaNota.next();
        int numarNota = existaNota.getInt(1);
        existaNota.close();
        if (numarNota > 0) {
            return;
        }
        comanda.execute("ALTER TABLE evaluari MODIFY nivel INT NOT NULL");
        List<String> verificari = new ArrayList<>();
        ResultSet rezultat = comanda.executeQuery("SELECT CONSTRAINT_NAME FROM information_schema.TABLE_CONSTRAINTS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'evaluari' AND CONSTRAINT_TYPE = 'CHECK'");
        while (rezultat.next()) {
            verificari.add(rezultat.getString(1));
        }
        rezultat.close();
        for (String nume : verificari) {
            comanda.execute("ALTER TABLE evaluari DROP CONSTRAINT `" + nume + "`");
        }
        comanda.execute("ALTER TABLE evaluari ADD CONSTRAINT chk_nota CHECK (nivel BETWEEN 1 AND 10)");
    }

    public static boolean esteEroareCheieStraina(SQLException exceptie) {
        return exceptie.getMessage() != null && exceptie.getMessage().toLowerCase().contains("foreign key");
    }

    private static void adaugaNomenclatorDigComp() throws SQLException {
        String[] arii = {
                "Algoritmi și programare",
                "Procesarea documentelor",
                "Baze de date",
                "Rețele și internet",
                "Securitate și etică digitală"
        };
        String[][] competente = {
                {"1", "1.1", "Elaborarea algoritmilor și a schemelor logice"},
                {"1", "1.2", "Programarea în limbajul Python"},
                {"1", "1.3", "Testarea și depanarea programelor"},
                {"2", "2.1", "Editarea și formatarea textelor"},
                {"2", "2.2", "Tabele și imagini în documente"},
                {"2", "2.3", "Foi de calcul și formule"},
                {"2", "2.4", "Diagrame în foile de calcul"},
                {"2", "2.5", "Prezentări electronice"},
                {"2", "2.6", "Lucrul în echipă cu documente online"},
                {"3", "3.1", "Proiectarea tabelelor unei baze de date"},
                {"3", "3.2", "Interogări SQL simple"},
                {"3", "3.3", "Relații între tabele"},
                {"3", "3.4", "Formulare și rapoarte"},
                {"4", "4.1", "Rețele de calculatoare și echipamente"},
                {"4", "4.2", "Căutarea și evaluarea informației pe internet"},
                {"4", "4.3", "Comunicarea prin poștă electronică"},
                {"4", "4.4", "Crearea paginilor web în HTML"},
                {"5", "5.1", "Protecția datelor personale"},
                {"5", "5.2", "Parole sigure și autentificare"},
                {"5", "5.3", "Drepturi de autor și licențe"},
                {"5", "5.4", "Comportament responsabil în mediul online"}
        };

        int[] iduriArii = new int[arii.length];
        for (int i = 0; i < arii.length; i++) {
            iduriArii[i] = ArieDAO.adauga(new Arie(0, arii[i]));
        }
        for (String[] competenta : competente) {
            int pozitieArie = Integer.parseInt(competenta[0]) - 1;
            CompetentaDAO.adauga(new Competenta(0, iduriArii[pozitieArie], competenta[1], competenta[2]));
        }
    }
}
