package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    // Reservation fields
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long idVehicule;
    private Long idClient;

    // Contrat fields
    private LocalDate dateSignature;
}
