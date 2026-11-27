# Model Bazy Danych

## Schemat

```mermaid
erDiagram

    UZYTKOWNICY ||--o{ REZERWACJE : ""
    SEANSE ||--o{ REZERWACJE : ""
    FILMY ||--o{ SEANSE : ""
    SALE ||--o{ SEANSE : ""
    REZERWACJE ||--|{ SZCZEGOLY_REZERWACJI : ""
    FILMY ||--o{ FILMY_KATEGORIE : ""
    KATEGORIE_FILMOW ||--o{ FILMY_KATEGORIE : ""
    UZYTKOWNICY ||--o{ OCENY_FILMOW : ""
    FILMY ||--o{ OCENY_FILMOW : ""
    SEANSE ||--o{ SZCZEGOLY_REZERWACJI : ""

    UZYTKOWNICY {
        bigint id PK
        varchar imie
        varchar nazwisko
        varchar login UK
        varchar email UK
        varchar haslo_hash
        date data_urodzenia
        varchar rola
    }

    FILMY {
        bigint id PK
        varchar tytul
        text opis
        varchar rezyser
        date data_premiery
        int czas_trwania_min
        decimal srednia_ocen
    }

    KATEGORIE_FILMOW {
        bigint id PK
        varchar typ
        varchar nazwa
    }

    FILMY_KATEGORIE {
        bigint film_id FK
        bigint kategoria_id FK
    }

    OCENY_FILMOW {
        bigint id PK
        bigint uzytkownik_id FK,UK
        bigint film_id FK,UK
        int ocena
        timestamp data_wystawienia
    }

    SALE {
        bigint id PK
        varchar nazwa UK
        int liczba_rzedow
        int miejsca_w_rzedzie
        varchar typ_sali
    }

    SEANSE {
        bigint id PK
        bigint film_id FK
        bigint sala_id FK
        timestamp data_rozpoczecia
        decimal cena_biletu
        int max_biletow_na_rezerwacje
    }

    REZERWACJE {
        bigint id PK
        bigint uzytkownik_id FK
        bigint seans_id FK
        timestamp data_rezerwacji
        varchar status
        decimal kwota_calkowita
    }

    SZCZEGOLY_REZERWACJI {
        bigint id PK
        bigint rezerwacja_id FK
        bigint seans_id FK,UK
        int rzad UK
        int numer_miejsca UK
        varchar typ_biletu
        decimal cena_biletu
    }

```

## Szczegółowy opis tabel

### `uzytkownicy`
  <!-- dane klienta, logowanie, role (administrator, kierownik, pracownicy kina, klienci) -->
  Przechowuje dane kont wszystkich użytkowników systemu (klientów oraz personelu)

- `id` (PK) – unikalny identyfikator użytkownika
- `imie` – imię użytkownika
- `nazwisko` – nazwisko użytkownika
- `login` – unikalna nazwa użytkownika w systemie
- `email` – unikalny adres e-mail służący do kontaktu (dla klientów też do wysyłki potwierdzeń rezerwacji)
- `haslo_hash` – zahashowane hasło użytkownika wykorzystywane podczas autentykacji
- `data_urodzenia` – opcjonalna data urodzenia
- `rola` – rola określająca uprawnienia w systemie
  
### `filmy`
  <!-- informacje o filmach, reżyser, data wydania, czas trwania itp -->
  Baza filmów wyświetlanych w kinie wraz z ich podstawowymi danymi

- `id` (PK) – unikalny identyfikator filmu
- `tytul`  – tytuł filmu
- `opis` – krótki opis fabuły
- `rezyser` – imię i nazwisko reżysera
- `data_premiery` – data premiery filmu
- `czas_trwania_min` – czas trwania filmu podany w minutach
- `srednia_ocen` – aktualna średnia ocen wystawionych przez użytkowników

### `kategorie_filmow`
  <!-- słownik gatunków, kategorii wiekowych, format, wersja językowa (lektor, napisy itp) -->
  Słownik służący do klasyfikacji filmów (gatunki, kategorie wiekowe, formaty i wersje językowe)

- `id` (PK) – unikalny identyfikator kategorii
- `typ` – grupa klasyfikacji (np. gatunek, kategoria wiekowa)
- `nazwa` – konkretna nazwa kategorii

  
### `filmy_kategorie`
  Tabela łącząca pomiędzy tabelami filmy oraz kategorie_filmow

- `film_id` (FK) – identyfikator filmu
- `kategoria_id` (FK) – identyfikator przypisanej kategorii

### `oceny_filmow`
Przechowuje oceny filmów wystawiane przez zalogowanych użytkowników (ograniczenie `UNIQUE` na parze `uzytkownik_id` i `film_id` gwarantuje, że dany użytkownik może ocenić konkretny film tylko raz).

- `id` (PK) – unikalny identyfikator oceny
- `uzytkownik_id` (FK) – użytkownik wystawiający ocenę
- `film_id` (FK) – id ocenianego filmu
- `ocena` – wartość oceny
- `data_wystawienia` – data i godzina dodania oceny
  
### `seanse`
  <!-- harmonogram wyświetlania filmów -->
  Harmonogram wyświetlania poszczególnych filmów w konkretnych salach

- `id` (PK) – unikalny identyfikator seansu
- `film_id` (FK) – identyfikator wyświetlanego filmu
- `sala_id` (FK) – identyfikator sali, w której odbywa się seans
- `data_rozpoczecia` – dokładna data i godzina rozpoczęcia seansu
- `cena_biletu` – podstawowa cena biletu normalnego na dany seans
- `max_biletow_na_rezerwacje` – maksymalna liczba biletów, jaką można zarezerwować w ramach jednego zamówienia na dany seans
  
### `sale` 
  <!-- identyfikacja sal, dane o pojemności -->
  Przechowuje dane sal kinowych

- `id` (PK) – unikalny identyfikator sali
- `nazwa` – unikalna nazwa/ numer sali
- `liczba_rzedow` – liczba rzędów foteli
- `miejsca_w_rzedzie` – liczba miejsc w pojedynczym rzędzie
- `typ_sali` – oznaczenie jaki format jest obsługiwany (np 2D, VIP)
  
### `rezerwacje`
  <!-- ogólne informacje o rezerwacji, kto, kiedy, za ile  -->
  Ogólne dane rezerwacji złożonej przez użytkownika na wybrany seans

- `id` (PK) – unikalny identyfikator rezerwacji
- `uzytkownik_id` (FK) – identyfikator użytkownika składającego rezerwację
- `seans_id` (FK) – identyfikator rezerwowanego seansu
- `data_rezerwacji` – data i godzina utworzenia rezerwacji
- `status` – aktualny status rezerwacji (np. opłacona, anulowana)
- `kwota_calkowita` – łączna wartość wszystkich biletów w ramach transakcji
  
  
### `szczegoly_rezerwacji`
  <!-- bardziej szczegółowe dane dla każdego biletu (typ, miejsce itp) -->
  Szczegółowe pozycje rezerwacji opisujące pojedyncze bilety i zarezerwowane miejsca

- `id` (PK) – unikalny identyfikator biletu
- `rezerwacja_id` (FK) – identyfikator rezerwacji
- `seans_id` (FK) – identyfikator seansu (zapewniający unikalność miejsca w ramach seansu na poziomie bazy danych)
- `rzad` – numer zarezerwowanego rzędu w sali
- `numer_miejsca` – numer zarezerwowanego fotela w danym rzędzie
- `typ_biletu` – typ biletu (np. normalny,ulgowy,vip)
- `cena_biletu` – cena biletu z uwzględnionymi zniżkami i kosztami dodatkowymi (np. okulary 3D)
