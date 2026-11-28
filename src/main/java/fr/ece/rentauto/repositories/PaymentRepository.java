package fr.ece.rentauto.repositories;

import fr.ece.rentauto.domaines.entities.PaymentEntity;
import fr.ece.rentauto.domaines.enumerations.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    List<PaymentEntity> findByContractId(Long contractId);

    @Query("""
            SELECT p
            FROM PaymentEntity p
            JOIN p.contract c
            JOIN c.booking b
            JOIN b.vehicle v
            JOIN v.agency a
            WHERE p.status = :status
              AND a.id = :agencyId
              AND p.deletedAt IS NULL
            """)
    List<PaymentEntity> findByStatusAndAgencyId(
            @Param("status") PaymentStatus status,
            @Param("agencyId") Long agencyId
    );

    @Query("""
            SELECT p.paymentDate, COALESCE(SUM(p.amount), 0)
            FROM PaymentEntity p
            JOIN p.contract ct
            JOIN ct.booking b
            JOIN b.vehicle v
            WHERE v.agency.id = :agencyId
              AND p.paymentDate >= :startDate
              AND p.status = :status
              AND p.deletedAt IS NULL
            GROUP BY p.paymentDate
            ORDER BY p.paymentDate ASC
            """)
    List<Object[]> sumPaymentsPerDayByAgencySinceAndStatus(
            @Param("agencyId") Long agencyId,
            @Param("startDate") LocalDate startDate,
            @Param("status") PaymentStatus status
    );
}
