package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "seance")
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "startDate", nullable = false)
    private LocalDateTime startDate;

    @Positive
    @Column(name = "ticketCost", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketCost;

    @Positive
    @Column(name = "max_ticket_reservation", nullable = false)
    private Integer maxTicketReservation;

    public Seance() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public BigDecimal getTicketCost() { return ticketCost; }
    public void setTicketCost(BigDecimal ticketCost) { this.ticketCost = ticketCost; }

    public Integer getMaxTicketReservation() { return maxTicketReservation; }
    public void setMaxTicketReservation(Integer maxTicketReservation) { this.maxTicketReservation = maxTicketReservation; }
}
