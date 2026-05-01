package com.rental.platform.repository;

import com.rental.platform.model.Booking;
import com.rental.platform.model.BookingStatus;
import com.rental.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByRenter(User renter);
    List<Booking> findByAssetOwner(User owner);

    @Query("""
        select b from Booking b
        where b.asset.id = :assetId
          and b.status in :statuses
          and b.startDate <= :endDate
          and b.endDate >= :startDate
        """)
    List<Booking> findConflicts(
        @Param("assetId") UUID assetId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("statuses") List<BookingStatus> statuses
    );

    List<Booking> findByAssetId(UUID assetId);
}
