# Todo List — Spring Security (модуль 17)

У цьому модулі я додав до застосунку для нотаток вхід через Spring Security. Коли користувач відкриває [список нотаток](http://127.0.0.1:8081/note/list), Spring Security спочатку показує форму входу. Після входу можна переглядати, редагувати й видаляти нотатки.

## Запуск у Windows

Потрібен JDK 25. У гілці `module-17-spring-security` відкрийте PowerShell у корені проєкту. Gradle Wrapper уже є в репозиторії.

```powershell
.\gradlew.bat clean build
.\gradlew.bat bootRun
```

Відкрийте [http://127.0.0.1:8081/note/list](http://127.0.0.1:8081/note/list) у приватному вікні браузера. Для звичайного запуску введіть логін `user` і пароль `default`.

## Як перевірити обидва способи входу

| Профіль | Де зберігається користувач | Логін | Пароль |
| --- | --- | --- | --- |
| `default` | В оперативній пам’яті | `user` | `default` |
| `jdbc` | У базі H2 | `user` | `jdbcDefault` |

Ці дані призначені лише для локальної перевірки навчального проєкту. Сервер слухає адресу `127.0.0.1` на порту `8081`.

### Звичайний вхід

Під час запуску без додаткових параметрів Spring Boot завантажує [application-default.properties](src/main/resources/application-default.properties). Пароль `wrong` має викликати повідомлення `Invalid credentials`, а з паролем `default` має відкритися список нотаток.

### Вхід через JDBC

Зупиніть попередній запуск клавішами `Ctrl + C` і виконайте команду.

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=jdbc"
```

Закрийте попередні приватні вікна й відкрийте [список нотаток](http://127.0.0.1:8081/note/list) у новому приватному вікні. Для користувача `user` пароль `default` має бути відхилений, а `jdbcDefault` має відкрити список.

У цьому профілі [JdbcSecurityConfig](src/main/java/com/example/todolist/config/JdbcSecurityConfig.java) створює `JdbcUserDetailsManager`. Він отримує дані користувача з таблиці `users`, а його роль — із таблиці `authorities`.

### Як повторити перевірку зі згенерованим паролем

Для першого завдання я перевірив вхід із паролем, який Spring Boot вивів у консоль. Щоб повторити цей сценарій без зміни файлів, зупиніть застосунок і запустіть його з назвою профілю, для якої немає окремих налаштувань.

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=generated"
```

За такого запуску налаштування `default` та конфігурація `jdbc` не активуються. Для входу використайте логін `user` і пароль із рядка `Using generated security password` поточного запуску.

## Дані та міграції

Усі режими використовують ту саму файлову базу H2. Нотатки зберігаються після перезапуску. Каталог `data/` із локальною базою виключено з Git.

| Міграція Flyway | Зміни в базі |
| --- | --- |
| [V1](src/main/resources/db/migration/V1__create_note_table.sql) | Створює таблицю `note`. |
| [V2](src/main/resources/db/migration/V2__insert_demo_notes.sql) | Додає три початкові нотатки. |
| [V3](src/main/resources/db/migration/V3__create_security_tables.sql) | Створює таблиці `users` і `authorities`, додає користувача `user` із хешем пароля BCrypt та роллю `ROLE_USER`. |

Flyway застосовує кожну міграцію один раз для конкретної бази. Якщо база залишилася з модуля 16, Flyway виконає лише V3.

## Автоматичні тести

Команда `clean build` запускає [тести застосунку](src/test/java/com/example/todolist/TodolistApplicationTests.java) на окремій базі H2 в оперативній пам’яті. Вони перевіряють запуск Spring, операції з нотатками й обробку відсутніх ID. Вхід в обох профілях я перевірив окремо в браузері.

Щоб переглянути звіт після збірки, виконайте команду в PowerShell.

```powershell
Invoke-Item .\build\reports\tests\test\index.html
```
