# Rodzinka_Styk_Szaflik_Sznajder
# System do obsługi kina (Cinema Management System)

---

## Spis treści
1. [Użyte technologie i narzędzia](#użyte-technologie-i-narzędzia)
2. [Uruchomienie projektu](#uruchomienie-projektu)
3. [Architektura systemu](#architektura-systemu)
4. [Model Bazy Danych](#model-bazy-danych)
5. [Model obiektowy i warstwa dostępu do danych](#model-obiektowy-i-warstwa-dostępu-do-danych)
6. [Autentykacja, autoryzacja i bezpieczeństwo](#autentykacja-autoryzacja-i-bezpieczeństwo)
7. [Logika biznesowa i dokumentacja REST API](#logika-biznesowa-i-dokumentacja-rest-api)
8. [Testowanie API](#testowanie-api)

---

## Użyte technologie i narzędzia

* **Język programowania:** Java 25
* **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Spring Security, OAuth2 Resource Server, Spring Validation)
* **Narzędzie budowania:** Gradle
* **Baza danych:** H2 Database (tryb *in-memory*, konsola webowa pod `/h2-console`)
* **Uwierzytelnianie i szyfrowanie:** JSON Web Tokens (JWT, algorytm HMAC-SHA256 / Nimbus JOSE+JWT), BCrypt (`BCryptPasswordEncoder`)
* **Diagramy i dokumentacja:** Markdown, Mermaid.js

---

## Uruchomienie projektu

### Wymagane zmienne środowiskowe
Przed uruchomieniem aplikacji należy skonfigurować następujące zmienne środowiskowe (np. w konfiguracji uruchomieniowej IntelliJ IDEA w sekcji *Environment variables*):

| Zmienna | Opis | Przykładowa wartość |
| :--- | :--- | :--- |
| `JWT_SECRET` | Tajny klucz do podpisywania tokenów JWT (minimum 32 znaki dla HS256) | `bardzoDlugiITajnyKluczDoPodpisywaniaTokenowJwtMinimum32Znaki123` |
| `ADMIN_LOGIN` | Login domyślnego konta administratora tworzonego przy starcie (`AdminInitializer`) | `admin` |
| `ADMIN_EMAIL` | Adres e-mail domyślnego konta administratora | `admin@cinema.pl` |
| `ADMIN_PASSWORD` | Hasło domyślnego konta administratora | `Admin123!` |

Po uruchomieniu serwer nasłuchuje pod adresem `http://localhost:8080`.
* **Konsola bazy H2:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:cinemadb`, User: `SA`, puste hasło).

---

## Architektura systemu

Aplikacja oparta jest na architekturze warstwowej:

`Controller` (REST API + walidacja DTO) $\rightarrow$ `Security` (JWT + `@PreAuthorize`) $\rightarrow$ `Service` (logika biznesowa + transakcje) $\rightarrow$ `Repository` (Spring Data JPA) $\rightarrow$ Baza danych H2

* **`model`:** Encje domenowe JPA oraz typy wyliczeniowe (`enum`).
* **`repository`:** Interfejsy repozytoriów Spring Data JPA.
* **`dto`:** Obiekty transferu danych (`CreateUserRequest`, `UpdateUserRequest`, `ChangeRoleRequest`, `LoginRequest`, `AuthResponse` itp.) z walidacją `jakarta.validation`.
* **`security`:** Konfiguracja Spring Security, generowanie i walidacja tokenów JWT, autoryzacja na poziomie metod (`UserAuthorizationService`) oraz inicjalizacja konta administratora (`AdminInitializer`).
* **`service`:** Warstwa logiki biznesowej, hashowanie haseł, obsługa współbieżności i zarządzanie transakcjami.
* **`controller`:** Kontrolery REST udostępniające endpointy HTTP (`AuthController`, `UserController`).
* **`exception`:** Centralna obsługa wyjątków i mapowanie błędów na kody odpowiedzi HTTP.

---

## Model Bazy Danych

### Schemat ERD

```mermaid
erDiagram

    USERS ||--o{ RESERVATIONS : ""
    SEANCES ||--o{ RESERVATIONS : ""
    FILMS ||--o{ SEANCES : ""
    ROOMS ||--o{ SEANCES : ""
    RESERVATIONS ||--|{ RESERVATION_DETAILS : ""
    RESERVATIONS ||--o{ RESERVATION_HISTORY : ""
    FILMS ||--o{ FILM_CATEGORIES_MAPPING : ""
    FILM_CATEGORIES ||--o{ FILM_CATEGORIES_MAPPING : ""
    USERS ||--o{ FILM_GRADES : ""
    FILMS ||--o{ FILM_GRADES : ""
    SEANCES ||--o{ RESERVATION_DETAILS : ""

    USERS {
        bigint id PK
        varchar name
        varchar surname
        varchar login UK
        varchar email UK
        varchar password_hash
        date date_of_birth
        varchar role
    }

    FILMS {
        bigint id PK
        varchar title
        text description
        varchar director
        date premier_date
        int time_of_plan_min
        decimal average_grade
    }

    FILM_CATEGORIES {
        bigint id PK
        varchar type
        varchar name
    }

    FILM_CATEGORIES_MAPPING {
        bigint film_id FK
        bigint category_id FK
    }

    FILM_GRADES {
        bigint id PK
        bigint user_id FK,UK
        bigint film_id FK,UK
        int grade
        timestamp date_of_grade
    }

    ROOMS {
        bigint id PK
        varchar name UK
        int number_of_rows
        int numbers_in_a_row
        varchar type_of_room
    }

    SEANCES {
        bigint id PK
        bigint film_id FK
        bigint room_id FK
        timestamp start_date
        decimal ticket_cost
        int max_ticket_reservation
    }

    RESERVATIONS {
        bigint id PK
        bigint user_id FK
        bigint seance_id FK
        timestamp date_of_reservation
        varchar status
        decimal total_cost
    }

    RESERVATION_DETAILS {
        bigint id PK
        bigint reservation_id FK
        bigint seance_id FK,UK
        int row UK
        int seat_number UK
        varchar ticket_type
        decimal ticket_cost
    }

    RESERVATION_HISTORY {
        bigint id PK
        bigint reservation_id FK
        varchar status
        timestamp date_of_change
        text comment
    }
```

### Szczegółowy opis tabel

#### `users`
Przechowuje dane kont wszystkich użytkowników systemu (klientów oraz personelu).
* `id` (PK) – unikalny identyfikator użytkownika
* `name` – imię użytkownika
* `surname` – nazwisko użytkownika
* `login` (UK) – unikalna nazwa użytkownika w systemie
* `email` (UK) – unikalny adres e-mail służący do kontaktu (dla klientów także do wysyłki potwierdzeń rezerwacji)
* `password_hash` – zahashowane hasło użytkownika wykorzystywane podczas autentykacji
* `date_of_birth` – opcjonalna data urodzenia
* `role` – rola określająca uprawnienia w systemie (`CLIENT`, `WORKER`, `MANAGER`, `ADMIN`)

#### `films`
Baza filmów wyświetlanych w kinie wraz z ich podstawowymi danymi.
* `id` (PK) – unikalny identyfikator filmu
* `title` – tytuł filmu
* `description` – krótki opis fabuły
* `director` – imię i nazwisko reżysera
* `premier_date` – data premiery filmu
* `time_of_plan_min` – czas trwania filmu podany w minutach
* `average_grade` – aktualna średnia ocen wystawionych przez użytkowników

#### `film_categories`
Słownik służący do klasyfikacji filmów (gatunki, kategorie wiekowe, formaty i wersje językowe).
* `id` (PK) – unikalny identyfikator kategorii
* `type` – grupa klasyfikacji (np. gatunek, kategoria wiekowa)
* `name` – konkretna nazwa kategorii

#### `film_categories_mapping`
Tabela łącząca pomiędzy tabelami `films` oraz `film_categories` (relacja wiele-do-wielu).
* `film_id` (FK) – identyfikator filmu
* `category_id` (FK) – identyfikator przypisanej kategorii

#### `film_grades`
Przechowuje oceny filmów wystawiane przez zalogowanych użytkowników (ograniczenie `UNIQUE` na parze `user_id` i `film_id` gwarantuje, że dany użytkownik może ocenić konkretny film tylko raz).
* `id` (PK) – unikalny identyfikator oceny
* `user_id` (FK, UK) – użytkownik wystawiający ocenę
* `film_id` (FK, UK) – identyfikator ocenianego filmu
* `grade` – wartość oceny (skala 1–10)
* `date_of_grade` – data i godzina dodania oceny

#### `seances`
Harmonogram wyświetlania poszczególnych filmów w konkretnych salach.
* `id` (PK) – unikalny identyfikator seansu
* `film_id` (FK) – identyfikator wyświetlanego filmu
* `room_id` (FK) – identyfikator sali, w której odbywa się seans
* `start_date` – dokładna data i godzina rozpoczęcia seansu
* `ticket_cost` – podstawowa cena biletu normalnego na dany seans
* `max_ticket_reservation` – maksymalna liczba biletów, jaką można zarezerwować w ramach jednego zamówienia na dany seans

#### `rooms`
Przechowuje dane sal kinowych.
* `id` (PK) – unikalny identyfikator sali
* `name` (UK) – unikalna nazwa/numer sali
* `number_of_rows` – liczba rzędów foteli
* `numbers_in_a_row` – liczba miejsc w pojedynczym rzędzie
* `type_of_room` – oznaczenie obsługiwanego formatu (np. 2D, VIP)

#### `reservations`
Ogólne dane rezerwacji złożonej przez użytkownika na wybrany seans.
* `id` (PK) – unikalny identyfikator rezerwacji
* `user_id` (FK) – identyfikator użytkownika składającego rezerwację
* `seance_id` (FK) – identyfikator rezerwowanego seansu
* `date_of_reservation` – data i godzina utworzenia rezerwacji
* `status` – aktualny status rezerwacji (`CREATED`, `WAITING_FOR_PAYMENT`, `PAYED`, `REALISED`, `CANCELED`, `EXPIRED`)
* `total_cost` – łączna wartość wszystkich biletów w ramach transakcji

#### `reservation_details`
Szczegółowe pozycje rezerwacji opisujące pojedyncze bilety i zarezerwowane miejsca.
* `id` (PK) – unikalny identyfikator biletu
* `reservation_id` (FK) – identyfikator rezerwacji
* `seance_id` (FK, UK) – identyfikator seansu (zapewniający unikalność miejsca w ramach seansu na poziomie bazy danych)
* `row` (UK) – numer zarezerwowanego rzędu w sali
* `seat_number` (UK) – numer zarezerwowanego fotela w danym rzędzie
* `ticket_type` – typ biletu (`NORMAL`, `REDUCED`, `VIP`)
* `ticket_cost` – cena biletu z uwzględnionymi zniżkami i kosztami dodatkowymi (np. okulary 3D)

#### `reservation_history`
Dziennik zmian statusów poszczególnych rezerwacji (audyt).
* `id` (PK) – unikalny identyfikator wpisu historii
* `reservation_id` (FK) – identyfikator rezerwacji, której dotyczy zmiana
* `status` – nowy status nadany rezerwacji
* `date_of_change` – dokładna data i godzina zmiany statusu
* `comment` – opcjonalny komentarz lub powód zmiany statusu

---

## Model obiektowy i warstwa dostępu do danych

### Repozytoria
* Lista interfejsów dziedziczących po `JpaRepository`: `UserRepository`, `FilmRepository`, `FilmCategoryRepository`, `FilmGradeRepository`, `RoomRepository`, `SeanceRepository`, `ReservationRepository`, `ReservationDetailsRepository`, `ReservationHistoryRepository`.
* W `UserRepository` zdefiniowano dodatkowe metody do obsługi użytkowników oraz współbieżności:
  * weryfikacja unikalności: `existsByEmail`, `existsByLogin`
  * wyszukiwanie rekordów: `findByLogin`, `findByEmail`
  * blokowanie pesymistyczne do bezpiecznych aktualizacji: `findByIdForUpdate`

### Szczegółowy model encji

#### Użytkownicy
* **`User` (tabela `users`):** Reprezentuje konto użytkownika w systemie:
  * `id` – klucz główny generowany automatycznie,
  * `name`, `surname` – wymagane imię i nazwisko,
  * `login`, `email` – wymagane i unikalne identyfikatory użytkownika,
  * `passwordHash` – wymagane hasło użytkownika (przechowywane w postaci hasha BCrypt),
  * `dateOfBirth` – opcjonalna data urodzenia,
  * `role` – rola użytkownika w systemie,
  * `securityStamp` – unikalny znacznik bezpieczeństwa aktualizowany przy zmianie uprawnień/danych wrażliwych w celu unieważnienia aktywnych tokenów JWT,
  * `version` – pole wersjonowania (`@Version`) zabezpieczające przed konfliktami przy współbieżnych modyfikacjach.
* **`Roles` (enum):** Definiuje poziomy uprawnień w systemie:
  * `ADMIN` – administrator systemu,
  * `MANAGER` – kierownik kina,
  * `WORKER` – pracownik obsługi kina,
  * `CLIENT` – klient kina.

#### Filmy
* **`Film` (tabela `film`):** Reprezentuje film w repertuarze kina:
  * `id` – klucz główny generowany automatycznie,
  * `title` – wymagany tytuł filmu,
  * `description`, `director`, `premierData` – opcjonalne informacje opisowe i data premiery,
  * `timeOfPlayMin` – wymagany czas trwania seansu w minutach,
  * `averageGrade` – średnia ocena filmu,
  * `filmCategories` – kategorie, do których zalicza się film (relacja wiele-do-wielu z wykorzystaniem tabeli `film_categories`).
* **`FilmCategory` (tabela `film_category`):** Słownik kategorii (`id`, `type`, `name`).
* **`FilmGrade` (tabela `film_grade`):** Oceny wystawiane filmom przez użytkowników (`id`, `user`, `film`, `grade` w skali 1–10, `dateOfGrade`, unikalność pary `user_id` i `film_id`).

#### Repertuar i sale
* **`Room` (tabela `room`):** Reprezentuje salę kinową wraz z układem widowni (`id`, `name`, `numberOfRows`, `numbersInARow`, `typeOfRoom`).
* **`Seance` (tabela `seance`):** Reprezentuje konkretny seans filmowy w harmonogramie kina (`id`, `film`, `room`, `startDate`, `ticketCost`, `maxTicketReservation`).

#### Rezerwacje i bilety
* **`Reservation` (tabela `reservation`):** Główna rezerwacja złożona przez użytkownika (`id`, `user`, `seance`, `dateOfReservation`, `status`, `totalCost`, `details` – relacja jeden-do-wielu z kaskadowym zapisem i usuwaniem pozycji).
* **`ReservationDetails` (tabela `reservation_details`):** Szczegóły pojedynczych miejsc w ramach rezerwacji (`id`, `reservation`, `seance`, `rowNumber`, `seatNumber`, `ticketType`, `ticketCost`, unikalność miejsca `(seance_id, row_number, seat_number)`).
* **`ReservationHistory` (tabela `reservation-history`):** Historia zmian statusów rezerwacji (`id`, `reservation`, `status`, `dateOfChange`, `comment`).
* **`ReservationStatus` (enum):** `CREATED`, `WAITING_FOR_PAYMENT`, `PAYED`, `REALISED`, `CANCELED`, `EXPIRED`.
* **`TicketType` (enum):** `NORMAL`, `REDUCED`, `VIP`.

---

## Autentykacja, autoryzacja i bezpieczeństwo

Moduł bezpieczeństwa zaimplementowano w pakiecie `pl.agh.to.cinema.security`:

* **Bezstanowa sesja i JWT (`SecurityConfig`, `JwtConfig`, `JwtService`):**
  * Aplikacja działa w trybie `STATELESS` bez sesji serwerowych.
  * Logowanie w `AuthController` (`POST /auth/login`) weryfikuje poświadczenia przez `AuthenticationManager` oraz `CustomUserDetailsService` i generuje podpisany token JWT (`HS256`) zawierający `sub` (login), `userId`, `role` (`ROLE_<ROLA>`) oraz `securityStamp`.
* **Walidacja i unieważnianie tokenów (`JwtUserValidator`, `UserAuthorizationService`):**
  * Przy zmianie roli lub kluczowych danych użytkownika generowany jest nowy `securityStamp`, co unieważnia wcześniej wydane tokeny JWT.
* **Kontrola dostępu oparta na rolach (`@PreAuthorize` + `UserAuthorizationService`):**
  * `ADMIN` ma pełny dostęp do zarządzania wszystkimi użytkownikami oraz zmiany ich ról.
  * `MANAGER` może tworzyć konta z rolą `WORKER` oraz przeglądać, edytować i usuwać konta podległych pracowników (`WORKER`) i klientów (`CLIENT` – tylko odczyt).
  * `CLIENT` może samodzielnie się zarejestrować (`POST /users/register`), przeglądać i edytować wyłącznie własne dane oraz usunąć własne konto.
* **Inicjalizacja konta administratora (`AdminInitializer`):**
  * Komponent uruchamiany przy starcie aplikacji (`ApplicationRunner`), który tworzy konto `ADMIN` na podstawie zmiennych środowiskowych, jeśli nie istnieje jeszcze w bazie.

---

## Logika biznesowa i dokumentacja REST API

### Klasy realizujące logikę biznesową
* **`AuthController` / `JwtService`:** Obsługa logowania (`login`) i wystawiania tokenów JWT.
* **`UserController` / `UserService`:**
  * `registerUser(CreateUserRequest)` – publiczna rejestracja nowego klienta (`Roles.CLIENT`), walidacja unikalności loginu i e-maila, hashowanie hasła algorytmem BCrypt.
  * `createUser(CreateUserRequest, Authentication)` – tworzenie kont uprzywilejowanych przez `ADMIN` lub `MANAGER`.
  * `getAllUsers(Authentication)`, `getUserById(long)`, `getUserByLogin(String)` – odczyt użytkowników z uwzględnieniem reguł widoczności dla danej roli.
  * `updateUser(long, UpdateUserRequest, Authentication)` – aktualizacja danych użytkownika z zabezpieczeniem przed współbieżną modyfikacją.
  * `changeRole(long, Roles, Authentication)` – zmiana roli użytkownika (wyłącznie dla `ADMIN`) wraz z rotacją `securityStamp`.
  * `deleteUser(long, Authentication)` – usuwanie konta użytkownika zgodnie z macierzą uprawnień.

### Endpointy REST API

#### Autentykacja (`/auth`)

| Operacja | Metoda HTTP | Endpoint | Dostęp | Body / Parametry | Opis |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Login** | `POST` | `/auth/login` | Publiczny | `LoginRequest` (`login`, `password`) | Uwierzytelnienie użytkownika i zwrócenie tokena JWT |

#### Użytkownicy (`/users`)

| Operacja | Metoda HTTP | Endpoint | Dostęp (Role) | Body / Parametry | Opis |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Create (Register)** | `POST` | `/users/register` | Publiczny | `CreateUserRequest` | Rejestracja nowego użytkownika z domyślną rolą `CLIENT` |
| **Create (Staff)** | `POST` | `/users` | `ADMIN`, `MANAGER` | `CreateUserRequest` | Tworzenie użytkownika z określoną rolą (`MANAGER` może tworzyć tylko `WORKER`) |
| **Read (All)** | `GET` | `/users` | `ADMIN`, `MANAGER` | Brak | Pobranie listy użytkowników dostępnych dla danej roli |
| **Read (By ID)** | `GET` | `/users/{id}` | `ADMIN`, `MANAGER`*, Właściciel | `@PathVariable long id` | Pobranie szczegółów użytkownika po ID |
| **Read (By Login)** | `GET` | `/users/login` | `ADMIN`, `MANAGER`*, Właściciel | `@RequestParam String login` | Wyszukanie użytkownika po loginie |
| **Update** | `PUT` | `/users/{id}` | `ADMIN`, `MANAGER`*, Właściciel | `@PathVariable long id`, `UpdateUserRequest` | Aktualizacja danych istniejącego użytkownika |
| **Update Role** | `PATCH` | `/users/{id}/role` | `ADMIN` | `@PathVariable long id`, `ChangeRoleRequest` (`role`) | Zmiana roli użytkownika i unieważnienie jego poprzednich tokenów |
| **Delete** | `DELETE` | `/users/{id}` | `ADMIN`, `MANAGER`*, Właściciel (`CLIENT`) | `@PathVariable long id` | Usunięcie użytkownika o podanym ID |

*\* `MANAGER` posiada uprawnienia odczytu dla ról `WORKER` i `CLIENT`, natomiast uprawnienia modyfikacji i usuwania wyłącznie dla roli `WORKER`.*

---

## Testowanie API

W celu weryfikacji poprawności działania warstwy REST API, autentykacji JWT oraz kontroli uprawnień przygotowano zestaw scenariuszy testowych dla wbudowanego klienta HTTP w IntelliJ IDEA (`test-api.http`).

Zestaw obejmuje pełny cykl życia użytkownika i zabezpieczeń:
* rejestrację nowego konta z domyślną rolą `CLIENT` (`POST /users/register`),
* logowanie użytkownika i administratora wraz z automatycznym przechwyceniem tokena JWT (`POST /auth/login`),
* odczyt listy użytkowników i weryfikację blokady dostępu bez tokena (`401 Unauthorized`) oraz dla roli bez uprawnień (`403 Forbidden`),
* odczyt, edycję danych (`PUT /users/{id}`) oraz zmianę roli przez administratora (`PATCH /users/{id}/role`) wraz z unieważnieniem dotychczasowego tokena (`securityStamp`),
* usunięcie konta użytkownika (`DELETE /users/{id}`) i weryfikację jego braku w bazie (`404 Not Found`).
