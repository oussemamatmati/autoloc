package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Première réservation confirmée sans contrat.
     */
    @Query("SELECT r FROM Reservation r WHERE r.statut = :statut AND r.contrat IS NULL ORDER BY r.idReservation ASC")
    List<Reservation> findFirstByStatutAndContratIsNull(@Param("statut") StatutReservation statut);

    /**
     * Réservations dont le statut est CONFIRMEE et dateFin <= dateRef (pour le scheduler).
     */
    List<Reservation> findByStatutAndDateFinLessThanEqual(StatutReservation statut, LocalDate dateRef);
}
