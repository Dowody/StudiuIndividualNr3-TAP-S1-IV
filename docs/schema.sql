CREATE DATABASE IF NOT EXISTS digiskills CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE digiskills;

CREATE TABLE IF NOT EXISTS utilizatori (
    id_utilizator    INT PRIMARY KEY AUTO_INCREMENT,
    nume_utilizator  VARCHAR(50) NOT NULL UNIQUE,
    parola_hash      CHAR(64) NOT NULL,
    nume_complet     VARCHAR(100) NOT NULL,
    poza             MEDIUMBLOB NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS elevi (
    id_elev  INT PRIMARY KEY AUTO_INCREMENT,
    nume     VARCHAR(50) NOT NULL,
    prenume  VARCHAR(50) NOT NULL,
    grupa    VARCHAR(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS arii (
    id_arie   INT PRIMARY KEY AUTO_INCREMENT,
    denumire  VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS competente (
    id_competenta  INT PRIMARY KEY AUTO_INCREMENT,
    id_arie        INT NOT NULL,
    cod            VARCHAR(5) NOT NULL UNIQUE,
    denumire       VARCHAR(150) NOT NULL,
    FOREIGN KEY (id_arie) REFERENCES arii(id_arie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS evaluari (
    id_evaluare    INT PRIMARY KEY AUTO_INCREMENT,
    id_elev        INT NOT NULL,
    id_competenta  INT NOT NULL,
    nivel          INT NOT NULL,
    data           DATE NOT NULL,
    evaluator      VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_elev) REFERENCES elevi(id_elev),
    FOREIGN KEY (id_competenta) REFERENCES competente(id_competenta),
    UNIQUE (id_elev, id_competenta, data),
    CONSTRAINT chk_nota CHECK (nivel BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO utilizatori (nume_utilizator, parola_hash, nume_complet) VALUES
    ('admin', SHA2('admin123', 256), 'Administrator');

INSERT IGNORE INTO arii (denumire) VALUES
    ('Algoritmi și programare'),
    ('Procesarea documentelor'),
    ('Baze de date'),
    ('Rețele și internet'),
    ('Securitate și etică digitală');

INSERT IGNORE INTO competente (id_arie, cod, denumire) VALUES
    (1, '1.1', 'Elaborarea algoritmilor și a schemelor logice'),
    (1, '1.2', 'Programarea în limbajul Python'),
    (1, '1.3', 'Testarea și depanarea programelor'),
    (2, '2.1', 'Editarea și formatarea textelor'),
    (2, '2.2', 'Tabele și imagini în documente'),
    (2, '2.3', 'Foi de calcul și formule'),
    (2, '2.4', 'Diagrame în foile de calcul'),
    (2, '2.5', 'Prezentări electronice'),
    (2, '2.6', 'Lucrul în echipă cu documente online'),
    (3, '3.1', 'Proiectarea tabelelor unei baze de date'),
    (3, '3.2', 'Interogări SQL simple'),
    (3, '3.3', 'Relații între tabele'),
    (3, '3.4', 'Formulare și rapoarte'),
    (4, '4.1', 'Rețele de calculatoare și echipamente'),
    (4, '4.2', 'Căutarea și evaluarea informației pe internet'),
    (4, '4.3', 'Comunicarea prin poștă electronică'),
    (4, '4.4', 'Crearea paginilor web în HTML'),
    (5, '5.1', 'Protecția datelor personale'),
    (5, '5.2', 'Parole sigure și autentificare'),
    (5, '5.3', 'Drepturi de autor și licențe'),
    (5, '5.4', 'Comportament responsabil în mediul online');

SELECT c.cod, c.denumire, v.nivel, v.data
FROM evaluari v
JOIN competente c ON c.id_competenta = v.id_competenta
WHERE v.id_elev = 1
  AND v.data = (SELECT MAX(v2.data) FROM evaluari v2
                WHERE v2.id_elev = v.id_elev AND v2.id_competenta = v.id_competenta);
