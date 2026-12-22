# Model obiektowy i warstwa CRUD

## Architektura systemu

`Controller` (REST API) -> `Service` (logika biznesowa) -> `Repository` (Spring Data JPA) -> baza danych H2

- **Warstwa danych (`model`, `repository`):** Kompletny model encji domenowych i repozytoriów.
- **Warstwa logiki i API (`service`, `controller`):** Zaimplementowane operacje CRUD dla modułu `User`.

## Warstwa dostępu do danych

### Repozytoria
- Lista interfejsów dziedziczących po `JpaRepository`: `UserRepository`, `FilmRepository`, `FilmCategoryRepository`, `FilmGradeRepository`, `RoomRepository`, `SeanseRepository`, `ReservationRepository`, `ReservationDetailsRepository`, `ReservationHistoryRepository`.
- W `UserRepository` zdefiniowano dodatkowe metody do obsługi użytkowników:
  - weryfikacja unikalności: `existsByEmail`, `existsByLogin`
  - wyszukiwanie rekordów: `findByLogin`, `findByEmail`

### Szczegółowy model encji

#### Użytkownicy
- **`User` (tabela `users`):** Reprezentuje konto użytkownika w systemie
  - `id` - klucz główny generowany automatycznie,
  - `name`, `surname` - wymagane imię i nazwisko,
  - `login`, `email` - wymagane i unikalne identyfikatory użytkownika,
  - `passwordHash` - wymagane hasło użytkownika,
  - `dateOfBirth` - opcjonalna data urodzenia,
  - `roles` - rola użytkownika
- **`Roles` (enum):** Definiuje poziomy uprawnień w systemie:
  - `ADMIN` - administrator systemu,
  - `MANAGER` - kierownik kina,
  - `WORKER` - pracownik obsługi kina,
  - `CLIENT` - klient kina
 
    
#### Filmy

- **`Film` (tabela `Film`):** Reprezentuje film w repertuarze kina
  - `id`- klucz główny generowany automatycznie,
  - `title` - wymagany tytuł filmu,
  - `description`, `director`, `premierData` - opcjonalne informacje opisowe i data premiery,
  - `timeOfPlayMin` - wymagany czas trwania seansu w minutach,
  - `averageGrade`- średnia ocena filmu,
  - `filmCategories` - kategorie do których zalicza się film, relacja wiele do wielu z wykorzystaniem tabeli `film_categories` (`film_id`, `category_id`)

- **`FilmCategory` (tabela `film_category`):** Słownik kategorii
  - `id` - klucz główny generowany automatycznie,
  - `type`, `name` - wymagany typ oraz nazwa kategorii

- **`FilmGrade` (tabela `film_grade`):** Oceny wystawiane filmom przez użytkowników
  - ograniczenie unikalności pary `user_id` oraz `film_id` - jeden użytkownik może ocenić dany film tylko raz
  - `id` - klucz główny generowany automatycznie,
  - `user`, `film` - wymagani użytkownicy i filmy, w relacji wiele do jednego,
  - `grade` - wymagana wartość oceny w skali 1–10,
  - `dateOfGrade` - data i czas dodania oceny (domyślnie `LocalDateTime.now()`)

#### Repertuar i sale

- **`Room` (tabela `room`):** Reprezentuje salę kinową wraz z układem widowni
  - `id` - klucz główny generowany automatycznie,
  - `name` - unikalna nazwa lub numer sali,
  - `numberOfRows`, `numbersInARow` - dodatnia liczba rzędów oraz miejsc w pojedynczym rzędzie,
  - `TypeOfRoom` - wymagany typ sali

- **`Seance` (tabela `seance`):** Reprezentuje konkretny seans filmowy w harmonogramie kina
  - `id` - klucz główny generowany automatycznie,
  - `film` , `room` - wymagany film i pokój w relacji wiele do jednego (łączenie filmu z salą),
  - `startDate` - wymagana data i godzina rozpoczęcia seansu,
  - `ticketCost` - dodatnia bazowa cena biletu,
  - `maxTicketReservation` - dodatni limit biletów możliwych do zarezerwowania w ramach jednej rezerwacji

#### Rezerwacje i bilety

- **`Reservation` (tabela `reservation`):** Główna rezerwacja złożona przez użytkownika
  - `id` - klucz główny generowany automatycznie,
  - `user`, `seance` - wymagane relacje wiele do jednego,
  - `dateOfReservation` - czas utworzenia rezerwacji (domyślnie `LocalDateTime.now()`),
  - `status` - aktualny status rezerwacji,
  - `totalCost` - łączny koszt rezerwacji,
  - `details` – relacja jeden do wielu z kaskadowym zapisem i usuwaniem pozycji

- **`ReservationDetails` (tabela `reservation_details`):** Szczegóły pojedynczych miejsc w ramach rezerwacji
  - ograniczenie unikalności na kombinację kolumn `seance_id`, `row_number` oraz `seat_number`, co na poziomie bazy danych blokuje podwójną rezerwację tego samego miejsca na dany seans
  - `id` - klucz główny generowany automatycznie,
  - `reservation`, `seance` - wymagane powiązania rezerwacji i seansów wiele do jednego,
  - `row`, `seatNumber` - dodatnie numery rzędu i miejsca,
  - `ticketType` - rodzaj biletu,
  - `ticketCost`- cena konkretnego biletu

- **`ReservationHistory` (tabela `reservation-history`):** Historia zmian statusów rezerwacji
  - `id` - klucz główny generowany automatycznie,
  - `reservation` - wymagana relacja do rezerwacji wiele do jednego,
  - `status` - nadany status,
  - `DateOfChange` - znacznik czasu zmiany statusu (domyślnie `LocalDateTime.now()`),
  - `comment` - opcjonalny komentarz do zmiany

- **`ReservationStatus`(`enum`):** Możliwe statusy rezerwacji
  - `CREATED` - utworzona,
  - `WAITING_FOR_PAYMENT` - oczekiwanie na płatność,
  - `PAYED` - opłacona,
  - `REALISED` - seans się odbył,
  - `CANCELED` - anulowana,
  - `EXPIRED` - nieopłacona w wyznaczonym czasie
- **`TicketType`(`enum`):** Dostępne taryfy biletowe
  - `NORMAL` - standardowy bilet,
  - `REDUCED` - bilet ze zniżką,
  - `VIP` - droższy bilet specjalny 


## Logika biznesowa i REST API

### Logika biznesowa
Klasa `UserService` odpowiada za walidację danych, zarządzanie transakcjami dla operacji modyfikujących stan bazy oraz komunikację z repozytorium `UserRepository`

- **Rejestracja użytkownika (`registerUser`):**
  - Weryfikuje unikalność adresu e-mail oraz loginu. W przypadku konfliktu przerywa zapis i rzuca wyjątek `IllegalArgumentException`.
  - Jeśli rola nie została jawnie określona, automatycznie przypisuje domyślną rolę `Roles.CLIENT`.
- **Odczyt danych (`getAllUsers`, `getUserById`, `getUserByLogin`):**
  - Zwraca pełną listę użytkowników lub wyszukuje pojedynczy rekord po kluczu głównym `id` albo unikalnym polu `login`.
  - Brak szukanego użytkownika skutkuje rzuceniem wyjątku `IllegalArgumentException`.
- **Aktualizacja danych (`updateUser`):**
  - Pobiera istniejący rekord na podstawie `id` , rzucając `RuntimeException` przy jego braku, nadpisuje pola `login` oraz `passwordHash`, a następnie zapisuje zaktualizowaną encję.
- **Usuwanie użytkownika (`deleteUser`):**
  - Sprawdza istnienie rekordu w bazie, rzuca `RuntimeException` przy braku użytkownika, a następnie usuwa go metodą `deleteById`.

### REST API
Wszystkie endpointy zaczynają się od prefiksu `/users`

| Operacja | Metoda HTTP | Endpoint | Parametry | Opis |
| :--- | :--- | :--- | :--- | :--- |
| **Create** | `POST` | `/users/register` | `@RequestBody User` | Rejestracja nowego użytkownika w bazie |
| **Read** | `GET` | `/users` | Brak | Pobranie listy wszystkich użytkowników |
| **Read** | `GET` | `/users/{id}` | `@PathVariable long id` | Wyszukanie użytkownika po ID |
| **Read** | `GET` | `/users/login` | `@RequestParam String login` | Wyszukanie użytkownika po loginie |
| **Update** | `PUT` | `/users/{id}` | `@PathVariable long id`, `@RequestBody User` | Aktualizacja loginu i hasła istniejącego użytkownika |
| **Delete** | `DELETE` | `/users/{id}` | `@PathVariable long id` | Usunięcie użytkownika o podanym ID |
