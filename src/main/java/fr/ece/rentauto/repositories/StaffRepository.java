package fr.ece.rentauto.repositories;

import fr.ece.rentauto.domaines.entities.StaffEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffRepository extends JpaRepository<StaffEntity, Long> {
    List<StaffEntity> findByAgencyId(Long bookingId);
    long countByAgencyId(Long agencyId);
}
