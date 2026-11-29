package fr.ece.rentauto.services;

import fr.ece.rentauto.configs.AppException;
import fr.ece.rentauto.controllers.dtos.AmountEstimationRequestDTO;
import fr.ece.rentauto.controllers.dtos.BookingResponseDTO;
import fr.ece.rentauto.controllers.dtos.ContractRequestDTO;
import fr.ece.rentauto.domaines.entities.BookingEntity;
import fr.ece.rentauto.controllers.dtos.BookingRequestDTO;
import fr.ece.rentauto.domaines.entities.ContractEntity;
import fr.ece.rentauto.domaines.entities.VehicleEntity;
import fr.ece.rentauto.domaines.enumerations.VehicleStatus;
import fr.ece.rentauto.domaines.mappers.BookingMapper;
import fr.ece.rentauto.domaines.mappers.ContractMapper;
import fr.ece.rentauto.repositories.BookingRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Pageable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class BookingProvider implements BookingService {

    private BookingRepository bookingRepository;
    private CustomerService customerService;
    private VehicleService vehicleService;

    @Override
    public List<BookingEntity> getBookings() {
        return this.bookingRepository.findAll();
    }

    @Override
    public List<BookingEntity> getBookings(Long agencyId) {
        return this.bookingRepository.findBookingByAgencyId(agencyId);
    }

    @Override
    public List<BookingEntity> getBookingByCustomerId(Long customerId) {
        return this.bookingRepository.findByCustomerId(customerId);
    }

    @Override
    public BookingEntity getBooking(Long id) throws AppException {
        return this.bookingRepository.findById(id).orElseThrow(() -> new AppException("Booking not found.", HttpStatus.NOT_FOUND.value()));
    }

    @Transactional
    @Override
    public BookingEntity addBooking(BookingRequestDTO request) throws AppException {

        BookingEntity bookingToAdd = BookingMapper.mapToBookingToAdd(request);
        VehicleEntity vehicle = vehicleService.getVehicle(request.getVehicleId());
        vehicle.setStatus(VehicleStatus.RENT);
        bookingToAdd.setCustomer(customerService.getCustomer(request.getCustomerId()));
        bookingToAdd.setVehicle(vehicle);

        ContractRequestDTO contractRequest = new ContractRequestDTO();
        AmountEstimationRequestDTO amountEstimationRequest = new AmountEstimationRequestDTO();
        amountEstimationRequest.setAmount(vehicle.getDailyRate());
        amountEstimationRequest.setEndDate(request.getEndDate());
        amountEstimationRequest.setStartDate(request.getStartDate());
        contractRequest.setPrice(this.amountEstimation(amountEstimationRequest));
        ContractEntity contractToAdd = ContractMapper.mapToContractToAdd(contractRequest);

        bookingToAdd.setContract(contractToAdd);

        return this.bookingRepository.save(bookingToAdd);
    }

    @Transactional
    @Override
    public void updateBooking(Long id, BookingRequestDTO request) throws AppException {
        BookingEntity bookingToUpdate = BookingMapper.mapToBookingToUpdate(this.getBooking(id), request);
        VehicleEntity vehicle = vehicleService.getVehicle(request.getVehicleId());
//        bookingToUpdate.setCustomer(customerService.getCustomer(request.getCustomerId()));
        bookingToUpdate.setVehicle(vehicle);

        AmountEstimationRequestDTO amountEstimationRequest = new AmountEstimationRequestDTO();
        amountEstimationRequest.setAmount(vehicle.getDailyRate());
        amountEstimationRequest.setEndDate(request.getEndDate());
        amountEstimationRequest.setStartDate(request.getStartDate());

        ContractEntity contractToUpdate = bookingToUpdate.getContract();
        contractToUpdate.setPrice(this.amountEstimation(amountEstimationRequest));

        bookingToUpdate.setContract(contractToUpdate);

        this.bookingRepository.save(bookingToUpdate);
    }

    @Transactional
    @Override
    public void deleteBooking(BookingEntity booking) {

    }

    @Override

    public BigDecimal amountEstimation(AmountEstimationRequestDTO request) {
        int MONETARY_SCALE = 2;
        RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        // +1 to include both startDate and endDate (e.g., 22/11 to 24/11 = 3 days)
        long numberOfDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        return request.getAmount()
                .multiply(BigDecimal.valueOf(numberOfDays))
                .setScale(MONETARY_SCALE, ROUNDING_MODE);
    }

    @Override
    public List<String> getLastNDaysLabels(int count, Long agencyId) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6); // 7 jours inclus : J-6 à J
        LocalDateTime startDateTime = startDate.atStartOfDay();

        Map<LocalDate, Long> countsByDay = bookingRepository
                .countBookingsPerDayByAgencySince(agencyId, startDateTime)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((java.sql.Date) row[0]).toLocalDate(), // ou (LocalDate) row[0] selon le dialecte
                        row -> ((Number) row[1]).longValue()
                ));

        List<String> chartDates = new ArrayList<>();
        List<Long> bookingsSeries = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            LocalDate date = startDate.plusDays(i);
            chartDates.add(date.toString());
            bookingsSeries.add(countsByDay.getOrDefault(date, 0L));
        }
        return chartDates;
    }

    @Override
    public List<Long> getDailyCounts(int days, Long agencyId) {
        LocalDate startDate = LocalDate.now().minusDays(days - 1L);
        if (agencyId == null) {
            return Collections.nCopies(days, 0L);
        }

        List<Object[]> rows = bookingRepository.countBookingsPerDayByAgencySince(
                agencyId,
                startDate.atStartOfDay()
        );

        Map<LocalDate, Long> countsByDay = rows.stream()
                .collect(Collectors.toMap(
                        row -> extractLocalDate(row[0]),
                        row -> ((Number) row[1]).longValue()
                ));

        List<Long> series = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            series.add(countsByDay.getOrDefault(date, 0L));
        }
        return series;
    }

    @Override
    public List<BookingResponseDTO> findRecentBooking(Long agencyId, int count) {
        return BookingMapper.mapToBookingResponseList(this.bookingRepository.findRecentBooking(agencyId, count));
    }

    public List<String> getLastNDaysLabels(int days) {
        LocalDate startDate = LocalDate.now().minusDays(days - 1L);
        List<String> labels = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            labels.add(startDate.plusDays(i).toString());
        }
        return labels;
    }

    public List<BookingEntity> findRecentByAgencyId(Long agencyId, int limit) {
        if (agencyId == null) {
            return Collections.emptyList();
        }
        return bookingRepository.findRecentByAgencyId(agencyId, (Pageable) PageRequest.of(0, limit));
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
