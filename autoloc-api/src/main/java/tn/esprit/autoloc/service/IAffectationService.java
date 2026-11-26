package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.time.LocalDate;

public interface IAffectationService {

    /**
     * Affecte une réservation à un client identifié par nom et prénom.
     */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    /**
     * Affecte un équipement à un véhicule.
     */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    /**
     * Crée une maintenance et l'affecte au véhicule identifié par son immatriculation.
     */
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    /**
     * Crée un contrat et l'affecte à la première réservation confirmée sans contrat.
     */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    /**
     * Crée une réservation et son contrat associé en une seule transaction.
     */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
