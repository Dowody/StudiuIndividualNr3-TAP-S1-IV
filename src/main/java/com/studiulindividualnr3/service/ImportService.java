package com.studiulindividualnr3.service;

import com.studiulindividualnr3.dao.ArieDAO;
import com.studiulindividualnr3.dao.CompetentaDAO;
import com.studiulindividualnr3.dao.ElevDAO;
import com.studiulindividualnr3.dao.EvaluareDAO;
import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Competenta;
import com.studiulindividualnr3.model.Elev;
import com.studiulindividualnr3.model.Evaluare;
import com.studiulindividualnr3.model.RezultatImport;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ImportService {

    private static String citesteFisier(File fisier) throws IOException {
        String continut = Files.readString(fisier.toPath(), StandardCharsets.UTF_8);
        if (continut.startsWith("\uFEFF")) {
            continut = continut.substring(1);
        }
        return continut;
    }

    public static RezultatImport importaNomenclator(File fisier) throws IOException, SQLException {
        RezultatImport rezultat = new RezultatImport();
        JSONArray arii;
        try {
            JSONObject radacina = new JSONObject(citesteFisier(fisier));
            arii = radacina.getJSONArray("arii");
        } catch (JSONException exceptie) {
            rezultat.adaugaEroare("Structura JSON nu este validă: " + exceptie.getMessage());
            return rezultat;
        }

        Set<String> coduriDinFisier = new HashSet<>();
        for (int i = 0; i < arii.length(); i++) {
            JSONObject obiectArie = arii.optJSONObject(i);
            if (obiectArie == null) {
                rezultat.adaugaEroare("Capitolul nr. " + (i + 1) + ": elementul nu este un obiect JSON.");
                continue;
            }
            String denumireArie = obiectArie.optString("denumire", "").trim();
            String eroareArie = ValidareService.valideazaArie(denumireArie);
            if (!eroareArie.isEmpty()) {
                rezultat.adaugaEroare("Capitolul nr. " + (i + 1) + ": " + eroareArie);
                continue;
            }
            JSONArray competente = obiectArie.optJSONArray("competente");
            if (competente == null) {
                rezultat.adaugaEroare("Capitolul „" + denumireArie + "”: lipsește lista „competente”.");
                continue;
            }

            int idArie = ArieDAO.cautaId(denumireArie);
            if (idArie == 0) {
                idArie = ArieDAO.adauga(new Arie(0, denumireArie));
                rezultat.adaugaImportata();
            } else {
                rezultat.adaugaIgnorata();
            }

            for (int j = 0; j < competente.length(); j++) {
                JSONObject obiectCompetenta = competente.optJSONObject(j);
                String eticheta = "Capitolul „" + denumireArie + "”, competența nr. " + (j + 1) + ": ";
                if (obiectCompetenta == null) {
                    rezultat.adaugaEroare(eticheta + "elementul nu este un obiect JSON.");
                    continue;
                }
                String cod = obiectCompetenta.optString("cod", "").trim();
                String denumire = obiectCompetenta.optString("denumire", "").trim();
                String erori = ValidareService.valideazaCompetenta(cod, denumire);
                if (!erori.isEmpty()) {
                    rezultat.adaugaEroare(eticheta + erori.replace("\n", " "));
                    continue;
                }
                if (!coduriDinFisier.add(cod)) {
                    rezultat.adaugaEroare(eticheta + "codul „" + cod + "” apare de mai multe ori în fișier.");
                    continue;
                }
                if (CompetentaDAO.cautaIdDupaCod(cod) != 0) {
                    rezultat.adaugaIgnorata();
                    continue;
                }
                CompetentaDAO.adauga(new Competenta(0, idArie, cod, denumire));
                rezultat.adaugaImportata();
            }
        }
        return rezultat;
    }

    public static RezultatImport importaEvaluariJson(File fisier) throws IOException, SQLException {
        RezultatImport rezultat = new RezultatImport();
        JSONArray evaluari;
        try {
            JSONObject radacina = new JSONObject(citesteFisier(fisier));
            evaluari = radacina.getJSONArray("evaluari");
        } catch (JSONException exceptie) {
            rezultat.adaugaEroare("Structura JSON nu este validă: " + exceptie.getMessage());
            return rezultat;
        }

        Set<String> cheiDinFisier = new HashSet<>();
        for (int i = 0; i < evaluari.length(); i++) {
            JSONObject obiect = evaluari.optJSONObject(i);
            if (obiect == null) {
                rezultat.adaugaEroare("Înregistrarea " + (i + 1) + ": elementul nu este un obiect JSON.");
                continue;
            }
            importaEvaluare("Înregistrarea " + (i + 1) + ": ",
                    obiect.optString("nume", ""),
                    obiect.optString("prenume", ""),
                    obiect.optString("grupa", ""),
                    obiect.optString("cod_competenta", ""),
                    obiect.optString("nota", obiect.optString("nivel", "")),
                    obiect.optString("data", ""),
                    obiect.optString("evaluator", ""),
                    cheiDinFisier, rezultat);
        }
        return rezultat;
    }

    public static RezultatImport importaEvaluariCsv(File fisier) throws IOException, SQLException {
        RezultatImport rezultat = new RezultatImport();
        List<String> linii = Files.readAllLines(fisier.toPath(), StandardCharsets.UTF_8);
        if (linii.isEmpty()) {
            rezultat.adaugaEroare("Fișierul CSV este gol.");
            return rezultat;
        }
        String antet = linii.get(0).replace("\uFEFF", "").trim();
        if (!antet.equals(ExportService.ANTET_CSV) && !antet.equals(ExportService.ANTET_CSV_VECHI)) {
            rezultat.adaugaEroare("Antetul fișierului CSV nu este corect. Se așteaptă: " + ExportService.ANTET_CSV);
            return rezultat;
        }

        Set<String> cheiDinFisier = new HashSet<>();
        for (int i = 1; i < linii.size(); i++) {
            String linie = linii.get(i);
            if (linie.trim().isEmpty()) {
                continue;
            }
            String[] valori = linie.split(";", -1);
            if (valori.length != 9) {
                rezultat.adaugaEroare("Rândul " + (i + 1) + ": are " + valori.length + " coloane în loc de 9.");
                continue;
            }
            for (int j = 0; j < valori.length; j++) {
                valori[j] = valori[j].replace("\"", "").trim();
            }
            importaEvaluare("Rândul " + (i + 1) + ": ", valori[0], valori[1], valori[2], valori[4],
                    valori[6], valori[7], valori[8], cheiDinFisier, rezultat);
        }
        return rezultat;
    }

    private static void importaEvaluare(String eticheta, String nume, String prenume, String grupa, String cod,
                                        String textNivel, String textData, String evaluator,
                                        Set<String> cheiDinFisier, RezultatImport rezultat) throws SQLException {
        nume = nume.trim();
        prenume = prenume.trim();
        grupa = grupa.trim();
        cod = cod.trim();
        evaluator = evaluator.trim();

        String eroriElev = ValidareService.valideazaElev(nume, prenume, grupa);
        if (!eroriElev.isEmpty()) {
            rezultat.adaugaEroare(eticheta + eroriElev.replace("\n", " "));
            return;
        }
        if (cod.isEmpty()) {
            rezultat.adaugaEroare(eticheta + "codul competenței lipsește.");
            return;
        }
        int idCompetenta = CompetentaDAO.cautaIdDupaCod(cod);
        if (idCompetenta == 0) {
            rezultat.adaugaEroare(eticheta + "codul de competență „" + cod + "” nu există în nomenclator.");
            return;
        }
        int nivel = ValidareService.citesteNivel(textNivel);
        if (nivel == 0) {
            rezultat.adaugaEroare(eticheta + "nota „" + textNivel + "” trebuie să fie un număr întreg între 1 și 10.");
            return;
        }
        LocalDate data;
        try {
            data = LocalDate.parse(textData.trim());
        } catch (DateTimeParseException exceptie) {
            rezultat.adaugaEroare(eticheta + "data „" + textData + "” nu are formatul aaaa-ll-zz.");
            return;
        }
        if (data.isAfter(LocalDate.now())) {
            rezultat.adaugaEroare(eticheta + "data " + data + " este în viitor.");
            return;
        }
        if (evaluator.isEmpty()) {
            rezultat.adaugaEroare(eticheta + "evaluatorul lipsește.");
            return;
        }
        if (evaluator.length() > 100) {
            rezultat.adaugaEroare(eticheta + "numele evaluatorului depășește 100 de caractere.");
            return;
        }

        String cheie = nume + "|" + prenume + "|" + grupa + "|" + cod + "|" + data;
        if (!cheiDinFisier.add(cheie)) {
            rezultat.adaugaEroare(eticheta + "evaluare duplicat în fișier (același elev, competență și dată).");
            return;
        }

        int idElev = ElevDAO.cautaId(nume, prenume, grupa);
        if (idElev == 0) {
            idElev = ElevDAO.adauga(new Elev(0, nume, prenume, grupa));
        }
        if (EvaluareDAO.exista(idElev, idCompetenta, data, 0)) {
            rezultat.adaugaIgnorata();
            return;
        }
        EvaluareDAO.adauga(new Evaluare(0, idElev, idCompetenta, nivel, data, evaluator));
        rezultat.adaugaImportata();
    }
}
