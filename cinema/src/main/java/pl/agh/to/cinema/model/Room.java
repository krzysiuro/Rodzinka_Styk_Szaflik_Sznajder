package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "sale")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @Positive
    @Column(name = "number_of_rows", nullable = false)
    private Integer numberOfRows;

    @Positive
    @Column(name = "numberInARow", nullable = false)
    private Integer numbersInARow;

    @Column(name = "type_of_room", nullable = false)
    private String TypeOfRoom;

    public Room() {}

    // settery i gettery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getNumberOfRows() { return numberOfRows; }
    public void setNumberOfRows(Integer numberOfRows) { this.numberOfRows = numberOfRows; }

    public Integer getMiejscaWRzedzie() { return numbersInARow; }
    public void setMiejscaWRzedzie(Integer miejscaWRzedzie) { this.numbersInARow = miejscaWRzedzie; }

    public String getTypeOfRoom() { return TypeOfRoom; }
    public void setTypeOfRoom(String typeOfRoom) { this.TypeOfRoom = typeOfRoom; }
}
