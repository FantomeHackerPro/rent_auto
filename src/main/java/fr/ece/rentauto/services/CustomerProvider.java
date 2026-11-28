package fr.ece.rentauto.services;

import fr.ece.rentauto.configs.AppException;
import fr.ece.rentauto.controllers.dtos.UserRequestDTO;
import fr.ece.rentauto.domaines.entities.CustomerEntity;
import fr.ece.rentauto.controllers.dtos.CustomerRequestDTO;
import fr.ece.rentauto.domaines.enumerations.UserRole;
import fr.ece.rentauto.domaines.mappers.CustomerMapper;
import fr.ece.rentauto.repositories.CustomerRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CustomerProvider implements CustomerService{

    private CustomerRepository customerRepository;
    private UserService userService;

    @Override
    public List<CustomerEntity> getCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public CustomerEntity getCustomer(Long id) throws AppException {
        return customerRepository.findById(id).orElseThrow(() -> new AppException("Customer not found.", HttpStatus.NOT_FOUND.value()));
    }

    @Transactional
    @Override
    public CustomerEntity addCustomer(CustomerRequestDTO request) throws AppException {
        return customerRepository.save(CustomerMapper.mapToCustomerToAdd(request));
    }

    @Transactional
    @Override
    public void updateCustomer(Long id, CustomerRequestDTO request) throws AppException {
        customerRepository.save(CustomerMapper.mapToCustomerToUpdate(this.getCustomer(id), request));
    }

    @Transactional
    @Override
    public void deleteCustomer(Long id) {

    }

    @Override
    public long countByAgencyId(Long agencyId) {
        return this.customerRepository.countDistinctByAgencyId(agencyId);
    }

    @Override
    public List<Long> getDailyCounts(int days) {
        LocalDate startDate = LocalDate.now().minusDays(days - 1L);
        List<Object[]> rows = customerRepository.countCreatedPerDaySince(startDate.atStartOfDay());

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
