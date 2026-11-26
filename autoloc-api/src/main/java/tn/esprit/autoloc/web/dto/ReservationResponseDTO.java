package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {

    private Long idReservation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;

    // Client info
    private Long idClient;
    private String nomClient;
    private String prenomClient;

    // Vehicule info
    private Long idVehicule;
    private String immatriculationVehicule;
    private String marqueVehicule;
    private String modeleVehicule;

    // Contrat info (optionnel)
    private Long idContrat;
}
