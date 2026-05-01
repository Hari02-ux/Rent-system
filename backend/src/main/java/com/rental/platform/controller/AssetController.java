package com.rental.platform.controller;

import com.rental.platform.dto.AssetDtos;
import com.rental.platform.service.AssetService;
import com.rental.platform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;
    private final UserService userService;

    @GetMapping
    public List<AssetDtos.AssetResponse> listAvailableAssets() {
        return assetService.listAvailableAssets();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public List<AssetDtos.AssetResponse> listMine(Authentication authentication) {
        return assetService.listOwnedAssets(userService.getCurrentUser(authentication));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public AssetDtos.AssetResponse create(@Valid @RequestBody AssetDtos.AssetRequest request, Authentication authentication) {
        return assetService.createAsset(request, userService.getCurrentUser(authentication));
    }

    @PutMapping("/{assetId}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public AssetDtos.AssetResponse update(@PathVariable UUID assetId, @Valid @RequestBody AssetDtos.AssetRequest request,
                                          Authentication authentication) {
        return assetService.updateAsset(assetId, request, userService.getCurrentUser(authentication));
    }
}
