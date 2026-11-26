USE digiskills;

INSERT IGNORE INTO evaluari (id_elev, id_competenta, nivel, data, evaluator)
SELECT e.id_elev, c.id_competenta, t.nota, t.data, 'Gasnas Stela'
FROM (
    SELECT '1.1' AS cod, 7 AS nota, '2026-09-17' AS data
    UNION ALL SELECT '1.1', 9, '2026-11-12'
    UNION ALL SELECT '4.2', 8, '2026-10-08'
    UNION ALL SELECT '5.1', 7, '2026-10-22'
    UNION ALL SELECT '3.4', 10, '2026-11-05'
) AS t
JOIN elevi e ON e.nume = 'Bors' AND e.prenume = 'Bogdan' AND e.grupa = 'P-2341'
JOIN competente c ON c.cod = t.cod;
