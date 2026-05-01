package com.stockmarket.config;

import com.stockmarket.service.StockService;
import com.stockmarket.service.UserService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(DataInitializer.class.getName());

    private final StockService stockService;
    private final UserService userService;

    public DataInitializer(StockService stockService, UserService userService) {
        this.stockService = stockService;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Initializing application data...");

        // Seed demo user (username: demo, password: demo123)
        try {
            userService.registerUser("demo", "demo@stockpulse.com", "Demo Trader", "demo123");
            log.info("Demo user created — username: demo, password: demo123");
        } catch (IllegalArgumentException e) {
            log.info("Demo user already exists.");
        }

        // Seed admin user (username: admin, password: admin123)
        try {
            userService.registerUser("admin", "admin@stockpulse.com", "Admin User", "admin123");
            log.info("Admin user created — username: admin, password: admin123");
        } catch (IllegalArgumentException e) {
            log.info("Admin user already exists.");
        }

        // Initialize stock data and start price updates
        stockService.initializeStocks();

        log.info("Data initialization complete. Server running at http://localhost:8080");
    }
}
