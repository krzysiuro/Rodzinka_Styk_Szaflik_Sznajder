package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "kategorie_filmow")
public class KategoriaFilmu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String typ;

    @NotBlank
    @Column(nullable = false)
    private String nazwa;

    public KategoriaFilmu() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTyp() { return typ; }
    public void setTyp(String typ) { this.typ = typ; }

    public String getNazwa() { return nazwa; }
    public void setNazwa(String nazwa) { this.nazwa = nazwa; }
}
