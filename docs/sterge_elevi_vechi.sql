USE digiskills;

DELETE v FROM evaluari v
JOIN elevi e ON e.id_elev = v.id_elev
WHERE (e.nume, e.prenume) IN (
    ('Balan', 'Victor'), ('Ceban', 'Elena'), ('Ciobanu', 'Radu'),
    ('Cojocaru', 'Denis'), ('Lupu', 'Daniela'), ('Munteanu', 'Irina'),
    ('Popescu', 'Ana'), ('Rotaru', 'Sofia'), ('Rusu', 'Andrei'),
    ('Văleanu', 'Mihai'));

DELETE FROM elevi
WHERE (nume, prenume) IN (
    ('Balan', 'Victor'), ('Ceban', 'Elena'), ('Ciobanu', 'Radu'),
    ('Cojocaru', 'Denis'), ('Lupu', 'Daniela'), ('Munteanu', 'Irina'),
    ('Popescu', 'Ana'), ('Rotaru', 'Sofia'), ('Rusu', 'Andrei'),
    ('Văleanu', 'Mihai'));
