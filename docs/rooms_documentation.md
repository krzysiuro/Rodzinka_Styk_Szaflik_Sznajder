## Moduł sal kinowych (`Room`)

Moduł umożliwia zarządzanie salami kinowymi (CRUD), filtrowanie po typie i pojemności oraz automatyczne zasilenie bazy domyślnymi salami przy starcie aplikacji (`RoomInitializer`).

### Endpointy REST API

| Metoda | Endpoint | Uprawnienia | Opis |
| :--- | :--- | :--- | :--- |
| `GET` | `/rooms` | Publiczny | Lista wszystkich sal z opcjonalnym filtrowaniem (`type`, `minCapacity`, `maxCapacity`) |
| `GET` | `/rooms/{id}` | Publiczny | Szczegóły konkretnej sali (`404 Not Found`, jeśli nie istnieje) |
| `POST` | `/rooms` | `ADMIN`, `MANAGER` | Dodanie nowej sali z weryfikacją unikalności nazwy (`409 Conflict`) |
| `PUT` | `/rooms/{id}` | `ADMIN`, `MANAGER` | Edycja danych sali z weryfikacją unikalności nazwy (`409 Conflict`) |
| `DELETE` | `/rooms/{id}` | `ADMIN`, `MANAGER` | Usunięcie sali (zablokowane kodem `409 Conflict`, jeśli ma nadchodzące seanse) |

### Parametry filtrowania (`GET /rooms`)

* `type` — typ sali (np. `2D`, `3D`, `IMAX`, `VIP`), wielkość liter nie ma znaczenia.
* `minCapacity` — minimalna pojemność sali (`numberOfRows * numbersInARow`).
* `maxCapacity` — maksymalna pojemność sali (`numberOfRows * numbersInARow`).

Przykład zapytania:

```http
GET /rooms?type=VIP&minCapacity=30&maxCapacity=50
```

### Reguły dostępu (`SecurityConfig`)

* **Publiczny odczyt repertuaru:** `GET /rooms/**`, `/films/**`, `/film-categories/**`, `/seances/**`.
* **Zarządzanie repertuarem i salami:** `POST`, `PUT`, `DELETE` na powyższych ścieżkach dostępne wyłącznie dla ról `ADMIN` i `MANAGER`.
* **Raporty i statystyki kina:** `/reports/**` dostępne wyłącznie dla ról `ADMIN` i `MANAGER`.
* **Użytkownicy (`/users`):**
  * `GET /users` oraz `POST /users` — `ADMIN`, `MANAGER`
  * `PATCH /users/*/role` — wyłącznie `ADMIN`
  * `GET /users/login`, `GET /users/{id}`, `PUT /users/{id}`, `DELETE /users/{id}` — użytkownik zalogowany (dodatkowa weryfikacja w `UserAuthorizationService`).

## Testy

* **`RoomServiceTest`** — testy jednostkowe (JUnit 5 + Mockito) dla modułu sal: dodawanie, walidacja duplikatu nazwy, filtrowanie, edycja oraz blokada usuwania sali z nadchodzącymi seansami.
* **`UserServiceTest`** — testy jednostkowe (JUnit 5 + Mockito) dla modułu użytkowników: rejestracja, tworzenie kont przez personel, walidacja duplikatów i długości hasła, edycja, blokada usunięcia/degradacji ostatniego administratora oraz filtrowanie listy użytkowników zależnie od roli.
* **`rooms.http`** — scenariusz testowy end-to-end do ręcznego uruchomienia w IntelliJ.
