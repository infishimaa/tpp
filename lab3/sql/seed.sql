BEGIN;

INSERT INTO olympics (name, year, host_city)
VALUES ('Paris 2024', 2024, 'Paris');

INSERT INTO sports (name, olympics_id)
VALUES (
    'Swimming',
    (SELECT id FROM olympics WHERE name = 'Paris 2024')
);

INSERT INTO athletes (full_name, country, sport_id)
VALUES (
    'Ivan Petrenko',
    'Ukraine',
    (
        SELECT s.id
        FROM sports s
        JOIN olympics o ON o.id = s.olympics_id
        WHERE s.name = 'Swimming'
          AND o.name = 'Paris 2024'
    )
);

COMMIT;

SELECT
    o.name AS olympics,
    s.name AS sport,
    a.full_name AS athlete,
    a.country
FROM olympics o
JOIN sports s ON s.olympics_id = o.id
JOIN athletes a ON a.sport_id = s.id;