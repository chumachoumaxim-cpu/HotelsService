# Hotels Service

**Hotels Service** — production-ready REST API для управления каталогом отелей на **Java 21** и **Spring Boot 3.4.5**.

Сервис реализует полный цикл работы с отелями: получение списка и детальной карточки, многопараметрический поиск с комбинированием фильтров, создание новых записей, управление удобствами и аналитические гистограммы. Архитектура построена на принципах расширяемости — паттерн **Strategy** для аналитики позволяет добавить новый параметр группировки одной строкой, **JPA Specifications** обеспечивают динамические запросы без написания JPQL, а **Liquibase** с разделением DDL/DML и поддержкой контекстов гарантирует безопасное версионирование схемы. Переключение между **H2, MySQL и PostgreSQL** — одна строка в конфиге. Все ошибки возвращаются в формате **RFC 9457 Problem Detail** со структурированным списком нарушений валидации и **Correlation ID** для сквозной трассировки запросов в логах.

---

## Содержание

- [Стек](#стек)
- [Быстрый старт](#быстрый-старт)
- [Конфигурация](#конфигурация)
- [Переключение базы данных](#переключение-базы-данных)
- [Docker](#docker)
- [API](#api)
- [Обработка ошибок](#обработка-ошибок)
- [Структура проекта](#структура-проекта)
- [Миграции](#миграции)
- [Безопасность](#безопасность)
- [Тесты](#тесты)

---

## Стек

| Технология         | Версия | Назначение                        |
|--------------------|--------|-----------------------------------|
| Java               | 21     | Язык разработки                   |
| Spring Boot        | 3.4.5  | Основной фреймворк                |
| Spring Data JPA    | —      | Работа с базой данных             |
| Spring Security    | —      | HTTP-заголовки безопасности       |
| Liquibase          | —      | Версионирование схемы БД          |
| H2                 | —      | In-memory БД для разработки       |
| MySQL / PostgreSQL | —      | БД для production                 |
| MapStruct          | 1.6.3  | Маппинг entity ↔ DTO              |
| Lombok             | —      | Сокращение boilerplate            |
| SpringDoc OpenAPI  | 2.8.8  | Swagger UI / OpenAPI-спецификация |
| Maven              | —      | Сборка проекта                    |

---

## Быстрый старт

**Требования:** Java 21+, Maven 3.8+

```bash
mvn spring-boot:run
```

| Ресурс       | URL                                   |
|--------------|---------------------------------------|
| Swagger UI   | http://localhost:8092/swagger-ui.html |
| OpenAPI JSON | http://localhost:8092/api-docs        |
| OpenAPI YAML | http://localhost:8092/api-docs.yaml   |
| H2 Console   | http://localhost:8092/h2-console      |

H2 Console: JDBC URL `jdbc:h2:mem:hotelsdb`, user `sa`, password пустой.

---

## Конфигурация

`src/main/resources/application.properties`:

```properties
server.port=8092
spring.profiles.active=h2   # h2 | mysql | postgres
```

---

## Переключение базы данных

Изменить `spring.profiles.active` в `application.properties`.

### H2 — по умолчанию

Тестовые данные загружаются автоматически (Liquibase context `seed`).

### MySQL

```properties
spring.profiles.active=mysql
```

`application-mysql.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotelsdb
spring.datasource.username=root
spring.datasource.password=password
```

### PostgreSQL

```properties
spring.profiles.active=postgres
```

`application-postgres.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hotelsdb
spring.datasource.username=postgres
spring.datasource.password=password
```

Для загрузки тестовых данных на MySQL/PostgreSQL:
```properties
spring.liquibase.contexts=seed
```

---

## Docker

```bash
# H2
docker compose --profile h2 up

# PostgreSQL
docker compose --profile postgres up

# MySQL
docker compose --profile mysql up
```

Или собрать образ вручную:
```bash
docker build -t hotels-service .
docker run -p 8092:8092 hotels-service
```

---

## API

Все эндпоинты имеют префикс `/property-view`.

### GET /property-view/hotels

Краткая информация по всем отелям.

```json
[
  {
    "id": 1,
    "name": "DoubleTree by Hilton Minsk",
    "description": "...",
    "address": "9 Pobediteley Avenue, Minsk, 220004, Belarus",
    "phone": "+375 17 309-80-00"
  }
]
```

---

### GET /property-view/hotels/{id}

Полная информация по отелю. `404` если не найден.

```json
{
  "id": 1,
  "name": "DoubleTree by Hilton Minsk",
  "description": "...",
  "brand": "Hilton",
  "address": {
    "houseNumber": 9,
    "street": "Pobediteley Avenue",
    "city": "Minsk",
    "country": "Belarus",
    "postCode": "220004"
  },
  "contacts": {
    "phone": "+375 17 309-80-00",
    "email": "doubletreeminsk.info@hilton.com"
  },
  "arrivalTime": {
    "checkIn": "14:00",
    "checkOut": "12:00"
  },
  "amenities": ["Business center", "Fitness center", "Free WiFi", "Free parking"]
}
```

---

### GET /property-view/search

Поиск по фильтрам. Все параметры опциональны и комбинируются.

| Параметр    | Тип            | Описание                         |
|-------------|----------------|----------------------------------|
| `name`      | String         | Частичное совпадение по названию |
| `brand`     | String         | Частичное совпадение по бренду   |
| `city`      | String         | Фильтр по городу                 |
| `country`   | String         | Фильтр по стране                 |
| `amenities` | List\<String\> | Один или несколько amenity       |

```
GET /property-view/search?city=Minsk&amenities=Free WiFi,Fitness center
```

Ответ — список в формате `GET /hotels`.

---

### POST /property-view/hotels

Создание отеля. `description` и `arrivalTime` — необязательны.

```json
{
  "name": "DoubleTree by Hilton Minsk",
  "brand": "Hilton",
  "address": {
    "houseNumber": 9,
    "street": "Pobediteley Avenue",
    "city": "Minsk",
    "country": "Belarus",
    "postCode": "220004"
  },
  "contacts": {
    "phone": "+375 17 309-80-00",
    "email": "doubletreeminsk.info@hilton.com"
  }
}
```

`201 Created` — краткая информация о созданном отеле.

---

### POST /property-view/hotels/{id}/amenities

Добавление удобств к отелю. Несуществующие создаются автоматически.

```json
["Free parking", "Free WiFi", "Fitness center", "Room service"]
```

`200 OK` — полная информация об отеле с обновлённым списком.

---

### GET /property-view/histogram/{param}

Количество отелей по каждому значению параметра.

Допустимые значения `param`: `brand`, `city`, `country`, `amenities`.

```
GET /property-view/histogram/city
```
```json
{ "Minsk": 2, "Moscow": 2, "Mogilev": 1 }
```

```
GET /property-view/histogram/amenities
```
```json
{ "Free WiFi": 5, "Free parking": 3, "Fitness center": 2 }
```

---

## Обработка ошибок

Все ошибки возвращаются в формате [RFC 9457 Problem Detail](https://www.rfc-editor.org/rfc/rfc9457). Каждый ответ содержит `correlationId` для связи с логами.

```json
{
  "type": "https://hotels-service/errors/hotel-not-found",
  "status": 404,
  "detail": "Hotel not found with id: 99",
  "errorCode": "HOTEL_NOT_FOUND",
  "correlationId": "a3f2c1d4-...",
  "hotelId": 99
}
```

Ошибки валидации содержат список нарушений по полям:

```json
{
  "type": "https://hotels-service/errors/validation-failed",
  "status": 400,
  "detail": "Request validation failed",
  "errorCode": "VALIDATION_FAILED",
  "violations": [
    { "field": "name",           "message": "must not be blank" },
    { "field": "contacts.email", "message": "must be a well-formed email address" }
  ]
}
```

| `errorCode`          | HTTP | Описание                                  |
|----------------------|------|-------------------------------------------|
| `HOTEL_NOT_FOUND`    | 404  | Отель с указанным ID не найден            |
| `VALIDATION_FAILED`  | 400  | Нарушение валидации полей запроса         |
| `INVALID_PARAMETER`  | 400  | Неизвестный параметр                      |
| `MALFORMED_REQUEST`  | 400  | Невалидный или отсутствующий JSON         |
| `METHOD_NOT_ALLOWED` | 405  | HTTP-метод не поддерживается              |
| `INTERNAL_ERROR`     | 500  | Непредвиденная внутренняя ошибка          |

---

## Структура проекта

```
src/main/java/org/chumachou/hotelsservice/
├── config/
│   ├── HistogramConfig.java          # Регистрация стратегий гистограмм
│   ├── OpenApiConfig.java            # Swagger / OpenAPI
│   └── SecurityConfig.java           # HTTP Security заголовки
├── controller/
│   ├── ApiRoutes.java                # Константы путей
│   └── HotelController.java
├── dto/
│   ├── request/CreateHotelRequest.java
│   ├── response/
│   │   ├── HotelDetailResponse.java
│   │   └── HotelShortResponse.java
│   └── shared/
│       ├── AddressDto.java
│       ├── ArrivalTimeDto.java
│       └── ContactsDto.java
├── entity/
│   ├── Hotel.java
│   ├── Amenity.java
│   ├── Address.java                  # @Embeddable
│   ├── Contacts.java                 # @Embeddable
│   └── ArrivalTime.java              # @Embeddable
├── exception/
│   ├── ApplicationException.java     # Базовый класс
│   ├── HotelNotFoundException.java
│   ├── InvalidHistogramParamException.java
│   ├── handler/GlobalExceptionHandler.java
│   └── model/
│       ├── ErrorCode.java
│       ├── ErrorType.java
│       └── ValidationViolation.java
├── filter/
│   ├── CorrelationIdFilter.java      # Сквозная трассировка запросов
│   └── RequestLoggingFilter.java     # Логирование HTTP-запросов
├── mapper/HotelMapper.java           # MapStruct
├── repository/
│   ├── HotelRepository.java
│   ├── AmenityRepository.java
│   └── spec/HotelSpecification.java  # JPA Specifications
└── service/
    ├── HotelService.java             # Интерфейс
    ├── AmenityService.java           # Интерфейс
    ├── impl/
    │   ├── HotelServiceImpl.java
    │   └── AmenityServiceImpl.java
    └── histogram/
        ├── HistogramStrategy.java    # Интерфейс (Strategy)
        ├── HistogramParam.java       # Константы параметров
        └── impl/
            ├── FieldHistogramStrategy.java
            ├── AmenitiesHistogramStrategy.java
            └── HistogramStrategyRegistry.java
```

---

## Миграции

Управляются через Liquibase. DDL и DML разделены.

```
db/changelog/
├── db.changelog-master.xml
└── changes/
    ├── ddl/
    │   ├── 001-create-hotel.xml
    │   ├── 002-create-amenity.xml
    │   ├── 003-create-hotel-amenity.xml
    │   └── 004-add-indexes.xml
    └── dml/                          # context=seed
        ├── 001-insert-amenities.xml
        ├── 002-insert-hotels.xml
        └── 003-insert-hotel-amenities.xml
```

DDL выполняется всегда. DML — только при `spring.liquibase.contexts=seed` (включено в профиле H2). Каждый `changeSet` содержит `<rollback>`.

---

## Безопасность

### HTTP-заголовки

| Заголовок                   | Значение           | Защита от                   |
|-----------------------------|--------------------|-----------------------------|
| `X-Content-Type-Options`    | `nosniff`          | MIME-sniffing               |
| `X-Frame-Options`           | `SAMEORIGIN`       | Clickjacking                |
| `X-XSS-Protection`          | `1; mode=block`    | XSS                         |
| `Strict-Transport-Security` | `max-age=31536000` | Принудительный HTTPS        |
| `Referrer-Policy`           | `no-referrer`      | Утечки URL                  |
| `Permissions-Policy`        | запрет geo/mic/cam | Злоупотребление browser API |

### Валидация входных данных

- Строковые поля ограничены по длине (`@Size`)
- Номер дома: 1–99999 (`@Min`, `@Max`)
- Время: формат `HH:mm` (`@Pattern`)
- Телефон и email: проверка формата
- Список amenities: не более 50 элементов

### Защита от LIKE-инъекций

Спецсимволы `%`, `_`, `\` в поисковых запросах экранируются перед подстановкой в `LIKE`.

### Correlation ID

Каждый запрос получает уникальный `X-Correlation-ID` (из заголовка запроса или генерируется автоматически). ID присутствует в логах и в каждом ответе об ошибке.

---

## Тесты

```bash
mvn test
```

| Класс                           | Тип         | Описание                                    |
|---------------------------------|-------------|---------------------------------------------|
| `HotelControllerTest`           | Unit        | MockMvc — все эндпоинты и сценарии ошибок   |
| `HotelServiceIntegrationTest`   | Integration | Полный цикл через H2                        |
| `HotelsServiceApplicationTests` | Smoke       | Загрузка Spring-контекста                   |
