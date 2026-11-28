package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seance_id", nullable = false)
    private Seance seance;

    @Column(name = "date_of_reservation", nullable = false)
    private LocalDateTime dateOfReservation = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReservationDetails> details = new ArrayList<>();

    public Reservation() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUzytkownik() { return user; }
    public void setUzytkownik(User user) { this.user = user; }

    public Seance getSeans() { return seance; }
    public void setSeans(Seance seance) { this.seance = seance; }

    public LocalDateTime getDateOfReservation() { return dateOfReservation; }
    public void setDateOfReservation(LocalDateTime dateOfReservation) { this.dateOfReservation = dateOfReservation; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }

    public List<ReservationDetails> getDetails() { return details; }
    public void setDetails(List<ReservationDetails> details) { this.details = details; }
}
