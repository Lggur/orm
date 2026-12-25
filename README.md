# Учебная платформа

Веб-приложение для работы с курсами, уроками, домашними заданиями и тестами. Стек проекта — Java 17+, Spring Boot, Spring Data JPA, Hibernate, PostgreSQL и Maven Wrapper.

## Запуск через Docker Compose

Установите Docker с Compose. В корне проекта создайте локальный файл `.env` и укажите пароль PostgreSQL.

```dotenv
DB_PASSWORD=ваш_локальный_пароль
```

```bash
docker compose up --build
```

Интерфейс и API доступны на [localhost:8080](http://localhost:8080). Compose включает профили `dev,demo`, открывает порт только на локальном компьютере и сохраняет данные PostgreSQL в томе `database`. Чтобы запуститься без демонстрационного наполнения, задайте `SPRING_PROFILES_ACTIVE=dev` в `.env`.

## Запуск с установленной PostgreSQL

Создайте базу `platform` и пользователя, который может создавать в ней таблицы. Укажите его учётные данные в окружении. Maven Wrapper загрузит Maven при первом запуске.

```bash
export DB_URL=jdbc:postgresql://localhost:5432/platform
export DB_USER=platform
read -rs DB_PASSWORD
export DB_PASSWORD
SPRING_PROFILES_ACTIVE=dev,demo ./mvnw spring-boot:run
```

На Windows используйте `mvnw.cmd` и настройте переменные окружения в используемой оболочке. Профиль `dev` включается по умолчанию и обновляет схему через Hibernate. Профиль `demo` при первом запуске добавляет курс «Основы Hibernate», преподавателя и двух студентов. Признак загрузки — наличие пользователя `teacher@example.test`.

## Демонстрация

1. Откройте курс «Основы Hibernate». В нём два модуля, уроки, ссылка на справочник, задание и тест.
2. Выберите Илью Крылова. Он записан на курс и получил оценку за задание. Откройте задание, чтобы увидеть балл и отзыв преподавателя.
3. Выберите Марию Орлову, запишитесь на курс, отправьте решение и пройдите тест модуля. Сохранённый балл будет доступен в API.
4. Для просмотра списка студентов или проверки решений используйте API. Идентификаторы можно получить из `GET /api/users`, `GET /api/courses` и структуры конкретного курса.

Интерфейс рассчитан на учебный локальный запуск. Действующий пользователь передаётся как идентификатор в запросе. Проверки ролей и принадлежности к курсу выполняются в сервисах, аутентификация в проекте отсутствует.

## REST API

Все пути в таблице начинаются с `/api`. Запросы с телом принимают JSON. Обычное создание возвращает `201`, удаление и отписка — `204`. Ошибки возвращаются в формате Problem Details с сообщением на русском и кодом `400`, `404` или `409`.

| Метод и путь | Назначение | Тело или параметр |
| --- | --- | --- |
| GET, POST `/users` | Список, регистрация | `name, email, role` |
| GET, PUT, DELETE `/users/{id}` | Просмотр, изменение, удаление | PUT — те же поля, роль сохраняется |
| GET, PUT, DELETE `/users/{id}/profile` | Профиль | PUT — `bio, avatarUrl` |
| GET, POST `/categories`, `/tags` | Списки и создание | `name` |
| PUT, DELETE `/categories/{id}`, `/tags/{id}` | Управление справочниками | PUT — `name` |
| GET, POST `/courses` | Каталог и создание курса | `title, description, teacherId, categoryId, tagIds` |
| GET, PUT, DELETE `/courses/{id}` | Структура и управление курсом | PUT — поля создания курса |
| POST `/courses/{id}/modules` | Добавление модуля | `title, position` |
| GET, PUT, DELETE `/modules/{id}` | Управление модулем | PUT — поля создания модуля |
| POST `/modules/{id}/lessons` | Добавление урока | `title, position, content` |
| GET, PUT, DELETE `/lessons/{id}` | Управление уроком | PUT — поля создания урока |
| POST `/lessons/{id}/materials` | Добавление ссылки на материал | `title, url` |
| GET, PUT, DELETE `/materials/{id}` | Управление материалом | PUT — поля создания материала |
| POST, DELETE `/courses/{id}/enroll` | Запись и отписка | `?user={studentId}` |
| GET `/courses/{id}/students`, `/users/{id}/courses` | Студенты курса и курсы пользователя | |
| GET `/courses/{id}/reviews` | Отзывы курса | |
| PUT, DELETE `/courses/{id}/reviews/{studentId}` | Создание, обновление и удаление отзыва | PUT — `rating, comment` |
| POST `/lessons/{id}/assignments` | Создание задания | `teacherId, title, description, maxScore, dueAt` |
| GET, PUT, DELETE `/assignments/{id}` | Управление заданием | PUT — поля создания задания. DELETE — `?teacherId={id}` |
| POST `/assignments/{id}/submit` | Сдача работы | `studentId, content` |
| PUT `/submissions/{id}/grade` | Оценка работы | `teacherId, score, feedback` |
| GET `/assignments/{id}/submissions` | Работы по заданию | |
| GET `/users/{id}/assignments`, `/users/{id}/submissions` | Задания по курсам студента и его работы | |
| POST `/modules/{id}/quiz` | Создание теста для модуля | `title, questions` |
| GET, PUT, DELETE `/quizzes/{id}` | Тест и управление им | PUT — поля создания теста |
| GET, POST `/quizzes/{id}/attempts` | Результаты и новая попытка | POST — `studentId, answers` |
| GET `/users/{id}/quiz-results` | Результаты тестов студента | |

Роли пользователей — `TEACHER`, `STUDENT`, `ADMIN`. `dueAt` — необязательная строка ISO 8601, например `2030-06-01T18:00:00Z`. Максимальный балл задания фиксируется при создании. В тесте каждый вопрос даёт один балл за точное совпадение выбранных вариантов с ключом. Тест можно обновлять до первой сохранённой попытки.

Пример создания теста с одним вопросом.

```json
{
  "title": "Отображение сущности",
  "questions": [
    {
      "text": "Какая аннотация обозначает первичный ключ?",
      "type": "SINGLE_CHOICE",
      "options": [
        {"text": "@Id", "correct": true},
        {"text": "@Column", "correct": false}
      ]
    }
  ]
}
```

Для множественного выбора используется `MULTIPLE_CHOICE`. Получите идентификаторы вопроса и вариантов через `GET /api/quizzes/{id}`. Если идентификатор вопроса равен 7, а выбранного варианта — 19, тело попытки выглядит так.

```json
{"studentId": 2, "answers": {"7": [19]}}
```

## Модель и слои

```mermaid
erDiagram
    USER ||--o| PROFILE : "имеет"
    USER ||--o{ COURSE : "ведёт"
    CATEGORY ||--o{ COURSE : "объединяет"
    COURSE }o--o{ TAG : "помечен"
    USER ||--o{ ENROLLMENT : "записывается"
    COURSE ||--o{ ENROLLMENT : "принимает"
    COURSE ||--o{ COURSE_MODULE : "содержит"
    COURSE_MODULE ||--o{ LESSON : "содержит"
    LESSON ||--o{ MATERIAL : "предлагает"
    LESSON ||--o{ ASSIGNMENT : "предлагает"
    ASSIGNMENT ||--o{ SUBMISSION : "принимает"
    USER ||--o{ SUBMISSION : "сдаёт"
    COURSE_MODULE ||--o| QUIZ : "проверяет"
    QUIZ ||--o{ QUESTION : "содержит"
    QUESTION ||--o{ ANSWER_OPTION : "предлагает"
    QUIZ ||--o{ QUIZ_SUBMISSION : "сохраняет"
    USER ||--o{ QUIZ_SUBMISSION : "проходит"
    USER ||--o{ COURSE_REVIEW : "оставляет"
    COURSE ||--o{ COURSE_REVIEW : "получает"
```

- `entity` — 16 JPA-сущностей. `Enrollment` моделирует связь студента с курсом и хранит дату записи. Дополнительная таблица `course_tag` связывает курсы и теги.
- `repository` — по одному `JpaRepository` на сущность. Уникальность записи, решения и отзыва обеспечивается составными ограничениями базы. У тега, категории и пользователя свои уникальные поля.
- `service` и `dto` — сценарии и преобразование данных внутри транзакций. Коллекции загружаются лениво, `open-in-view` выключен. Если получить курс напрямую из репозитория и обратиться к незагруженным модулям после закрытия транзакции, Hibernate вернёт `LazyInitializationException`. `CourseService.get` строит DTO со структурой в открытой транзакции.
- `web` и `static` — REST-контроллеры, обработчик ошибок и пользовательский интерфейс.

При удалении курса каскадно удаляются записи, отзывы и структура курса вместе с работами и результатами. Общие категории, теги и пользователи сохраняются. Внешние ключи запрещают удалять используемые справочники и пользователей с зависимыми данными.

## Тестирование

```bash
./mvnw -B verify
```

По умолчанию профиль `test` создаёт схему в H2 в режиме совместимости с PostgreSQL. Для прогона на PostgreSQL выделите отдельную пустую тестовую базу. Профиль `test` создаёт и удаляет таблицы в конце прогона.

```bash
export TEST_DB_URL=jdbc:postgresql://localhost:5432/platform_test
export TEST_DB_USER=platform_test
read -rs TEST_DB_PASSWORD
export TEST_DB_PASSWORD
./mvnw -B test
```

Проверяются создание таблиц, CRUD, каскадное сохранение и удаление, ограничения внешних ключей, ленивые коллекции, запись на курс, сдача и оценивание, подсчёт результата теста и ответы REST API. GitHub Actions запускает проверки с обеими СУБД при отправке коммита и открытии запроса на слияние.

### Результаты проверки

| Среда | Тесты | Ошибки | Пропуски |
| --- | ---: | ---: | ---: |
| H2 | 25 | 0 | 0 |
| PostgreSQL 17 | 25 | 0 | 0 |

В каждом прогоне выполнено 8 модульных и 17 интеграционных тестов. Из свежей локальной копии репозитория собран и запущен JAR с PostgreSQL и профилем `demo`. В браузере с шириной окна 390 пикселей проверены запись на курс, отправка работы и прохождение теста. Решение и результат подтверждены отдельными запросами к API.
