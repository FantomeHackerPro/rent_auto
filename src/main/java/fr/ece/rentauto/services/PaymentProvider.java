package fr.ece.rentauto.services;

import fr.ece.rentauto.configs.AppException;
import fr.ece.rentauto.controllers.dtos.PaymentConfirmationRequestDTO;
import fr.ece.rentauto.domaines.entities.BookingEntity;
import fr.ece.rentauto.domaines.entities.ContractEntity;
import fr.ece.rentauto.domaines.entities.PaymentEntity;
import fr.ece.rentauto.controllers.dtos.PaymentRequestDTO;
import fr.ece.rentauto.domaines.entities.VehicleEntity;
import fr.ece.rentauto.domaines.enumerations.BookingStatus;
import fr.ece.rentauto.domaines.enumerations.PaymentMode;
import fr.ece.rentauto.domaines.enumerations.PaymentStatus;
import fr.ece.rentauto.domaines.enumerations.VehicleStatus;
import fr.ece.rentauto.domaines.mappers.PaymentMapper;
import fr.ece.rentauto.repositories.BookingRepository;
import fr.ece.rentauto.repositories.PaymentRepository;
import fr.ece.rentauto.repositories.VehicleRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class PaymentProvider implements PaymentService{

    private PaymentRepository paymentRepository;
    private ContractService contractService;
    private BookingRepository  bookingRepository;
    private VehicleRepository vehicleRepository;

    @Override
    public List<PaymentEntity> getPaymentByAgencyId(PaymentStatus status, Long agencyId) {
        return this.paymentRepository.findByStatusAndAgencyId(status, agencyId);
    }

    @Override
    public List<PaymentEntity> getPayments(Long contractId) {
        return this.paymentRepository.findByContractId(contractId);
    }

    @Override
    public PaymentEntity getPayment(Long id) throws AppException {
        return this.paymentRepository.findById(id).orElseThrow(() -> new AppException("Payment not found.", HttpStatus.NOT_FOUND.value()));
    }

    @Transactional
    @Override
    public void addPayment(PaymentRequestDTO request) throws AppException {
        PaymentEntity paymentToAdd = PaymentMapper.mapToPaymentToAdd(request);
        ContractEntity contract = contractService.getContract(request.getContractId());
        paymentToAdd.setContract(contract);

        BookingEntity booking = contract.getBooking();
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        this.paymentRepository.save(paymentToAdd);
    }

    @Override
    public void confirmPayment(PaymentConfirmationRequestDTO request) throws AppException {
        PaymentEntity payment = this.getPayment(request.getPaymentId());

        if (request.isValidation()) {
            payment.setStatus(PaymentStatus.CONFIRMED);

            VehicleEntity vehicle = payment.getContract().getBooking().getVehicle();
            vehicle.setStatus(VehicleStatus.RENT);
            vehicleRepository.save(vehicle);
        }else{
            payment.setStatus(PaymentStatus.CANCELLED);
            BookingEntity booking = payment.getContract().getBooking();
            BigDecimal amount = booking.getContract().getPayments().stream().map(PaymentEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            if (amount.compareTo(BigDecimal.ZERO) == 0) {
                booking.setStatus(BookingStatus.CANCELLED);
                bookingRepository.save(booking);

                VehicleEntity vehicle = booking.getVehicle();
                vehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);
            }
        }

        this.paymentRepository.save(payment);
    }

    @Transactional
    @Override
    public void updatePayment(Long id, PaymentRequestDTO request) throws AppException {
        PaymentEntity paymentToUpdate = PaymentMapper.mapToPaymentToAdd(request);
        paymentToUpdate.setContract(contractService.getContract(request.getContractId()));
        this.paymentRepository.save(PaymentMapper.mapToPaymentToUpdate(this.getPayment(id), request));
    }

    @Transactional
    @Override
    public void deletePayment(Long id) {

    }

    @Override
    public List<BigDecimal> getDailyTotals(int days, Long agencyId) {
        LocalDate startDate = LocalDate.now().minusDays(days - 1L);
        if (agencyId == null) {
            return Collections.nCopies(days, BigDecimal.ZERO);
        }

        List<Object[]> rows = paymentRepository.sumPaymentsPerDayByAgencySinceAndStatus(
                agencyId,
                startDate,
                PaymentStatus.CONFIRMED
        );

        Map<LocalDate, BigDecimal> totalsByDay = rows.stream()
                .collect(Collectors.toMap(
                        row -> extractLocalDate(row[0]),
                        row -> (row[1] instanceof BigDecimal bd) ? bd : new BigDecimal(row[1].toString())
                ));

        List<BigDecimal> series = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            series.add(totalsByDay.getOrDefault(date, BigDecimal.ZERO));
        }
        return series;
    }

    private LocalDate extractLocalDate(Object value) {
        if (value instanceof LocalDate ld) {
            return ld;
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return LocalDate.parse(value.toString().substring(0, 10));
    }
}
