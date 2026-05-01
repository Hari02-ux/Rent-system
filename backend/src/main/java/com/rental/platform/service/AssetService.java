package com.rental.platform.service;

import com.rental.platform.dto.AssetDtos;
import com.rental.platform.exception.ApiException;
import com.rental.platform.model.Asset;
import com.rental.platform.model.User;
import com.rental.platform.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<AssetDtos.AssetResponse> listAvailableAssets() {
        return assetRepository.findByAvailableTrue().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AssetDtos.AssetResponse> listOwnedAssets(User owner) {
        return assetRepository.findByOwner(owner).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Asset findEntity(UUID assetId) {
        return assetRepository.findById(assetId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Asset not found"));
    }

    @Transactional
    public AssetDtos.AssetResponse createAsset(AssetDtos.AssetRequest request, User owner) {
        Asset asset = Asset.builder()
            .name(request.name())
            .description(request.description())
            .category(request.category())
            .dailyRate(request.dailyRate())
            .securityDeposit(request.securityDeposit())
            .location(request.location())
            .conditionNotes(request.conditionNotes())
            .available(request.available())
            .owner(owner)
            .build();
        Asset saved = assetRepository.save(asset);
        auditLogService.log("Asset", saved.getId().toString(), "CREATED", "Asset listed for rental");
        return toResponse(saved);
    }

    @Transactional
    public AssetDtos.AssetResponse updateAsset(UUID assetId, AssetDtos.AssetRequest request, User owner) {
        Asset asset = findEntity(assetId);
        if (!asset.getOwner().getId().equals(owner.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the owner can update this asset");
        }
        asset.setName(request.name());
        asset.setDescription(request.description());
        asset.setCategory(request.category());
        asset.setDailyRate(request.dailyRate());
        asset.setSecurityDeposit(request.securityDeposit());
        asset.setLocation(request.location());
        asset.setConditionNotes(request.conditionNotes());
        asset.setAvailable(request.available());
        Asset saved = assetRepository.save(asset);
        auditLogService.log("Asset", saved.getId().toString(), "UPDATED", "Asset details updated");
        return toResponse(saved);
    }

    private AssetDtos.AssetResponse toResponse(Asset asset) {
        return new AssetDtos.AssetResponse(
            asset.getId(),
            asset.getName(),
            asset.getDescription(),
            asset.getCategory(),
            asset.getDailyRate(),
            asset.getSecurityDeposit(),
            asset.getLocation(),
            asset.isAvailable(),
            asset.getConditionNotes(),
            asset.getOwner().getId(),
            asset.getOwner().getFullName()
        );
    }
}
