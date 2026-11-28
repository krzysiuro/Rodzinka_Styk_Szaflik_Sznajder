package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historia_rezerwacji")
public class HistoriaRezerwacji {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rezerwacja_id", nullable = false)
    private Rezerwacja rezerwacja;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRezerwacji status;

    @Column(name = "data_zmiany", nullable = false)
    private LocalDateTime dataZmiany = LocalDateTime.now();

    private String komentarz;

    public HistoriaRezerwacji() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Rezerwacja getRezerwacja() { return rezerwacja; }
    public void setRezerwacja(Rezerwacja rezerwacja) { this.rezerwacja = rezerwacja; }

    public StatusRezerwacji getStatus() { return status; }
    public void setStatus(StatusRezerwacji status) { this.status = status; }

    public LocalDateTime getDataZmiany() { return dataZmiany; }
    public void setDataZmiany(LocalDateTime dataZmiany) { this.dataZmiany = dataZmiany; }

    public String getKomentarz() { return komentarz; }
    public void setKomentarz(String komentarz) { this.komentarz = komentarz; }
}
