package com.rental.platform.repository;

import com.rental.platform.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByAssetId(UUID assetId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.reviewedUser.id = :userId")
    Double averageRatingForUser(@Param("userId") UUID userId);
}
