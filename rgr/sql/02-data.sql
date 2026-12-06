BEGIN;

INSERT INTO olympics (name, year, host_city)
VALUES ('Paris 2024', 2024, 'Paris');

INSERT INTO sports (name, olympics_id)
VALUES
    (
        'Swimming',
        (SELECT id FROM olympics WHERE name = 'Paris 2024')
    ),
    (
        'Athletics',
        (SELECT id FROM olympics WHERE name = 'Paris 2024')
    );

INSERT INTO athletes (full_name, country, sport_id)
VALUES
    (
        'Ivan Petrenko',
        'Ukraine',
        (SELECT id FROM sports WHERE name = 'Swimming')
    ),
    (
        'Olena Koval',
        'Ukraine',
        (SELECT id FROM sports WHERE name = 'Swimming')
    ),
    (
        'Andrii Melnyk',
        'Ukraine',
        (SELECT id FROM sports WHERE name = 'Athletics')
    );

INSERT INTO users (username, password, role)
VALUES
    (
        'admin',
        replace(
            encode(
                convert_to(
                    crypt('AdminDemo11!', gen_salt('bf', 12)),
                    'UTF8'
                ),
                'base64'
            ),
            E'\n',
            ''
        ),
        'ADMIN'
    ),
    (
        'user',
        replace(
            encode(
                convert_to(
                    crypt('UserDemo11!', gen_salt('bf', 12)),
                    'UTF8'
                ),
                'base64'
            ),
            E'\n',
            ''
        ),
        'USER'
    );

COMMIT;