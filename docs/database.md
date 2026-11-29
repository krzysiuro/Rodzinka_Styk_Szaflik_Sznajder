# Model Bazy Danych

## Schemat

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

## Szczegółowy opis tabel

### `users`
  Przechowuje dane kont wszystkich użytkowników systemu (klientów oraz personelu).

- `id` (PK) – unikalny identyfikator użytkownika
- `name` – imię użytkownika
- `surname` – nazwisko użytkownika
- `login` – unikalna nazwa użytkownika w systemie
- `email` – unikalny adres e-mail służący do kontaktu (dla klientów też do wysyłki potwierdzeń rezerwacji)
- `password_hash` – zahashowane hasło użytkownika wykorzystywane podczas autentykacji
- `date_of_birth` – opcjonalna data urodzenia
- `role` – rola określająca uprawnienia w systemie (`CLIENT`, `WORKER`, `MANAGER`, `ADMIN`)
  
### `films`
  Baza filmów wyświetlanych w kinie wraz z ich podstawowymi danymi.

- `id` (PK) – unikalny identyfikator filmu
- `title`  – tytuł filmu
- `description` – krótki opis fabuły
- `director` – imię i nazwisko reżysera
- `premier_date` – data premiery filmu
- `time_of_plan_min` – czas trwania filmu podany w minutach
- `average_grade` – aktualna średnia ocen wystawionych przez użytkowników

### `film_categories`
  Słownik służący do klasyfikacji filmów (gatunki, kategorie wiekowe, formaty i wersje językowe).

- `id` (PK) – unikalny identyfikator kategorii
- `type` – grupa klasyfikacji (np. gatunek, kategoria wiekowa)
- `name` – konkretna nazwa kategorii

### `film_categories_mapping`
  Tabela łącząca pomiędzy tabelami `films` oraz `film_categories` (relacja wiele-do-wielu).

- `film_id` (FK) – identyfikator filmu
- `category_id` (FK) – identyfikator przypisanej kategorii

### `film_grades`
  Przechowuje oceny filmów wystawiane przez zalogowanych użytkowników (ograniczenie `UNIQUE` na parze `user_id` i `film_id` gwarantuje, że dany użytkownik może ocenić konkretny film tylko raz).

- `id` (PK) – unikalny identyfikator oceny
- `user_id` (FK) – użytkownik wystawiający ocenę
- `film_id` (FK) – id ocenianego filmu
- `grade` – wartość oceny
- `date_of_grade` – data i godzina dodania oceny
  
### `seances`
  Harmonogram wyświetlania poszczególnych filmów w konkretnych salach.

- `id` (PK) – unikalny identyfikator seansu
- `film_id` (FK) – identyfikator wyświetlanego filmu
- `room_id` (FK) – identyfikator sali, w której odbywa się seans
- `start_date` – dokładna data i godzina rozpoczęcia seansu
- `ticket_cost` – podstawowa cena biletu normalnego na dany seans
- `max_ticket_reservation` – maksymalna liczba biletów, jaką można zarezerwować w ramach jednego zamówienia na dany seans
  
### `rooms` 
  Przechowuje dane sal kinowych.

- `id` (PK) – unikalny identyfikator sali
- `name` – unikalna nazwa/numer sali
- `number_of_rows` – liczba rzędów foteli
- `numbers_in_a_row` – liczba miejsc w pojedynczym rzędzie
- `type_of_room` – oznaczenie jaki format jest obsługiwany (np. 2D, VIP)
  
### `reservations`
  Ogólne dane rezerwacji złożonej przez użytkownika na wybrany seans.

- `id` (PK) – unikalny identyfikator rezerwacji
- `user_id` (FK) – identyfikator użytkownika składającego rezerwację
- `seance_id` (FK) – identyfikator rezerwowanego seansu
- `date_of_reservation` – data i godzina utworzenia rezerwacji
- `status` – aktualny status rezerwacji (`CREATED`, `WAITING_FOR_PAYMENT`, `PAYED`, `REALISED`, `CANCELED`, `EXPIRED`)
- `total_cost` – łączna wartość wszystkich biletów w ramach transakcji
  
### `reservation_details`
  Szczegółowe pozycje rezerwacji opisujące pojedyncze bilety i zarezerwowane miejsca.

- `id` (PK) – unikalny identyfikator biletu
- `reservation_id` (FK) – identyfikator rezerwacji
- `seance_id` (FK) – identyfikator seansu (zapewniający unikalność miejsca w ramach seansu na poziomie bazy danych)
- `row` – numer zarezerwowanego rzędu w sali
- `seat_number` – numer zarezerwowanego fotela w danym rzędzie
- `ticket_type` – typ biletu (`NORMAL`, `REDUCED`, `VIP`)
- `ticket_cost` – cena biletu z uwzględnionymi zniżkami i kosztami dodatkowymi (np. okulary 3D)

### `reservation_history`
  Dziennik zmian statusów poszczególnych rezerwacji (audyt).

- `id` (PK) – unikalny identyfikator wpisu historii
- `reservation_id` (FK) – identyfikator rezerwacji, której dotyczy zmiana
- `status` – nowy status nadany rezerwacji
- `date_of_change` – dokładna data i godzina zmiany statusu
- `comment` – opcjonalny komentarz lub powód zmiany statusu
