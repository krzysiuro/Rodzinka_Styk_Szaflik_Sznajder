package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Entity
@Table(
        name = "szczegoly_rezerwacji", // żeby nie dało się jednocześnie zarezerować
        uniqueConstraints = @UniqueConstraint(columnNames = {"seans_id", "rzad", "numer_miejsca"})
)
public class SzczegolyRezerwacji {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rezerwacja_id", nullable = false)
    private Reservation reservation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seans_id", nullable = false)
    private Seance seance;

    @Positive
    @Column(nullable = false)
    private Integer rzad;

    @Positive
    @Column(name = "numer_miejsca", nullable = false)
    private Integer numerMiejsca;

    @Enumerated(EnumType.STRING)
    @Column(name = "typ_biletu", nullable = false)
    private TicketType ticketType;

    @Column(name = "cena_biletu", nullable = false, precision = 10, scale = 2)
    private BigDecimal cenaBiletu;

    public SzczegolyRezerwacji() {}

    // gettery i settery

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reservation getRezerwacja() { return reservation; }
    public void setRezerwacja(Reservation reservation) { this.reservation = reservation; }

    public Seance getSeans() { return seance; }
    public void setSeans(Seance seance) { this.seance = seance; }

    public Integer getRzad() { return rzad; }
    public void setRzad(Integer rzad) { this.rzad = rzad; }

    public Integer getNumerMiejsca() { return numerMiejsca; }
    public void setNumerMiejsca(Integer numerMiejsca) { this.numerMiejsca = numerMiejsca; }

    public TicketType getTypBiletu() { return ticketType; }
    public void setTypBiletu(TicketType ticketType) { this.ticketType = ticketType; }

    public BigDecimal getCenaBiletu() { return cenaBiletu; }
    public void setCenaBiletu(BigDecimal cenaBiletu) { this.cenaBiletu = cenaBiletu; }
}
