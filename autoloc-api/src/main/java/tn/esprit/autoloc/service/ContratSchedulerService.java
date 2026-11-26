package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Atelier 8 - Scheduler 1 :
 * Identifie tous les jours de la semaine (lundi–vendredi) à 7h du matin
 * les contrats arrivant à échéance sous 48 heures.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Exécuté du lundi au vendredi à 07:00.
     * Cron : "0 0 7 * * MON-FRI"
     *   - sec=0, min=0, heure=7, jour=*, mois=*, jourSemaine=MON-FRI
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate dateLimit = LocalDate.now().plusDays(2);
        List<Contrat> contratsProches = contratRepository.findContratsArrivantAEcheance(dateLimit);

        if (contratsProches.isEmpty()) {
            log.info("[Scheduler Contrats] Aucun contrat n'arrive à échéance dans les 48 prochaines heures.");
        } else {
            log.warn("[Scheduler Contrats] {} contrat(s) arrivent à échéance avant le {} :",
                    contratsProches.size(), dateLimit);
            contratsProches.forEach(c -> log.warn(
                    "  -> Contrat #{} | Réservation #{} | Fin : {} | Véhicule : {}",
                    c.getIdContrat(),
                    c.getReservation() != null ? c.getReservation().getIdReservation() : "N/A",
                    c.getReservation() != null ? c.getReservation().getDateFin() : "N/A",
                    c.getReservation() != null && c.getReservation().getVehicule() != null
                            ? c.getReservation().getVehicule().getImmatriculation() : "N/A"));
        }
    }
}
