package pl.agh.to.cinema.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.agh.to.cinema.dto.CinemaStatsResponse;
import pl.agh.to.cinema.service.ReportService;

import java.time.LocalDate;

@RestController @RequestMapping(path = "/reports") @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/stats")
    public CinemaStatsResponse getCinemaStats(@RequestParam(required = false) LocalDate from,
                                              @RequestParam(required = false) LocalDate to,
                                              @RequestParam(required = false, defaultValue = "MONTH") String groupBy) {
        return reportService.getCinemaStats(from, to, groupBy);
    }

}
