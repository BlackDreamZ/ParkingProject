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