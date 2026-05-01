package com.rental.platform.config;

import com.rental.platform.model.Asset;
import com.rental.platform.model.AssetCategory;
import com.rental.platform.model.Role;
import com.rental.platform.model.User;
import com.rental.platform.repository.AssetRepository;
import com.rental.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = User.builder()
            .fullName("Platform Admin")
            .email("admin@trustrent.io")
            .passwordHash(passwordEncoder.encode("Admin@123"))
            .roles(Set.of(Role.ADMIN))
            .trustScore(96)
            .trustLevel("HIGH")
            .build();

        User owner = User.builder()
            .fullName("Olivia Owner")
            .email("owner@trustrent.io")
            .passwordHash(passwordEncoder.encode("Owner@123"))
            .roles(Set.of(Role.OWNER))
            .trustScore(88)
            .trustLevel("HIGH")
            .build();

        User renter = User.builder()
            .fullName("Ryan Renter")
            .email("renter@trustrent.io")
            .passwordHash(passwordEncoder.encode("Renter@123"))
            .roles(Set.of(Role.RENTER))
            .trustScore(74)
            .trustLevel("MEDIUM")
            .build();

        userRepository.save(admin);
        userRepository.save(owner);
        userRepository.save(renter);

        assetRepository.save(Asset.builder()
            .name("Mirrorless Camera Kit")
            .description("4K mirrorless camera with tripod and two lenses.")
            .category(AssetCategory.CAMERA)
            .dailyRate(new BigDecimal("55.00"))
            .securityDeposit(new BigDecimal("150.00"))
            .location("Bangalore")
            .owner(owner)
            .available(true)
            .conditionNotes("Excellent")
            .build());

        assetRepository.save(Asset.builder()
            .name("Concrete Drill")
            .description("Heavy duty drill for construction and renovation tasks.")
            .category(AssetCategory.TOOL)
            .dailyRate(new BigDecimal("22.50"))
            .securityDeposit(new BigDecimal("80.00"))
            .location("Mumbai")
            .owner(owner)
            .available(true)
            .conditionNotes("Minor surface wear")
            .build());
    }
}
