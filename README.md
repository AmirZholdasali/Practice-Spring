# First Practice: Books API

Spring Boot 4.1.1, Java 17, Maven, PostgreSQL, Flyway, Kafka.

## Что нужно для запуска

- Java 17
- Docker (для Kafka)
- PostgreSQL на `localhost:5434`, база `booksdb`, пользователь `postgres`
- пара RSA-ключей для JWT (`private.pem` и `public.pem`)

Таблицы создаёт Flyway при запуске приложения.

## 1. Запуск Kafka

Первый раз (создать и запустить контейнер):

```powershell
docker run -d --name kafka -p 9092:9092 apache/kafka:3.8.0
```

В следующие разы:

```powershell
docker start kafka
```

Topics `books.created` и `books.created-dlt` (по 3 partitions) приложение создаёт само.

## 2. Ключи JWT

Ключи лежат вне проекта и не попадают в Git. Если их ещё нет, выполните в пустой папке (например, `C:\jwt-keys`). Команда `openssl` есть, например, в Git for Windows. Существующие ключи эти команды перезапишут.

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl pkey -in private.pem -pubout -out public.pem
```

## 3. Переменные окружения и запуск

PowerShell, в папке проекта:

```powershell
$env:JWT_KEY_DIR="C:/jwt-keys"
$env:DB_PASSWORD="<пароль вашей базы>"
.\mvnw spring-boot:run
```

Приложение (профиль `dev`) работает на порту 8081.

Тесты (нужен работающий PostgreSQL, переменные окружения те же):

```powershell
.\mvnw test
```

## 4. Документация API

Swagger UI: http://localhost:8081/swagger-ui.html

Для защищённых методов: выполните `POST /api/auth/login`, скопируйте токен из ответа, нажмите **Authorize** и вставьте токен без слова `Bearer`. Пользователи `student` (роль STUDENT) и `admin` (роль ADMIN) создаются миграцией. Удалять книги может только ADMIN. Токен действует 15 минут.

## 5. Проверка Kafka

После `POST /books` приложение отправляет событие `BookCreated` в `books.created` (ключ: id книги). Consumer группы `book-audit` записывает его в таблицу `book_audit`. Повторное событие с тем же `eventId` пропускается.

Посмотреть события:

```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic books.created --from-beginning --property print.key=true
```

Отправить сообщение вручную:

```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic books.created --property parse.key=true --property "key.separator=|"
```

- **Дубликат:** введите `<id книги>|<JSON уже обработанного события>`. В логе приложения появится `Duplicate skipped`.
- **«Ядовитое» сообщение:** введите `99|this is not json`. Оно попадёт в dead-letter topic.

Посмотреть dead-letter topic:

```powershell
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic books.created-dlt --from-beginning --property print.key=true
```

Если ошибка происходит при обработке прочитанного сообщения, делается ещё 2 попытки с паузой 1 секунда, затем сообщение уходит в DLT. Нечитаемое сообщение уходит туда без повторов.

## 6. Устойчивый REST-клиент

`GET /books/{id}/info` обращается к Open Library.

- таймауты: соединение 1 с, ответ 2 с;
- retry: всего 3 попытки, паузы 200 и 400 мс (ошибки связи и 5xx);
- circuit breaker: после минимум 5 вызовов открывается при доле неудачных или медленных (дольше 1,5 с) от 50%, на 10 с;
- fallback: название книги из нашей базы, пустой список авторов, год `null`.

Демо сбоя: временно укажите в `application.properties` `app.openlibrary.base-url=http://localhost:9999` (на этом порту ничего не должно работать), перезапустите приложение и несколько раз подряд откройте http://localhost:8081/books/1/info. После демо верните `https://openlibrary.org`.

## Известное ограничение

Если после commit в базе приложение остановится или отправка в Kafka не удастся, книга сохранится, а событие может потеряться. Это решается паттерном transactional outbox, который здесь не реализован.

## Запуск через Docker Compose

Нужны Docker Desktop и RSA-ключи JWT (раздел «Ключи JWT»).

1. Скопируйте `.env.example` в `.env` и заполните значения.
2. `docker compose up --build -d`
3. API: http://localhost:8081/books, Swagger: http://localhost:8081/swagger-ui.html

Остановить: `docker compose down` (данные сохраняются; `down -v` удаляет базу).

Тесты при сборке образа пропускаются: им нужна работающая база.
