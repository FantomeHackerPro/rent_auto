package fr.ece.rentauto.repositories;

import fr.ece.rentauto.controllers.dtos.BookingResponseDTO;
import fr.ece.rentauto.domaines.entities.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
    @Query("""
            SELECT b
            FROM BookingEntity b
            JOIN b.vehicle v
            WHERE v.agency.id = :agencyId
            """)
    List<BookingEntity> findBookingByAgencyId(
            @Param("agencyId") Long agencyId
    );

    @Query("""
            SELECT CAST(b.createdAt AS date), COUNT(b.id)
            FROM BookingEntity b
            JOIN b.vehicle v
            WHERE v.agency.id = :agencyId
              AND b.createdAt >= :startDateTime
              AND b.deletedAt IS NULL
            GROUP BY CAST(b.createdAt AS date)
            ORDER BY CAST(b.createdAt AS date) ASC
            """)
    List<Object[]> countBookingsPerDayByAgencySince(
            @Param("agencyId") Long agencyId,
            @Param("startDateTime") LocalDateTime startDateTime
    );

    @Query("""
            SELECT b
            FROM BookingEntity b
            JOIN FETCH b.customer c
            JOIN FETCH b.vehicle v
            JOIN FETCH v.agency a
            WHERE a.id = :agencyId
              AND b.deletedAt IS NULL
            ORDER BY b.createdAt DESC
            """)
    List<BookingEntity> findRecentByAgencyId(@Param("agencyId") Long agencyId, Pageable pageable);

    @Query("""
            SELECT b
            FROM CustomerEntity c
            JOIN c.bookings b
            JOIN b.vehicle v
            WHERE v.agency.id = :agencyId
              AND c.deletedAt IS NULL
              AND b.deletedAt IS NULL
            ORDER BY b.createdAt DESC LIMIT :limit
            """)
    List<BookingEntity> findRecentBooking(Long agencyId, int limit);

    List<BookingEntity> findByCustomerId(Long customerId);
}
