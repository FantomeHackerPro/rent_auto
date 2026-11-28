package fr.ece.rentauto.controllers.dtos;

import fr.ece.rentauto.domaines.enumerations.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentConfirmationRequestDTO {

    @NotNull
    private boolean validation;

    @NotNull
    private Long paymentId;

}
