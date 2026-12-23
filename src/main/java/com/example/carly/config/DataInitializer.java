package com.example.carly.config;

import com.example.carly.model.LicenseCategory;
import com.example.carly.model.Pricing;
import com.example.carly.model.User;
import com.example.carly.repository.PricingRepository;
import com.example.carly.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_EMAIL = "admin@autoecole.com";

    @Bean
    CommandLineRunner initPricing(PricingRepository pricingRepository,
                                  UserRepository userRepository,
                                  PasswordEncoder passwordEncoder,
                                  @Value("${ADMIN_PASSWORD:}") String adminPassword) {
        return args -> {
            if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
                if (adminPassword == null || adminPassword.isBlank()) {
                    log.warn("ADMIN_PASSWORD is not set: default admin user was not created");
                } else {
                    User admin = new User();
                    admin.setEmail(ADMIN_EMAIL);
                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    admin.setName("Administrateur");
                    admin.setRole("ADMIN");
                    userRepository.save(admin);
                    log.info("Initialized default admin user");
                }
            }

            if (pricingRepository.findByLicenseCategoryAndActiveTrue(LicenseCategory.B).isEmpty()) {
                Pricing pricingB = new Pricing();
                pricingB.setLicenseCategory(LicenseCategory.B);
                pricingB.setBaseCourseFee(new BigDecimal("30000"));
                pricingB.setExamUnitFee(new BigDecimal("2000"));
                pricingB.setStampUnitFee(new BigDecimal("300"));
                pricingB.setMaxVehicles(2);
                pricingB.setCandidatesPerVehicle(20);
                pricingB.setActive(true);
                pricingRepository.save(pricingB);
                log.info("Initialized default pricing for Category B");
            }
        };
    }
}
