# Model Bazy Danych

## Schemat

```mermaid
erDiagram

    UZYTKOWNICY {
        bigint id PK
    }

    FILMY {
        bigint id PK
    }

    KATEGORIE_FILMOW {
        bigint id PK
    }

    FILMY_KATEGORIE {
        bigint film_id FK
        bigint kategoria_id FK
    }

    SALE {
        bigint id PK
    }

    SEANSE {
        bigint id PK
    }

    REZERWACJE {
        bigint id PK
    }

    SZCZEGOLY_REZERWACJI {
        bigint id PK
    }

```

## Szczegółowy opis tabel

### `uzytkownicy`
  <!-- dane klienta, logowanie, role (administrator, kierownik, pracownicy kina, klienci) -->
  Przechowuje dane kont wszystkich użytkowników systemu (klientów oraz personelu)

  * `id` (PK) – unikalny identyfikator użytkownika
  * 

  
### `filmy`
  <!-- informacje o filmach, reżyser, data wydania, czas trwania itp -->
  Baza filmów wyświetlanych w kinie wraz z ich podstawowymi danymi

  * `id` (PK) – unikalny identyfikator filmu
  *

### `kategorie_filmow`
  <!-- słownik gatunków, kategorii wiekowych, format, wersja językowa (lektor, napisy itp) -->
  Słownik służący do klasyfikacji filmów (gatunki, kategorie wiekowe, formaty i wersje językowe)

  * `id` (PK) – unikalny identyfikator kategorii
  * 
  
### `filmy_kategorie`
  Tabela łącząca pomiędzy tabelami filmy oraz kategorie_filmow

  * `film_id` (FK) – identyfikator filmu
  * `kategoria_id` (FK) – identyfikator przypisanej kategorii 
  
### `seanse`
  <!-- harmonogram wyświetlania filmów -->
  Harmonogram wyświetlania poszczególnych filmów w konkretnych salach

  * `id` (PK) – unikalny identyfikator seansu
  
### `sale` 
  <!-- identyfikacja sal, dane o pojemności -->
  Przechowuje dane sal kinowych

  * `id` (PK) – unikalny identyfikator sali
  
### `rezerwacje`
  <!-- ogólne informacje o rezerwacji, kto, kiedy, za ile  -->
  Ogólne dane rezerwacji złożonej przez użytkownika na wybrany seans

  * `id` (PK) – unikalny identyfikator rezerwacji
  
  
### `szczegoly_rezerwacji`
  <!-- bardziej szczegółowe dane dla każdego biletu (typ, miejsce itp) -->
  Szczegółowe pozycje rezerwacji opisujące pojedyncze bilety i zarezerwowane miejsca

  * `id` (PK) – unikalny identyfikator biletu
