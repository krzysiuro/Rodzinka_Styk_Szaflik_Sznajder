package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation-history")
public class ReservationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "date_of_change", nullable = false)
    private LocalDateTime DateOfChange = LocalDateTime.now();

    private String comment;

    public ReservationHistory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public LocalDateTime getDateOfChange() { return DateOfChange; }
    public void setDateOfChange(LocalDateTime dateOfChange) { this.DateOfChange = dateOfChange; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
