package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratDTO {

    private Long idContrat;
    private LocalDate dateSignature;
    private BigDecimal montantTotal;
    private boolean valide;

    // Reservation info
    private Long idReservation;
    private LocalDate dateDebutReservation;
    private LocalDate dateFinReservation;

    // Client info
    private Long idClient;
    private String nomClient;
    private String prenomClient;

    // Vehicule info
    private Long idVehicule;
    private String immatriculationVehicule;
}
