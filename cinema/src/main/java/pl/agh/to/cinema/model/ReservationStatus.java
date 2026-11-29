package pl.agh.to.cinema.model;

public enum ReservationStatus {
    CREATED,
    WAITING_FOR_PAYMENT,
    PAYED,
    REALISED, // seans się odbył
    CANCELED,
    EXPIRED       // nieopłacona w wyznaczonym czasie
}
