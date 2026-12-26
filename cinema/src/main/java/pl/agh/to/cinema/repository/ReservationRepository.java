package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Reservation;
import pl.agh.to.cinema.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
        SELECT COUNT(r) FROM Reservation r WHERE
        (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to)""")
    long countAllInPeriod(@Param("from") LocalDateTime dateTimeFrom,@Param("to") LocalDateTime dateTimeTo);

    @Query(""" 
        SELECT COUNT(r) FROM Reservation r WHERE 
        r.status = :status AND (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to) """)
    long countByStatusInPeriod(@Param("status") ReservationStatus reservationStatus,
                               @Param("from") LocalDateTime dateTimeFrom, @Param("to") LocalDateTime dateTimeTo);

    interface PeriodStatsView {
        String getPeriod();
        BigDecimal getRevenue();
        long getGuestCount();
    }
    @Query(value = """
            SELECT
            CASE UPPER(:groupBy)
                WHEN 'YEAR'    THEN CAST(YEAR(r.date_of_reservation) AS VARCHAR)
                WHEN 'QUARTER' THEN CONCAT(YEAR(r.date_of_reservation), '-Q', QUARTER(r.date_of_reservation))
                ELSE CONCAT(YEAR(r.date_of_reservation), '-', LPAD(MONTH(r.date_of_reservation), 2, '0'))
            END AS period,
            COALESCE(SUM(d.ticket_cost), 0) AS revenue,
            COUNT(d.id) AS guestCount
        FROM reservations r
        JOIN reservation_details d ON d.reservation_id = r.id
        WHERE r.status <> 'CANCELED' AND (:from IS NULL OR r.date_of_reservation >= :from) AND (:to IS NULL OR r.date_of_reservation <= :to)
        GROUP BY period ORDER BY period
    """, nativeQuery = true)
    List<PeriodStatsView> getRevenueAndGuestsByPeriod( @Param("from") LocalDateTime start, @Param("to") LocalDateTime end,
                                                                       @Param("groupBy") String groupBy);

}
