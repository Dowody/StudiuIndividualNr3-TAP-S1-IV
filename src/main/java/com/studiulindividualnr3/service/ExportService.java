package com.studiulindividualnr3.service;

import com.studiulindividualnr3.dao.EvaluareDAO;
import com.studiulindividualnr3.model.Evaluare;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ExportService {
    public static final String ANTET_CSV = "nume;prenume;grupa;arie;cod_competenta;competenta;nota;data;evaluator";
    public static final String ANTET_CSV_VECHI = "nume;prenume;grupa;arie;cod_competenta;competenta;nivel;data;evaluator";

    public static int exportaProfiluri(File fisier) throws IOException, SQLException {
        List<Evaluare> profiluri = EvaluareDAO.profiluriToti();
        try (BufferedWriter scriitor = Files.newBufferedWriter(fisier.toPath(), StandardCharsets.UTF_8)) {
            scriitor.write("\uFEFF");
            scriitor.write(ANTET_CSV);
            scriitor.newLine();
            for (Evaluare evaluare : profiluri) {
                String linie = evaluare.getNumeFamilie() + ";" + evaluare.getPrenume() + ";" + evaluare.getGrupa() + ";"
                        + evaluare.getDenumireArie() + ";" + evaluare.getCodCompetenta() + ";"
                        + evaluare.getDenumireCompetenta() + ";" + evaluare.getNivel() + ";"
                        + evaluare.getData() + ";" + evaluare.getEvaluator().replace(";", ",");
                scriitor.write(linie);
                scriitor.newLine();
            }
        }
        return profiluri.size();
    }

    public static int exportaExcel(File fisier) throws IOException, SQLException {
        List<Evaluare> profiluri = EvaluareDAO.profiluriToti();
        DateTimeFormatter formatData = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String[] antet = {"Nume", "Prenume", "Grupa", "Capitol", "Cod", "Competență", "Nota", "Data", "Evaluator"};
        int[] latimi = {16, 14, 10, 38, 7, 60, 7, 12, 24};

        String foaie = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>"
                + "<cols>";
        for (int i = 0; i < latimi.length; i++) {
            foaie += "<col min=\"" + (i + 1) + "\" max=\"" + (i + 1) + "\" width=\"" + latimi[i] + "\" customWidth=\"1\"/>";
        }
        foaie += "</cols><sheetData><row r=\"1\">";
        for (int i = 0; i < antet.length; i++) {
            foaie += celulaText(i, 1, antet[i], 1);
        }
        foaie += "</row>";
        int rand = 2;
        for (Evaluare evaluare : profiluri) {
            foaie += "<row r=\"" + rand + "\">"
                    + celulaText(0, rand, evaluare.getNumeFamilie(), 0)
                    + celulaText(1, rand, evaluare.getPrenume(), 0)
                    + celulaText(2, rand, evaluare.getGrupa(), 0)
                    + celulaText(3, rand, evaluare.getDenumireArie(), 0)
                    + celulaText(4, rand, evaluare.getCodCompetenta(), 0)
                    + celulaText(5, rand, evaluare.getDenumireCompetenta(), 0)
                    + "<c r=\"G" + rand + "\"><v>" + evaluare.getNivel() + "</v></c>"
                    + celulaText(7, rand, evaluare.getData().format(formatData), 0)
                    + celulaText(8, rand, evaluare.getEvaluator(), 0)
                    + "</row>";
            rand++;
        }
        foaie += "</sheetData><autoFilter ref=\"A1:I" + (rand - 1) + "\"/></worksheet>";

        String tipuri = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>";
        String relatii = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
        String registru = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"Note\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "<definedNames><definedName name=\"_xlnm._FilterDatabase\" localSheetId=\"0\" hidden=\"1\">Note!$A$1:$I$" + (rand - 1) + "</definedName></definedNames>"
                + "</workbook>";
        String relatiiRegistru = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>";
        String stiluri = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF2563EB\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border/></borders>"
                + "<cellStyleXfs count=\"1\"><xf/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf/><xf fontId=\"1\" fillId=\"2\" applyFont=\"1\" applyFill=\"1\"/></cellXfs>"
                + "</styleSheet>";

        try (ZipOutputStream arhiva = new ZipOutputStream(new FileOutputStream(fisier))) {
            adaugaInArhiva(arhiva, "[Content_Types].xml", tipuri);
            adaugaInArhiva(arhiva, "_rels/.rels", relatii);
            adaugaInArhiva(arhiva, "xl/workbook.xml", registru);
            adaugaInArhiva(arhiva, "xl/_rels/workbook.xml.rels", relatiiRegistru);
            adaugaInArhiva(arhiva, "xl/styles.xml", stiluri);
            adaugaInArhiva(arhiva, "xl/worksheets/sheet1.xml", foaie);
        }
        return profiluri.size();
    }

    private static String celulaText(int coloana, int rand, String text, int stil) {
        String litera = String.valueOf((char) ('A' + coloana));
        String sigur = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
        return "<c r=\"" + litera + rand + "\" t=\"inlineStr\" s=\"" + stil + "\"><is><t>" + sigur + "</t></is></c>";
    }

    private static void adaugaInArhiva(ZipOutputStream arhiva, String nume, String continut) throws IOException {
        arhiva.putNextEntry(new ZipEntry(nume));
        arhiva.write(continut.getBytes(StandardCharsets.UTF_8));
        arhiva.closeEntry();
    }
}
