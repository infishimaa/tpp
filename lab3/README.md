# Лабораторна робота №3

Робота з базою даних за допомогою JDBC.

Студент: Кумановський Дмитро, КІ-241.
Варіант №11 - МОК.

## Структура

- compose.yaml - PostgreSQL і pgAdmin.
- .env.example - приклад локальних налаштувань.
- sql/schema.sql - створення таблиць.
- sql/seed.sql - початкові навчальні дані.
- tpp-lab3 - Java-проєкт Maven.

Таблиці пов'язані так:
olympics -> sports -> athletes.

## Підготовка бази даних

Потрібні Docker, JDK 17 або новіший та Maven.

У папці lab3 створити .env за прикладом .env.example.
Указати власні паролі DB_PASSWORD і PGADMIN_PASSWORD.

Запустити з папки lab3:

    docker compose up -d

Відкрити pgAdmin: http://localhost:5051.
Email: student@example.com.
Пароль входу: PGADMIN_PASSWORD із локального .env.

Зареєструвати PostgreSQL:
host postgres, port 5432, database tpp_lab3,
username lab3_user, password DB_PASSWORD.

У Query Tool бази tpp_lab3 виконати sql/schema.sql,
потім один раз sql/seed.sql.

## Збирання

Перейти в lab3/tpp-lab3 та виконати:

    mvn clean package

## Запуск у PowerShell

Виконати з папки lab3/tpp-lab3:

    java "-Duser.timezone=Europe/Kyiv" -jar ".\target\tpp-lab3-0.0.1-SNAPSHOT.jar" "--spring.profiles.active=cli"

## Команди консолі

    read olympics();
    read sports();
    read athletes();
    read athletes(full_name='Ivan Petrenko');

Підтримуються insert, read, update та delete.
Значення записуються в одинарних лапках.
Для завершення роботи використовується exit.

## Захист

Значення передаються через PreparedStatement.
Назви таблиць і полів перевіряються за дозволеним списком.
Незахищені SqlController.java та SqlExecutor.java
залишено закоментованими відповідно до завдання.

Локальний файл .env не публікується.