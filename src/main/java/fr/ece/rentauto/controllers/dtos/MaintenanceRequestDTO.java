package fr.ece.rentauto.controllers.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MaintenanceRequestDTO {

    @NotNull
    private LocalDate startDate;

    @NotBlank
    private String description;

    @NotNull
    private Long vehicleId;

}
