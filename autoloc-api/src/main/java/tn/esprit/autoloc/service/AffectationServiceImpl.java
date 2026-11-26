package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    // -------------------------------------------------------------------------
    // 1. Affecter une réservation à un client
    // -------------------------------------------------------------------------
    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));

        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec nom=" + nom + " et prénom=" + prenom));

        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);
        log.info("Réservation {} affectée au client {} {}", idReservation, nom, prenom);
        return toReservationResponseDTO(saved);
    }

    // -------------------------------------------------------------------------
    // 2. Affecter un équipement à un véhicule
    // -------------------------------------------------------------------------
    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        vehicule.addEquipement(equipement);
        Vehicule saved = vehiculeRepository.save(vehicule);
        log.info("Equipement {} affecté au véhicule {}", idEquipement, idVehicule);
        return toVehiculeDTO(saved);
    }

    // -------------------------------------------------------------------------
    // 3. Affecter une maintenance à un véhicule (par immatriculation)
    // -------------------------------------------------------------------------
    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable avec immatriculation=" + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);

        // Mettre le véhicule en maintenance
        vehicule.addMaintenance(maintenance);
        vehicule.setStatut(StatutVehicule.MAINTENANCE);

        Vehicule saved = vehiculeRepository.save(vehicule);
        log.info("Maintenance '{}' affectée au véhicule {}", description, immatriculation);
        return toVehiculeDTO(saved);
    }

    // -------------------------------------------------------------------------
    // 4. Affecter un contrat à une réservation (première confirmée sans contrat)
    // -------------------------------------------------------------------------
    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        List<Reservation> candidates = reservationRepository
                .findFirstByStatutAndContratIsNull(StatutReservation.CONFIRMEE);

        if (candidates.isEmpty()) {
            throw new IllegalStateException(
                    "Aucune réservation confirmée sans contrat disponible.");
        }

        Reservation reservation = candidates.get(0);

        // Mettre à jour les dates de la réservation si fournies
        if (dateDebut != null) reservation.setDateDebut(dateDebut);
        if (dateFin != null) reservation.setDateFin(dateFin);
        reservationRepository.save(reservation);

        // Calculer le montant total
        BigDecimal montantTotal = calculerMontant(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.save(contrat);
        log.info("Contrat créé et affecté à la réservation {}", reservation.getIdReservation());
        return toContratDTO(saved);
    }

    // -------------------------------------------------------------------------
    // 5. Créer une réservation et son contrat associé
    // -------------------------------------------------------------------------
    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        Client client = clientRepository.findById(requestDTO.getIdClient())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.getIdClient()));

        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getIdVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", requestDTO.getIdVehicule()));

        if (vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new IllegalStateException(
                    "Le véhicule " + vehicule.getImmatriculation() + " n'est pas disponible.");
        }

        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        Reservation savedReservation = reservationRepository.save(reservation);

        // Marquer le véhicule comme LOUE
        vehicule.setStatut(StatutVehicule.LOUE);
        vehiculeRepository.save(vehicule);

        // Calculer le montant
        BigDecimal montantTotal = calculerMontant(savedReservation);

        // Créer le contrat associé
        Contrat contrat = new Contrat();
        contrat.setDateSignature(
                requestDTO.getDateSignature() != null ? requestDTO.getDateSignature() : LocalDate.now());
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(savedReservation);
        contratRepository.save(contrat);

        log.info("Réservation {} et contrat créés pour le client {} {}, véhicule {}",
                savedReservation.getIdReservation(), client.getNom(), client.getPrenom(),
                vehicule.getImmatriculation());

        return toReservationResponseDTO(savedReservation);
    }

    // =========================================================================
    // Méthodes utilitaires de mapping
    // =========================================================================

    private BigDecimal calculerMontant(Reservation reservation) {
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null
                || reservation.getVehicule() == null
                || reservation.getVehicule().getTarifJournalier() == null) {
            return BigDecimal.ZERO;
        }
        long jours = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());
        if (jours <= 0) jours = 1;
        return reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }

    private ReservationResponseDTO toReservationResponseDTO(Reservation r) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(r.getIdReservation());
        dto.setDateDebut(r.getDateDebut());
        dto.setDateFin(r.getDateFin());
        dto.setStatut(r.getStatut());

        if (r.getClient() != null) {
            dto.setIdClient(r.getClient().getIdClient());
            dto.setNomClient(r.getClient().getNom());
            dto.setPrenomClient(r.getClient().getPrenom());
        }
        if (r.getVehicule() != null) {
            dto.setIdVehicule(r.getVehicule().getIdVehicule());
            dto.setImmatriculationVehicule(r.getVehicule().getImmatriculation());
            dto.setMarqueVehicule(r.getVehicule().getMarque());
            dto.setModeleVehicule(r.getVehicule().getModele());
        }
        if (r.getContrat() != null) {
            dto.setIdContrat(r.getContrat().getIdContrat());
        }
        return dto;
    }

    private VehiculeDTO toVehiculeDTO(Vehicule v) {
        VehiculeDTO dto = new VehiculeDTO();
        dto.setIdVehicule(v.getIdVehicule());
        dto.setImmatriculation(v.getImmatriculation());
        dto.setMarque(v.getMarque());
        dto.setModele(v.getModele());
        dto.setCategorie(v.getCategorie());
        dto.setTarifJournalier(v.getTarifJournalier());
        dto.setStatut(v.getStatut());

        if (v.getAgence() != null) {
            dto.setIdAgence(v.getAgence().getIdAgence());
            dto.setNomAgence(v.getAgence().getNom());
        }
        if (v.getEquipements() != null) {
            dto.setEquipements(
                    v.getEquipements().stream()
                            .map(Equipement::getLibelle)
                            .collect(Collectors.toSet()));
        }
        return dto;
    }

    private ContratDTO toContratDTO(Contrat c) {
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(c.getIdContrat());
        dto.setDateSignature(c.getDateSignature());
        dto.setMontantTotal(c.getMontantTotal());
        dto.setValide(c.isValide());

        Reservation r = c.getReservation();
        if (r != null) {
            dto.setIdReservation(r.getIdReservation());
            dto.setDateDebutReservation(r.getDateDebut());
            dto.setDateFinReservation(r.getDateFin());

            if (r.getClient() != null) {
                dto.setIdClient(r.getClient().getIdClient());
                dto.setNomClient(r.getClient().getNom());
                dto.setPrenomClient(r.getClient().getPrenom());
            }
            if (r.getVehicule() != null) {
                dto.setIdVehicule(r.getVehicule().getIdVehicule());
                dto.setImmatriculationVehicule(r.getVehicule().getImmatriculation());
            }
        }
        return dto;
    }
}
