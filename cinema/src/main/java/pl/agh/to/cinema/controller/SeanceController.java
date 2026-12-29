package pl.agh.to.cinema.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.Seance;
import pl.agh.to.cinema.service.SeanceService;

@RestController
@RequestMapping("/seances")
public class SeanceController {
    private final SeanceService seanceService;

    public SeanceController(SeanceService seanceService){
        this.seanceService = seanceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Seance addSeance(@RequestBody Seance seance){
        return seanceService.addSeance(seance);
    }

    @PutMapping("/{id}")
    public Seance updateSeance(@PathVariable Long id, @RequestBody Seance seance){
        return seanceService.updateSeance(id,seance);
    }
}
