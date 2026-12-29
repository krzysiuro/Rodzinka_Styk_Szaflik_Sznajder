package pl.agh.to.cinema.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.model.Seance;
import pl.agh.to.cinema.repository.FilmRepository;
import pl.agh.to.cinema.repository.SeanseRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeanceService {

    private final SeanseRepository seanseRepository;

    private final FilmRepository filmRepository;

    public SeanceService(SeanseRepository seanseRepository, FilmRepository filmRepository){
        this.seanseRepository = seanseRepository;
        this.filmRepository = filmRepository;
    }

    public void checkCollision(Seance newSeance){
        Long roomId = newSeance.getRoom().getId();
        LocalDateTime newStart = newSeance.getStartDate();
        LocalDateTime newEnd = newStart.plusMinutes(newSeance.getFilm().getTimeOfPlanMin());
        List<Seance> roomSeances = seanseRepository.findByRoom_Id(roomId);
        for (Seance aSpecificSeanceFromAllSeances : roomSeances){
            if (newSeance.getId() != null && newSeance.getId().equals(aSpecificSeanceFromAllSeances.getId())){
                continue;
            }
            LocalDateTime aSpecificSeanceFromAllSeancesStart = aSpecificSeanceFromAllSeances.getStartDate();

            LocalDateTime aSpecificSeanceFromAllSeancesEnd = aSpecificSeanceFromAllSeancesStart.plusMinutes(aSpecificSeanceFromAllSeances.getFilm().getTimeOfPlanMin());


            if (newStart.isBefore(aSpecificSeanceFromAllSeancesEnd) && aSpecificSeanceFromAllSeancesStart.isBefore(newEnd)){
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Seans koliduje czasowo z innym seansem w tej sali");
            }

        }
    }

    @Transactional
    public Seance addSeance(Seance seance){

        Long filmId = seance.getFilm().getId();

        Film film = filmRepository.findById(filmId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono filmu"));

        seance.setFilm(film);

        checkCollision(seance);

        return seanseRepository.save(seance);
    }

    @Transactional
    public Seance updateSeance(Long id, Seance updatedSeance){
        Seance existingSeance = seanseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"nie znaleziono seansu"));

        existingSeance.setFilm(updatedSeance.getFilm());
        existingSeance.setRoom(updatedSeance.getRoom());
        existingSeance.setStartDate(updatedSeance.getStartDate());
        existingSeance.setTicketCost(updatedSeance.getTicketCost());
        existingSeance.setMaxTicketReservation(updatedSeance.getMaxTicketReservation());

        checkCollision(existingSeance);

        return seanseRepository.save(existingSeance);
    }
}
