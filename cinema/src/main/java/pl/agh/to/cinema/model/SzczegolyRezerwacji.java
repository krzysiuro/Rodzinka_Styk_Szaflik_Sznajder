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
    private Rezerwacja rezerwacja;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seans_id", nullable = false)
    private Seans seans;

    @Positive
    @Column(nullable = false)
    private Integer rzad;

    @Positive
    @Column(name = "numer_miejsca", nullable = false)
    private Integer numerMiejsca;

    @Enumerated(EnumType.STRING)
    @Column(name = "typ_biletu", nullable = false)
    private TypBiletu typBiletu;

    @Column(name = "cena_biletu", nullable = false, precision = 10, scale = 2)
    private BigDecimal cenaBiletu;

    public SzczegolyRezerwacji() {}

    // gettery i settery

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Rezerwacja getRezerwacja() { return rezerwacja; }
    public void setRezerwacja(Rezerwacja rezerwacja) { this.rezerwacja = rezerwacja; }

    public Seans getSeans() { return seans; }
    public void setSeans(Seans seans) { this.seans = seans; }

    public Integer getRzad() { return rzad; }
    public void setRzad(Integer rzad) { this.rzad = rzad; }

    public Integer getNumerMiejsca() { return numerMiejsca; }
    public void setNumerMiejsca(Integer numerMiejsca) { this.numerMiejsca = numerMiejsca; }

    public TypBiletu getTypBiletu() { return typBiletu; }
    public void setTypBiletu(TypBiletu typBiletu) { this.typBiletu = typBiletu; }

    public BigDecimal getCenaBiletu() { return cenaBiletu; }
    public void setCenaBiletu(BigDecimal cenaBiletu) { this.cenaBiletu = cenaBiletu; }
}
