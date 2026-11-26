package com.studiulindividualnr3.service;

import com.studiulindividualnr3.model.Arie;
import com.studiulindividualnr3.model.Evaluare;
import com.studiulindividualnr3.model.ProgresArie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgresService {

    public static List<ProgresArie> calculeazaProgres(List<Arie> arii, List<Evaluare> istoric, List<Evaluare> profilCurent) {
        List<ProgresArie> rezultate = new ArrayList<>();
        for (Arie arie : arii) {
            int primulNivel = 0;
            int ultimulNivel = 0;
            int numarEvaluari = 0;
            for (Evaluare evaluare : istoric) {
                if (evaluare.getDenumireArie().equals(arie.getDenumire())) {
                    if (numarEvaluari == 0) {
                        primulNivel = evaluare.getNivel();
                    }
                    ultimulNivel = evaluare.getNivel();
                    numarEvaluari++;
                }
            }

            double suma = 0;
            int numarCompetente = 0;
            for (Evaluare evaluare : profilCurent) {
                if (evaluare.getDenumireArie().equals(arie.getDenumire())) {
                    suma += evaluare.getNivel();
                    numarCompetente++;
                }
            }
            double nivelMediu = 0;
            if (numarCompetente > 0) {
                nivelMediu = suma / numarCompetente;
            }

            ProgresArie rand = new ProgresArie(arie.getDenumire(), primulNivel, ultimulNivel, numarEvaluari, nivelMediu);
            if (numarEvaluari > 1) {
                Map<Integer, Integer> noteInainte = new HashMap<>();
                int pozitie = 0;
                for (Evaluare evaluare : istoric) {
                    if (evaluare.getDenumireArie().equals(arie.getDenumire())) {
                        pozitie++;
                        if (pozitie < numarEvaluari) {
                            noteInainte.put(evaluare.getIdCompetenta(), evaluare.getNivel());
                        }
                    }
                }
                double sumaInainte = 0;
                for (int nota : noteInainte.values()) {
                    sumaInainte += nota;
                }
                double medieInainte = sumaInainte / noteInainte.size();
                rand.setSchimbareUltimulTest(nivelMediu - medieInainte);
            }
            rezultate.add(rand);
        }
        return rezultate;
    }

    public static double nivelMediu(List<Evaluare> profilCurent) {
        if (profilCurent.isEmpty()) {
            return 0;
        }
        double suma = 0;
        for (Evaluare evaluare : profilCurent) {
            suma += evaluare.getNivel();
        }
        return suma / profilCurent.size();
    }
}
