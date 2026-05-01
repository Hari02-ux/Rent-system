package com.rental.platform.repository;

import com.rental.platform.model.Asset;
import com.rental.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, UUID> {
    List<Asset> findByAvailableTrue();
    List<Asset> findByOwner(User owner);
}
