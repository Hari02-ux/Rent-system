package com.rental.platform.controller;

import com.rental.platform.dto.ReviewDtos;
import com.rental.platform.service.ReviewService;
import com.rental.platform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('RENTER','ADMIN')")
    public ReviewDtos.ReviewResponse create(@Valid @RequestBody ReviewDtos.ReviewRequest request,
                                            Authentication authentication) {
        return reviewService.create(request, userService.getCurrentUser(authentication));
    }

    @GetMapping("/assets/{assetId}")
    public List<ReviewDtos.ReviewResponse> byAsset(@PathVariable UUID assetId) {
        return reviewService.byAsset(assetId);
    }
}
