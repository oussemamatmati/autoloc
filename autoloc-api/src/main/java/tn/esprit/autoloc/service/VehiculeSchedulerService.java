package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Atelier 8 - Scheduler 2 :
 * Chaque jour à 1h du matin :
 *  - Passe les véhicules dont la location est terminée au statut DISPONIBLE.
 *  - Ferme les réservations concernées (StatutReservation.TERMINEE).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Exécuté tous les jours à 01:00.
     * Cron : "0 0 1 * * *"
     *   - sec=0, min=0, heure=1, jour=*, mois=*, jourSemaine=*
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesEtFermerReservations() {
        LocalDate aujourd_hui = LocalDate.now();

        // Réservations CONFIRMEES dont la date de fin est <= aujourd'hui
        List<Reservation> reservationsTerminees = reservationRepository
                .findByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, aujourd_hui);

        if (reservationsTerminees.isEmpty()) {
            log.info("[Scheduler Véhicules] Aucune réservation à clôturer ce jour ({}).", aujourd_hui);
            return;
        }

        log.info("[Scheduler Véhicules] {} réservation(s) à clôturer pour le {}.",
                reservationsTerminees.size(), aujourd_hui);

        for (Reservation reservation : reservationsTerminees) {
            // Fermer la réservation
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            // Remettre le véhicule à DISPONIBLE
            if (reservation.getVehicule() != null) {
                reservation.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(reservation.getVehicule());
                log.info(
                        "[Scheduler Véhicules] Réservation #{} -> TERMINEE | Véhicule {} -> DISPONIBLE",
                        reservation.getIdReservation(),
                        reservation.getVehicule().getImmatriculation());
            }
        }
    }
}
