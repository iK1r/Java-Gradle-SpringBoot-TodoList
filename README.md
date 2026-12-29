# Todo List · Модуль 18 · REST API для нотаток

У гілці `module-18-rest-api` можна створювати, переглядати, оновлювати й видаляти нотатки через HTTP. API повертає дані у форматі JSON. REST-контролер і сторінки Thymeleaf працюють з одними й тими самими нотатками через `NoteService`.

Застосунок використовує Spring Boot 4, Spring MVC, Spring Data JPA, Jakarta Validation, H2 та Flyway.

## Як контролери працюють із нотатками

- [NoteRequest](src/main/java/com/example/todolist/dto/NoteRequest.java) містить назву та текст для створення чи оновлення нотатки.
- [NoteService](src/main/java/com/example/todolist/service/NoteService.java) працює з JPA-сутностями через репозиторій і повертає [NoteResponseDto](src/main/java/com/example/todolist/dto/NoteResponseDto.java) з полями `id`, `title` та `content`. Цей об’єкт використовують REST API та сторінки Thymeleaf.
- [GlobalExceptionHandler](src/main/java/com/example/todolist/exception/GlobalExceptionHandler.java) обробляє помилки REST-запитів і повертає JSON з полем `error` та HTTP-статусом `400` або `404`.

## Запуск у Windows

Потрібен JDK 25. У корені проєкту відкрийте PowerShell і запустіть збірку та застосунок через Gradle Wrapper.

```powershell
.\gradlew.bat clean build
.\gradlew.bat bootRun
```

Після появи в консолі повідомлення `Started TodolistApplication` відкрийте [список нотаток у JSON](http://127.0.0.1:8081/api/notes) або [сторінку нотаток у браузері](http://127.0.0.1:8081/note/list). Застосунок слухає локальну адресу `127.0.0.1:8081`. У цій гілці вхід не потрібен.

## HTTP-запити

| Метод | Шлях | Дія | Успішна відповідь |
| --- | --- | --- | --- |
| GET | `/api/notes` | Переглянути всі нотатки | `200 OK` і масив нотаток |
| POST | `/api/notes` | Створити нотатку | `201 Created`, створена нотатка й заголовок `Location` |
| GET | `/api/notes/{id}` | Отримати нотатку за ID | `200 OK` і нотатка |
| PUT | `/api/notes/{id}` | Замінити назву й текст | `204 No Content` |
| DELETE | `/api/notes/{id}` | Видалити нотатку | `204 No Content` |

Для `POST` і `PUT` передайте заголовок `Content-Type: application/json` та обидва поля в тілі запиту.

```json
{
  "title": "Spring",
  "content": "Learn REST"
}
```

Під час створення база даних генерує `id`. Для наступних запитів використовуйте цей ідентифікатор із відповіді або шлях із заголовка `Location`.

## Валідація

| Поле | Правило |
| --- | --- |
| `title` | Обов’язкова назва до 100 символів |
| `content` | Обов’язковий текст до 1000 символів |
| `id` у шляху | Додатне ціле число |

Якщо поле відсутнє, порожнє, містить лише пробіли або перевищує обмеження довжини, API повертає `400 Bad Request`. Після відхиленого оновлення попередні дані зберігаються.

Запит `GET /api/notes/0` повертає `400 Bad Request` із повідомленням про недопустимий ID.

```json
{"error": "ID must be greater than 0"}
```

Якщо нотатки з указаним додатним ID немає, запити `GET`, `PUT` з коректним тілом і `DELETE` повертають `404 Not Found`.

## Як перевірити повний цикл у PowerShell

Залиште застосунок запущеним. У другому вікні PowerShell виконайте приклад, який створює тимчасову нотатку, читає її, змінює обидва поля, перевіряє результат і видаляє лише створену нотатку.

```powershell
$api = 'http://127.0.0.1:8081/api/notes'
$body = '{"title":"Spring","content":"Learn REST"}'
$note = Invoke-RestMethod -Method Post -Uri $api -ContentType 'application/json' -Body $body -ErrorAction Stop
$url = "$api/$($note.id)"

Invoke-RestMethod -Method Get -Uri $url

$update = '{"title":"Updated","content":"Done"}'
Invoke-RestMethod -Method Put -Uri $url -ContentType 'application/json' -Body $update
Invoke-RestMethod -Method Get -Uri $url

Invoke-RestMethod -Method Delete -Uri $url
```

Обидва запити `GET` мають повернути той самий ID. У першій відповіді назва буде `Spring`, у другій — `Updated`. Успішні `PUT` і `DELETE` повертають порожнє тіло відповіді.

## База даних і міграції

H2 зберігає дані в пам’яті за адресою `jdbc:h2:mem:todolist18`. Під час запуску Flyway виконує дві міграції.

1. [V1](src/main/resources/db/migration/V1__create_note_table.sql) створює таблицю `note` з полями `id`, `title` і `content`.
2. [V2](src/main/resources/db/migration/V2__insert_demo_notes.sql) додає три демонстраційні нотатки.

Щоб зупинити застосунок, натисніть `Ctrl+C`. Після перезапуску H2 знову міститиме тільки три демонстраційні нотатки.

## Тести

Команда `clean build` запускає 12 тестів JUnit. Для кожного класу тестів використовується окрема база H2 у пам’яті.

| Клас | Кількість | Що перевіряється |
| --- | ---: | --- |
| [TodolistApplicationTests](src/test/java/com/example/todolist/TodolistApplicationTests.java) | 5 | Запуск контексту, CRUD у сервісі та операції з відсутньою нотаткою |
| [NoteRestControllerTests](src/test/java/com/example/todolist/NoteRestControllerTests.java) | 7 | CRUD через MockMvc, заголовок `Location`, JSON відповідей і помилок, перевірка полів та ID, відхилення некоректного оновлення й редагування через HTML-форму |

Відкрити звіт Gradle після збірки можна з кореня проєкту.

```powershell
Invoke-Item .\build\reports\tests\test\index.html
```

Окремо в Postman перевірено 12 запитів до запущеного застосунку. Усі 17 перевірок пройшли успішно.
