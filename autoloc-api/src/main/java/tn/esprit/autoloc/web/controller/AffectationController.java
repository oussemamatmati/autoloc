package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.web.dto.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectations", description = "Services d'affectation - Atelier 7")
public class AffectationController {

    private final IAffectationService affectationService;

    /**
     * Affecte une réservation à un client (par nom + prénom).
     * PUT /affectations/reservations/{idReservation}/client?nom=Dupont&prenom=Jean
     */
    @PutMapping("/reservations/{idReservation}/client")
    @Operation(summary = "Affecter une réservation à un client")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    /**
     * Affecte un équipement à un véhicule.
     * PUT /affectations/vehicules/{idVehicule}/equipements/{idEquipement}
     */
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    @Operation(summary = "Affecter un équipement à un véhicule")
    public VehiculeDTO affecterVehiculeAEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    /**
     * Crée une maintenance et l'affecte à un véhicule (par immatriculation).
     * POST /affectations/vehicules/{immatriculation}/maintenances
     */
    @PostMapping("/vehicules/{immatriculation}/maintenances")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Affecter une maintenance à un véhicule via son immatriculation")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @PathVariable String immatriculation,
            @RequestParam String description) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    /**
     * Crée un contrat et l'affecte à la première réservation confirmée sans contrat.
     * POST /affectations/contrats
     */
    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Affecter un contrat à une réservation confirmée sans contrat")
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    /**
     * Crée une réservation et son contrat associé en une seule opération atomique.
     * POST /affectations/reservations/avec-contrat
     */
    @PostMapping("/reservations/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une réservation et son contrat associé")
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
