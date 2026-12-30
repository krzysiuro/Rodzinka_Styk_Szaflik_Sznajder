## Moduł filmów i kategorii filmowych (`Film`, `FilmCategory`)

Moduł umożliwia zarządzanie filmami i kategoriami filmowymi
(CRUD), filtrowanie repertuaru według wielu kryteriów oraz
sortowanie i stronicowanie wyników.

### Endpointy REST API

| Metoda | Endpoint | Uprawnienia | Opis |
| :--- | :--- | :--- | :--- |
| `GET` | `/films` | Publiczny | Lista filmów z opcjonalnym filtrowaniem, sortowaniem i stronicowaniem |
| `GET` | `/films/{id}` | Publiczny | Szczegóły filmu wraz z kategoriami i średnią oceną |
| `POST` | `/films` | `ADMIN`, `MANAGER` | Dodanie filmu z przypisaniem kategorii |
| `PUT` | `/films/{id}` | `ADMIN`, `MANAGER` | Edycja danych filmu |
| `DELETE` | `/films/{id}` | `ADMIN`, `MANAGER` | Usunięcie filmu bez przypisanych seansów |
| `GET` | `/film-categories` | Publiczny | Lista kategorii filmowych |
| `GET` | `/film-categories/{id}` | Publiczny | Szczegóły kategorii |
| `POST` | `/film-categories` | `ADMIN`, `MANAGER` | Dodanie kategorii |
| `PUT` | `/film-categories/{id}` | `ADMIN`, `MANAGER` | Edycja kategorii |
| `DELETE` | `/film-categories/{id}` | `ADMIN`, `MANAGER` | Usunięcie nieużywanej kategorii |

### Parametry filtrowania (`GET /films`)

Wszystkie parametry filtrowania są opcjonalne i mogą być
stosowane jednocześnie.

| Parametr | Opis |
| :--- | :--- |
| `title` | Fragment tytułu filmu, bez rozróżniania wielkości liter |
| `director` | Fragment nazwiska reżysera, bez rozróżniania wielkości liter |
| `categoryId` | Identyfikator kategorii filmowej |
| `minAverageGrade` | Minimalna średnia ocena filmu (0–10) |
| `minDuration` | Minimalny czas trwania filmu w minutach |
| `maxDuration` | Maksymalny czas trwania filmu w minutach |
| `premiereFrom` | Początek zakresu dat premier (YYYY-MM-DD) |
| `premiereTo` | Koniec zakresu dat premier (YYYY-MM-DD) |

### Sortowanie i stronicowanie

| Parametr | Wartość domyślna | Opis |
| :--- | :--- | :--- |
| `page` | `0` | Numer strony, licząc od zera |
| `limit` | `20` | Maksymalna liczba wyników na stronie (1–100) |
| `sortBy` | `id` | Pole sortowania |
| `direction` | `asc` | Kierunek sortowania (`asc`, `desc`) |

Dostępne pola sortowania:

- `id`
- `title`
- `director`
- `premiereDate`
- `durationMinutes`
- `averageGrade`

Filtrowanie, sortowanie i stronicowanie są wykonywane
bezpośrednio przez bazę danych z wykorzystaniem JPQL
oraz `Pageable`. Endpoint zwraca listę filmów.


### Reguły biznesowe i walidacja

- Film musi posiadać niepusty tytuł, dodatni czas trwania
  oraz przynajmniej jedną istniejącą kategorię.
- Film może należeć do wielu kategorii.
- Duplikaty kategorii o identycznym typie i nazwie są
  odrzucane na poziomie serwisu, niezależnie od wielkości liter.
- Typ kategorii jest zapisywany wielkimi literami.
- Nie można usunąć kategorii przypisanej do filmu.
- Nie można usunąć filmu powiązanego z seansami przyszłymi
  ani historycznymi, analogicznie do modułu sal kinowych.
- Zmiana czasu trwania filmu posiadającego przypisane seanse
  jest blokowana, aby nie powodować kolizji w harmonogramie.
- Usunięcie filmu bez przypisanych seansów powoduje również
  usunięcie jego ocen, bez usuwania kategorii i użytkowników.
- Średnia ocena nowego filmu wynosi 0 i nie może być
  bezpośrednio modyfikowana przez CRUD.
- Niepoprawne zakresy filtrowania oraz parametry
  stronicowania są odrzucane.

### Kody odpowiedzi HTTP

- `200 OK` – poprawny odczyt lub edycja danych.
- `201 Created` – poprawne utworzenie filmu lub kategorii.
- `204 No Content` – poprawne usunięcie.
- `400 Bad Request` – niepoprawne dane wejściowe lub filtry.
- `401 Unauthorized` – brak poprawnego uwierzytelnienia.
- `403 Forbidden` – brak wymaganych uprawnień.
- `404 Not Found` – nieistniejący film lub kategoria.
- `409 Conflict` – konflikt z istniejącymi danymi lub powiązaniami.

### Implementacja

- `FilmController` – endpointy REST dotyczące filmów.
- `FilmCategoryController` – endpointy REST dotyczące kategorii.
- `FilmService` – logika biznesowa filmów, filtrowanie,
  sortowanie, stronicowanie oraz kontrola powiązań.
- `FilmCategoryService` – operacje CRUD kategorii
  i kontrola duplikatów.
- `FilmRepository` – zapytania JPA i filtrowanie filmów.
- `FilmCategoryRepository` – operacje bazodanowe kategorii.
- `FilmGradeRepository` – usuwanie ocen powiązanych z filmem.
- `FilmRequest`, `FilmResponse`, `FilmCategoryRequest`,
  `FilmCategoryResponse` – obiekty DTO.
- `SecurityConfig` i `@PreAuthorize` – kontrola uprawnień.

### Testy

- `FilmCategoryServiceTest` – 10 testów jednostkowych
  obejmujących CRUD kategorii, duplikaty oraz kontrolę powiązań.
- `FilmServiceTest` – 16 testów jednostkowych obejmujących
  CRUD filmów, filtrowanie, sortowanie, stronicowanie,
  walidację i kontrolę powiązań.
- `films.http` – przykładowe zapytania do demonstracji
  i ręcznego testowania API.

Testy jednostkowe wykorzystują JUnit 5 oraz Mockito.
Dodatkowo działanie REST API zweryfikowano ręcznie
za pomocą zapytań curl.