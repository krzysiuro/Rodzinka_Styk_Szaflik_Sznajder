package pl.agh.to.cinema.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.Seance;
import pl.agh.to.cinema.service.SeanceService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/seances")
public class SeanceController {
    private final SeanceService seanceService;

    public SeanceController(SeanceService seanceService){
        this.seanceService = seanceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Seance addSeance(@RequestBody Seance seance){
        return seanceService.addSeance(seance);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Seance updateSeance(@PathVariable Long id, @RequestBody Seance seance){
        return seanceService.updateSeance(id,seance);
    }

    @GetMapping
    public List<Seance> getSeance(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) Long filmId,
            @RequestParam(required = false) Long roomId
            ){
        return seanceService.getSeances(date,from,to,filmId,roomId);
    }
}
