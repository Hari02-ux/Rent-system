package com.rental.platform.controller;

import com.rental.platform.dto.DashboardDtos;
import com.rental.platform.service.DashboardService;
import com.rental.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping
    public DashboardDtos.DashboardResponse dashboard(Authentication authentication) {
        return dashboardService.getDashboard(userService.getCurrentUser(authentication));
    }
}
