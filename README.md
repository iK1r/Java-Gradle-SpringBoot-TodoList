# Todo List — Spring Boot

## Модуль 19 · Тести в GitHub Actions

[Java CI](.github/workflows/gradle-tests.yml) перевіряє кожен Pull Request у гілку `main`.
GitHub запускає тести під час відкриття або повторного відкриття PR, а також після нових комітів у його вихідній гілці.

На Ubuntu з Eclipse Temurin 25 Gradle Wrapper виконує `./gradlew test --no-daemon`.
Результат можна переглянути у вкладці **Checks** відповідного PR або в [GitHub Actions](https://github.com/iK1r/Java-Gradle-SpringBoot-TodoList/actions).
У завданні **Gradle tests (Java 25)** крок **Run tests** містить журнал Gradle, а **Show JUnit results** показує кількість тестів і помилок для кожного класу після успішного запуску.

| Клас | Тестів | Що перевіряє |
| --- | ---: | --- |
| [NoteServiceTest](src/test/java/com/example/todolist/NoteServiceTest.java) | 1 | Без запуску Spring перевіряє, що видалення однієї нотатки зберігає іншу без змін. |
| [TodolistApplicationTests](src/test/java/com/example/todolist/TodolistApplicationTests.java) | 6 | Перевіряє запуск Spring, CRUD, генерацію ID та обробку відсутніх нотаток. |

Для локальної перевірки всіх семи тестів у PowerShell потрібен JDK 25. Виконайте команди з кореня проєкту.

```powershell
.\gradlew.bat clean test
Invoke-Item .\build\reports\tests\test\index.html
```

## Модуль 14 · Сервіс нотаток

У цьому домашньому завданні я створив простий
проєкт для управління нотатками за допомогою Spring Boot.

## Використані технології

- Java 25 (Eclipse Temurin)
- Gradle 9.9.3
- Spring Boot 4.0.10
- Spring Core
- Dependency Injection
- Java Collections
- JUnit

## Що зроблено

- Створив Spring Boot проєкт через Spring Initializr.
- Створив клас Note з полями id, title та content.
- Реалізував клас NoteService з анотацією @Service.
- Додав усі необхідні CRUD-методи.
- Реалізував генерацію унікальних послідовних ID за допомогою AtomicLong.
- Додав обробку винятків для неіснуючих нотаток.
- Продемонстрував роботу Dependency Injection.
- Додав автоматичні тести.

## Структура проєкту

- model/Note.java — клас нотатки.
- service/NoteService.java — управління нотатками.
- demo/NoteDemo.java — демонстрація CRUD-операцій.
- TodolistApplication.java — запуск Spring Boot.
- TodolistApplicationTests.java — автоматичні тести.

## NoteService

У сервісі реалізовані такі методи:

- listAll() — отримання всіх нотаток;
- add(Note note) — створення нової нотатки;
- deleteById(long id) — видалення нотатки;
- update(Note note) — оновлення нотатки;
- getById(long id) — пошук нотатки за ID.

Для зберігання нотаток використовую HashMap.
Ідентифікатори генеруються послідовно за допомогою AtomicLong.
При створенні кожної нової нотатки лічильник збільшується на одиницю.
Ідентифікатори видалених нотаток не використовуються повторно
протягом роботи сервісу.

Якщо нотатку не знайдено, сервіс викидає
NoSuchElementException.

## Spring Core та Dependency Injection

Клас NoteService позначено анотацією @Service.

Для демонстрації роботи сервісу створив NoteDemo
з анотацією @Component.

Залежність NoteService передається через конструктор
за допомогою @Autowired.

Метод демонстрації запускається після ініціалізації
компонента завдяки анотації @PostConstruct.

## Як запустити проєкт

Для збірки проєкту та запуску тестів:

```powershell
.\gradlew.bat clean build
```

Для запуску програми:

```powershell
.\gradlew.bat bootRun
```

Для окремого запуску тестів:

```powershell
.\gradlew.bat test
```

## Результати тестування в модулі 14

- Запуск Spring та створення Bean — успішно.
- CRUD-операції — успішно.
- Генерація унікальних послідовних ID — успішно.
- Перевірка повторного використання видалених ID — успішно.
- Пошук неіснуючої нотатки — виняток.
- Оновлення неіснуючої нотатки — виняток.
- Видалення неіснуючої нотатки — виняток.

У модулі 14 пройшли всі 6 тестів.
Помилок: 0.
Пропущених тестів: 0.
Успішність: 100%.

BUILD SUCCESSFUL

## Особливості модуля 14

Відповідно до умов домашнього завдання
не підключав Spring MVC, Spring Data та Spring Security.

Клас Note не містить анотації @Entity.

Нотатки зберігаються в оперативній пам'яті
та зникають після завершення роботи програми.

Поточна реалізація розрахована на однопотокове
використання.

База даних та вебінтерфейс будуть додані
в наступних модулях.