package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Contrats dont la date de fin de réservation arrive à échéance avant dateLimit (pour le scheduler).
     */
    @Query("SELECT c FROM Contrat c WHERE c.reservation.dateFin <= :dateLimit AND c.valide = true")
    List<Contrat> findContratsArrivantAEcheance(@Param("dateLimit") LocalDate dateLimit);
}
