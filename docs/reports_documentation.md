# Moduł raportów i statystyk kina (`/reports`)

Moduł udostępnia zbiorcze statystyki biznesowe i operacyjne kina, obejmujące podsumowanie liczby zasobów, przychody, frekwencję, wskaźnik anulowań oraz rankingi.

## Endpoint

### `GET /reports/stats`

* **Wymagane role:** `ADMIN` lub `MANAGER`
* **Autoryzacja:** brak tokena zwraca `401 Unauthorized`

#### Parametry zapytania

| Parametr  | Typ         | Wymagany | Domyślna wartość | Opis |
|-----------|-------------|----------|------------------|------|
| `from`    | `LocalDate` | Nie      | `null`           | Początek zakresu dat (`YYYY-MM-DD`). Przeliczany na początek dnia (`00:00:00`). |
| `to`      | `LocalDate` | Nie      | `null`           | Koniec zakresu dat (`YYYY-MM-DD`). Przeliczany na koniec dnia (`23:59:59.999...`). |
| `groupBy` | `String`    | Nie      | `MONTH`          | Sposób grupowania przychodów i liczby gości: `MONTH`, `QUARTER` lub `YEAR` (wielkość liter nie ma znaczenia). |

W ramach pojedynczego zapytania moduł zwraca:

- **Podstawowe statystyki kina (stan ogólny):**
  Aktualna liczba filmów, sal kinowych, zarejestrowanych klientów (`CLIENT`), wszystkich rezerwacji w systemie oraz nadchodzących seansów (z datą rozpoczęcia późniejszą niż bieżąca chwila).

- **Przychody i liczba gości:**
  Łączne podsumowanie przychodu oraz liczby sprzedanych biletów w wybranym przedziale czasu, a także ich szczegółowy rozkład na okresy (miesięczne, kwartalne lub roczne). Wszystkie kalkulacje wykluczają rezerwacje o statusie `CANCELED`.

- **Wskaźnik anulowań:**
  Procentowy udział anulowanych rezerwacji (`CANCELED`) względem wszystkich rezerwacji złożonych w wybranym okresie.

- **Rankingi:**
  - *Najpopularniejsze filmy* – do 10 filmów z największą liczbą sprzedanych biletów oraz wygenerowanym przychodem.
  - *Najpopularniejsze gatunki filmowe* – zestawienie gatunków posortowane według liczby sprzedanych biletów oraz przychodu.
  - *Najwyżej oceniane filmy* – do 10 filmów posiadających średnią ocenę, posortowanych malejąco.
  - *Najpopularniejsze godziny seansów* – analiza godzin rozpoczęcia seansów pod kątem ich liczby oraz liczby sprzedanych biletów.

- **Obłożenie sal:**
  Zestawienie dla każdej sali osobno, zawierające liczbę odbytych seansów, liczbę sprzedanych biletów oraz procentowe zapełnienie obliczone na podstawie pojemności sali.
