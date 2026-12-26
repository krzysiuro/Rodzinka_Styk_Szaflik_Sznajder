package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Reservation;
import pl.agh.to.cinema.model.ReservationStatus;

import java.time.LocalDateTime;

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
}
