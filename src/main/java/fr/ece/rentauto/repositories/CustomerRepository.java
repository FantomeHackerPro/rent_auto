package fr.ece.rentauto.repositories;

import fr.ece.rentauto.domaines.entities.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    @Query("""
            SELECT COUNT(DISTINCT c.id)
            FROM CustomerEntity c
            JOIN c.bookings b
            JOIN b.vehicle v
            WHERE v.agency.id = :agencyId
              AND c.deletedAt IS NULL
              AND b.deletedAt IS NULL
            """)
    long countDistinctByAgencyId(@Param("agencyId") Long agencyId);

    @Query("""
            SELECT CAST(c.createdAt AS date), COUNT(c.id)
            FROM CustomerEntity c
            WHERE c.createdAt >= :startDateTime
              AND c.deletedAt IS NULL
            GROUP BY CAST(c.createdAt AS date)
            ORDER BY CAST(c.createdAt AS date) ASC
            """)
    List<Object[]> countCreatedPerDaySince(@Param("startDateTime") LocalDateTime startDateTime);
}
