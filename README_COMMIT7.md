# Commit 7 (frontend UX + polish)

## Что сделано
- Убраны "ручные" вводы `ownerId/spotId/carId`:
  - Cars: выбор владельца через remote-search Select (по ФИО).
  - Bookings: выбор места и авто через remote-search Select (по коду/адресу и по номеру/владельцу).
- Небольшая полировка таблиц/ошибок:
  - единый notify helper
  - форматирование дат/пустых значений
  - stripe таблицы

## Как применить
Скопируй файлы из архива поверх существующих в проекте.

Ключевые файлы:
- `frontend/vite.config.ts` (alias без import.meta)
- `frontend/src/pages/tabs/CarsTab.vue`
- `frontend/src/pages/tabs/BookingsTable.vue`
- `frontend/src/pages/tabs/OwnersTab.vue`
- `frontend/src/ui/notify.ts`
- `frontend/src/utils/format.ts`
- `frontend/src/composables/useDebounced.ts`

Запуск:
```bash
cd frontend
npm run dev
```
