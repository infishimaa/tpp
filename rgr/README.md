# Розрахунково-графічна робота

RESTful вебзастосунок «Інформаційна система МОК».

Студент: Кумановський Дмитро, КІ-241.

## Можливості

- Перегляд олімпіад, видів спорту та спортсменів.
- Вхід користувачів із ролями USER та ADMIN.
- USER має доступ лише до читання.
- ADMIN може додавати, редагувати та видаляти записи.
- Перевірка вхідних даних і зв’язків між таблицями.
- Вебінтерфейс та REST API.
- Початкова ініціалізація PostgreSQL через SQL-скрипти.

## Технології

Java, Maven, Spring Boot, Spring Security, Spring JDBC,
Thymeleaf, Bean Validation, Lombok, PostgreSQL, Docker Compose.

## Структура

- compose.yaml - PostgreSQL та pgAdmin.
- .env.example - приклад параметрів середовища.
- sql/01-schema.sql - таблиці та обмеження.
- sql/02-data.sql - початкові дані.
- rgr-mok/ - Java-застосунок.
- rgr-mok/src/main/resources/templates/ - HTML-шаблони.
- rgr-mok/src/main/resources/static/ - JavaScript і CSS.

## Вимоги

- JDK 17 або новіший; перевірено запуск на JDK 25.
- Maven.
- Docker Desktop із Linux-контейнерами.

Наведені команди призначені для PowerShell.

## Підготовка бази даних

Перейдіть до папки rgr.

Якщо власного файлу .env ще немає, створіть його:

```powershell
Copy-Item .env.example .env
```

У файлі .env задайте:

- DB_USERNAME=rgr_user
- DB_PASSWORD - власний пароль PostgreSQL.
- PGADMIN_PASSWORD - власний пароль pgAdmin.

Значення replace_with_... потрібно замінити.
Файл .env не публікується в Git.

Запустіть контейнери:

```powershell
docker compose up -d
docker compose ps
```

Дочекайтеся статусу healthy для PostgreSQL.

SQL-скрипти автоматично виконуються під час першого створення
бази в порожньому томі. Повторний запуск контейнерів не додає дублікати.

Адреси:

- PostgreSQL: localhost:5434, база tpp_rgr.
- pgAdmin: http://localhost:5052
- Вхід до pgAdmin: student@example.com, пароль із PGADMIN_PASSWORD.

Для реєстрації PostgreSQL у pgAdmin:
host postgres, port 5432, database tpp_rgr,
username і password із DB_USERNAME та DB_PASSWORD.

## Запуск застосунку

У PowerShell із папки rgr завантажте параметри підключення:

```powershell
Get-Content -LiteralPath '.\.env' | ForEach-Object {
    if ($_ -match '^\s*(DB_USERNAME|DB_PASSWORD)\s*=(.*)$') {
        [Environment]::SetEnvironmentVariable(
            $Matches[1],
            $Matches[2].Trim(),
            'Process'
        )
    }
}

if ([string]::IsNullOrWhiteSpace($env:DB_USERNAME) -or
    [string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    throw 'Не завантажено параметри підключення з .env.'
}
```

У цьому самому терміналі:

```powershell
Set-Location .\rgr-mok
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=Europe/Kyiv"
```

Відкрийте http://localhost:8081

У новому терміналі змінні середовища потрібно завантажити повторно.

## Демонстраційні облікові записи

| Логін | Пароль | Роль |
|---|---|---|
| user | UserDemo11! | USER |
| admin | AdminDemo11! | ADMIN |

Це навчальні облікові записи з початкового SQL-скрипту.
Вони не пов’язані з паролями PostgreSQL або pgAdmin.

Паролі користувачів зберігаються як BCrypt-хеші,
закодовані в Base64. Base64 є форматом кодування,
а перевірку пароля виконує BCrypt.

## REST API

Для кожного ресурсу olympics, sports, athletes:

| Метод | Шлях | Призначення |
|---|---|---|
| GET | /api/{resource} | Список записів |
| GET | /api/{resource}/{id} | Один запис |
| POST | /api/{resource} | Створення |
| PUT | /api/{resource}/{id} | Редагування |
| DELETE | /api/{resource}/{id} | Видалення |

Читання доступне USER та ADMIN.
Зміна даних доступна лише ADMIN.

API використовує сесію після входу через форму.
Для запитів зміни даних потрібен CSRF-токен,
який можна отримати через GET /api/csrf.
Його передають у заголовку, зазначеному в headerName відповіді.

Основні HTTP-статуси:

- 200 - успішне читання або редагування.
- 201 - запис створено.
- 204 - запис видалено.
- 400 - некоректні вхідні дані.
- 401 - потрібна авторизація.
- 403 - операція заборонена.
- 404 - запис або сторінку не знайдено.
- 409 - порушення обмежень даних.

## Збирання та запуск JAR

Із папки rgr-mok, після завантаження змінних середовища:

```powershell
mvn clean verify "-Duser.timezone=Europe/Kyiv"
java "-Duser.timezone=Europe/Kyiv" -jar ".\target\rgr-mok-0.0.1-SNAPSHOT.jar"
```

Не запускайте Maven-версію та JAR одночасно на порту 8081.

Команда verify виконує автоматичний тест завантаження контексту.
CRUD, валідацію, права доступу та вебінтерфейс
додатково перевірено вручну.

## Перевірка JDBC-підключення

Із папки rgr-mok, після завантаження змінних середовища:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=db-check" "-Dspring-boot.run.jvmArguments=-Duser.timezone=Europe/Kyiv"
```

Профіль db-check працює без вебсервера та виводить
назву бази й кількість записів у таблицях.

## Завершення роботи

Зупиніть Java-застосунок через Ctrl+C.

Із папки rgr:

```powershell
docker compose stop
```

Для відновлення контейнерів:

```powershell
docker compose start
```

Дані зберігаються в Docker-томах.
Команда docker compose down -v видаляє ці томи з даними.