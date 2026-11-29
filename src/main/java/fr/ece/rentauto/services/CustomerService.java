package fr.ece.rentauto.services;

import fr.ece.rentauto.configs.AppException;
import fr.ece.rentauto.domaines.entities.CustomerEntity;
import fr.ece.rentauto.controllers.dtos.CustomerRequestDTO;

import java.util.List;

public interface CustomerService {
    List<CustomerEntity> getCustomers();
    List<CustomerEntity> getCustomers(Long agencyId);
    CustomerEntity getCustomer(Long id) throws AppException;
    CustomerEntity addCustomer(CustomerRequestDTO request) throws AppException;
    void updateCustomer(Long id, CustomerRequestDTO request) throws AppException;
    void deleteCustomer(Long id);
    long countByAgencyId(Long agencyId);
    List<Long> getDailyCounts(Long agencyId, int i);
}
