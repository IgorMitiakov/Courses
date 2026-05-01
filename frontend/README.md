# CourseLab Frontend

Готовый Angular frontend для твоего backend-приложения с курсами.

## Что внутри

- каталог курсов
- фильтрация по категориям и поиску
- страница курса с уроками и заданиями
- регистрация и вход через JWT
- личный кабинет с прогрессом обучения
- автоматическая подстановка Bearer token в запросы

## Под какой backend сделан

Frontend настроен под backend на Spring Boot с базовым API:

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/users/me`
- `GET /api/categories`
- `GET /api/courses`
- `GET /api/courses/:id`
- `POST /api/courses/:id/enrollments`
- `GET /api/enrollments/me`
- `PATCH /api/enrollments/:id`

## Как запустить

### 1. Установи зависимости

```bash
npm install
```

### 2. Проверь API URL

Файл:

`src/environments/environment.ts`

По умолчанию там стоит:

```ts
apiUrl: 'http://localhost:8080/api'
```

Если backend у тебя работает на другом порту или домене, поменяй это значение.

### 3. Запусти frontend

```bash
npm start
```

После этого Angular dev server обычно поднимается на `http://localhost:4200`.

## Важно

В архив специально **не включены `node_modules` и `dist`**, чтобы проект нормально ставился на твоей системе без конфликтов платформы.

Если ты просто копируешь чужую папку `node_modules` между Windows / Linux / WSL, Angular может упасть на `esbuild`.
Поэтому правильный путь такой:

1. распаковать проект
2. выполнить `npm install`
3. выполнить `npm start`

## Демо-аккаунты backend

- `admin@courses.local` / `Password123!`
- `instructor@courses.local` / `Password123!`
- `student@courses.local` / `Password123!`
