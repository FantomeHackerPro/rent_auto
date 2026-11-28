package fr.ece.rentauto.services;

import fr.ece.rentauto.configs.AppException;
import fr.ece.rentauto.controllers.dtos.PaymentConfirmationRequestDTO;
import fr.ece.rentauto.domaines.entities.PaymentEntity;
import fr.ece.rentauto.controllers.dtos.PaymentRequestDTO;
import fr.ece.rentauto.domaines.enumerations.PaymentStatus;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    List<PaymentEntity> getPaymentByAgencyId(PaymentStatus status, Long agencyId);
    List<PaymentEntity> getPayments(Long contractId);
    PaymentEntity getPayment(Long id) throws AppException;
    void  addPayment(PaymentRequestDTO request) throws AppException;
    void  confirmPayment(PaymentConfirmationRequestDTO request) throws AppException;
    void updatePayment(Long id, PaymentRequestDTO request) throws AppException;
    void deletePayment(Long id);
    List<BigDecimal> getDailyTotals(int i, Long agencyId);
}
