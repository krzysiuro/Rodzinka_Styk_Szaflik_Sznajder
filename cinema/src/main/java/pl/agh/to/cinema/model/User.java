package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "uzytkownicy")
public class Uzytkownik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String imie;

    @NotBlank
    @Column(nullable = false)
    private String nazwisko;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String login;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(name = "haslo_hash", nullable = false)
    private String hasloHash;

    @Column(name = "data_urodzenia")
    private LocalDate dataUrodzenia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Roles roles;

    public Uzytkownik() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHasloHash() { return hasloHash; }
    public void setHasloHash(String hasloHash) { this.hasloHash = hasloHash; }

    public LocalDate getDataUrodzenia() { return dataUrodzenia; }
    public void setDataUrodzenia(LocalDate dataUrodzenia) { this.dataUrodzenia = dataUrodzenia; }

    public Roles getRola() { return roles; }
    public void setRola(Roles roles) { this.roles = roles; }
}
