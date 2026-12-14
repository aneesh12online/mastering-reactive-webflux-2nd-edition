package com.aneesh.seatflow.security;

import com.aneesh.seatflow.SeatFlowProperties;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Creates the admin account if a password was configured. */
@Component
public class AdminSeeder implements ApplicationRunner {

    private final AccountService service;
    private final AccountRepository accounts;
    private final SeatFlowProperties properties;

    public AdminSeeder(AccountService service,
            AccountRepository accounts,
            SeatFlowProperties properties) {
        this.service = service;
        this.accounts = accounts;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        String password = properties.adminPassword();
        if (!StringUtils.hasText(password)) {
            return;
        }
        // Startup runs on the main thread, so blocking is safe
        accounts.findByUsername("admin")
                .switchIfEmpty(
                        service.create("admin", password, "ADMIN"))
                .block();
    }
}
