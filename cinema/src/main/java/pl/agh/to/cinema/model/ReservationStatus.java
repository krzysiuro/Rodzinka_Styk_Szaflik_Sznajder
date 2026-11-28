package pl.agh.to.cinema.model;

public enum StatusRezerwacji {
    UTWORZONA,
    OCZEKUJACA_NA_PLATNOSC,
    OPLACONA,
    ZREALIZOWANA, // seans się odbył
    ANULOWANA,
    WYGASLA       // nieopłacona w wyznaczonym czasie
}
