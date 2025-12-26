# Парковочное приложение

## Frontend (Vue 3 + Pinia + Vite + Element Plus)

### Установка зависимостей
```bash
cd frontend
npm i
```

### Запуск dev-сервера
```bash
cd frontend
npm run dev
```

По умолчанию фронт стартует на `http://localhost:5173`.

- API проксируется на backend через Vite proxy:
    - запросы на `/api/**` идут на `http://localhost:8080`

proxy в `vite.config.ts`

## Требования
- Docker + Docker Compose
- Java 17+ (рекомендуется)
- Maven 3.9+

## Запуск Postgres
Из корня проекта:
```bash
sudo docker compose up -d
```

Параметры БД (из docker-compose.yml):
- DB: `parking`
- User: `parking`
- Password: `parking`
- Host: `localhost`
- Port: `5432`

## Запуск backend
```bash
cd backend
mvn spring-boot:run
```

Проверка:
- `GET http://localhost:8080/api/health` → `{"status":"ok"}`

## Миграции
- Flyway включён: при старте backend схема БД создаётся автоматически из `backend/src/main/resources/db/migration`.
- Если БД уже была поднята с другим состоянием, проще удалить volume:
```bash
sudo docker compose down -v
sudo docker compose up -d
```

## API conventions
- Пагинация для list-эндпойнтов: query params `page` (0-based), `size`, `sort=field,asc|desc`.
- Ответ пагинации: `{ items, page, size, totalItems, totalPages }`.
- Ошибки API: единый формат `ApiError` (для 400/404/409/500).

## Endpoints (commit 5)
### Owners
- `GET /api/owners?query=...&page=0&size=20&sort=fullName,asc`
- `GET /api/owners/{id}`
- `POST /api/owners`
- `PUT /api/owners/{id}`
- `DELETE /api/owners/{id}`

### Cars
- `GET /api/cars?plate=...&owner=...&page=0&size=20&sort=plate,asc`
- `GET /api/cars/{id}`
- `POST /api/cars`
- `PUT /api/cars/{id}`
- `DELETE /api/cars/{id}`

### Parking spots
- `GET /api/spots?query=...&active=true&page=0&size=20&sort=code,asc`
- `GET /api/spots/{id}`
- `POST /api/spots`
- `PUT /api/spots/{id}`
- `DELETE /api/spots/{id}`

### Bookings
- `GET /api/bookings?plate=...&owner=...&active=...&paid=...&page=0&size=20&sort=startTs,desc`
- `POST /api/bookings` `{ "spotId": 1, "carId": 10 }`
- `POST /api/bookings/{id}/release`
- `POST /api/bookings/{id}/pay` `{ "paid": true }`

## Как обновить дамп бд
Из корня проекта:

```bash
chmod +x scripts/dump_db.sh
./scripts/dump_db.sh
```

Скрипт ожидает сервис `postgres` (как в docker-compose.yml) и креды:
- DB: `parking`
- USER: `parking`
- PASS: `parking`
