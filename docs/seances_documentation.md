## Moduł seansów (`Seance`)

Moduł umożliwia dodawanie, edycję oraz wyszukiwanie seansów filmowych (repertuaru) z kontrolą kolizji czasowych w salach kinowych oraz filtrowaniem według daty, filmu i sali.

### Endpointy REST API

| Metoda | Endpoint | Uprawnienia | Opis |
| :--- | :--- | :--- | :--- |
| `GET` | `/seances` | Publiczny | Lista seansów z opcjonalnym filtrowaniem według dnia, zakresu dat, filmu lub sali |
| `POST` | `/seances` | `ADMIN`, `MANAGER` | Dodanie nowego seansu z weryfikacją istnienia filmu i kolizji w sali |
| `PUT` | `/seances/{id}` | `ADMIN`, `MANAGER` | Edycja danych istniejącego seansu z ponowną kontrolą kolizji w sali |

### Parametry filtrowania (`GET /seances`)

Wszystkie parametry filtrowania są opcjonalne.

| Parametr | Typ | Opis |
| :--- | :--- | :--- |
| `date` | `LocalDate` | Pojedynczy dzień (`YYYY-MM-DD`) |
| `from` | `LocalDate` | Początek zakresu dat (`YYYY-MM-DD`), przeliczany na początek dnia (`00:00:00`). |
| `to` | `LocalDate` | Koniec zakresu dat (`YYYY-MM-DD`), przeliczany na początek kolejnego dnia. |
| `filmId` | `Long` | Identyfikator filmu. |
| `roomId` | `Long` | Identyfikator sali kinowej. |


### Reguły biznesowe i walidacja

- **Kontrola kolizji czasowych:** Przy dodawaniu i edycji seansu sprawdzane są pozostałe seanse w tej samej sali. Czas trwania seansu wyliczany jest na podstawie `startDate` oraz długości filmu (`timeOfPlanMin`). Jeśli przedziały czasowe się nakładają (`newStart < existingEnd && existingStart < newEnd`), operacja jest odrzucana z kodem `409 Conflict`. Przy edycji seans nie koliduje sam ze sobą.
- **Weryfikacja istnienia zasobów:**
  - Podczas dodawania seansu sprawdzane jest istnienie filmu w bazie (brak zwraca `404 Not Found`).
  - Podczas edycji sprawdzane jest istnienie aktualizowanego seansu (brak zwraca `404 Not Found`).
- **Zasady filtrowania po dacie:**
  - Parametr `date` nie może być łączony z parametrami `from` ani `to` (`400 Bad Request`).
  - Data początkowa `from` nie może być późniejsza niż data końcowa `to` (`400 Bad Request`).
  - Zarówno dla `date`, jak i dla `to` górna granica zakresu ustawiana jest na początek następnego dnia (`plusDays(1).atStartOfDay()`), a zapytanie JPQL używa ostrej nierówności `< :toDateExclusive`, dzięki czemu cały wskazany dzień końcowy jest wliczany bez obejmowania północy dnia następnego.

### Kody odpowiedzi HTTP

- `200 OK` – poprawny odczyt lub edycja seansu.
- `201 Created` – poprawne utworzenie seansu.
- `400 Bad Request` – niepoprawne parametry filtrowania dat (łączenie `date` z `from`/`to` lub `from > to`).
- `401 Unauthorized` – brak poprawnego uwierzytelnienia przy operacjach zapisu.
- `403 Forbidden` – brak wymaganych uprawnień (`ADMIN` lub `MANAGER`).
- `404 Not Found` – nieistniejący film (przy dodawaniu) lub seans (przy edycji).
- `409 Conflict` – kolizja czasowa z innym seansem w tej samej sali.
