
# Property View

REST API для управления информацией об отелях. Приложение позволяет создавать отели, получать информацию о них, выполнять поиск по различным параметрам, добавлять удобства и формировать статистику.

## Технологии

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Liquibase
- H2 Database
- PostgreSQL
- Maven
- Docker Compose
- Swagger / OpenAPI
- JUnit

## Требования

Для запуска проекта необходимы:

- JDK 21
- Apache Maven
- Docker Desktop (только для использования PostgreSQL)

## Запуск приложения

По умолчанию приложение использует H2 Database, поэтому PostgreSQL и Docker для обычного запуска не требуются.

### H2 Database (по умолчанию)

В корневой папке проекта выполните:

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу:

`http://localhost:8092`

### PostgreSQL

Для переключения на PostgreSQL используется отдельный профиль Spring Boot.

1. Запустите Docker Desktop.
2. В корневой папке проекта выполните:

```bash
docker compose up -d
```

3. Активируйте профиль PostgreSQL и запустите приложение.

Для PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "postgres"
mvn spring-boot:run
```

Параметры подключения по умолчанию:

| Параметр | Значение |
|---|---|
| База данных | propertyview |
| Пользователь | propertyview |
| Пароль | propertyview |
| Хост | localhost |
| Порт | 5434 |

Параметры подключения можно переопределить с помощью переменных окружения:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Liquibase автоматически создаёт необходимые таблицы при запуске приложения.

Для остановки PostgreSQL-контейнера:

```bash
docker compose stop
```

Для повторного использования PostgreSQL достаточно снова выполнить `docker compose up -d` и запустить приложение с профилем `postgres`.

### Переключение обратно на H2

В PowerShell выполните:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE
mvn spring-boot:run
```

H2 и PostgreSQL используют отдельные базы данных, поэтому данные между ними автоматически не переносятся.

## API

Общий префикс всех API-методов: `/property-view`.

| Метод | Эндпоинт | Описание |
|---|---|---|
| GET | `/hotels` | Получение списка отелей |
| GET | `/hotels/{id}` | Получение подробной информации об отеле |
| GET | `/search` | Поиск отелей по параметрам |
| POST | `/hotels` | Создание нового отеля |
| POST | `/hotels/{id}/amenities` | Добавление удобств отелю |
| GET | `/histogram/{param}` | Получение гистограммы отелей |

### Поиск отелей

Поддерживаются следующие параметры поиска:

- `name` — название отеля;
- `brand` — бренд;
- `city` — город;
- `country` — страна;
- `amenities` — удобства.

Параметры можно комбинировать.

Пример:

`GET /property-view/search?city=Minsk&brand=Hilton`

### Гистограммы

Поддерживаются следующие параметры группировки:

- `brand` — по брендам;
- `city` — по городам;
- `country` — по странам;
- `amenities` — по удобствам.

Пример:

`GET /property-view/histogram/brand`

## Swagger / OpenAPI

Документация API доступна после запуска приложения:

`http://localhost:8092/swagger-ui/index.html`

Swagger UI позволяет просматривать эндпоинты и отправлять запросы непосредственно из браузера.

## База данных и миграции

Для управления структурой базы данных используется Liquibase.

Миграции находятся в:

`src/main/resources/db/changelog/db.changelog-master.yaml`

Для H2 и PostgreSQL используется единый набор миграций.

Конфигурации баз данных:

- `application.yaml` — настройки H2 по умолчанию;
- `application-postgres.yaml` — настройки PostgreSQL.

## Архитектура проекта

Проект разделён на следующие слои:

- `controller` — обработка HTTP-запросов;
- `service` — бизнес-логика приложения;
- `repository` — взаимодействие с базой данных;
- `entity` — сущности базы данных;
- `dto` — объекты передачи данных;
- `mapper` — преобразование сущностей в DTO и обратно;
- `exception` — обработка исключений.

## Тестирование

Для запуска автоматических тестов выполните:

```bash
mvn clean test
```

Тесты используют H2 и не требуют запущенного PostgreSQL.

Для сборки проекта:

```bash
mvn clean package
```

## Структура проекта

```text
property-view/
├── src/
│   ├── main/
│   │   ├── java/com/propertyview/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── db/changelog/
│   │       ├── application.yaml
│   │       └── application-postgres.yaml
│   └── test/
├── docker-compose.yml
├── pom.xml
├── README.md
└── .gitignore
```
