package com.indchat.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * TODO: DELETE THIS FILE LATER - TEMPORARY DATABASE RESET FOR DEVELOPMENT
 *
 * This component clears and recreates the database schema on startup.
 * Only active in 'dev' profile for safety.
 */
@Component
@Profile("dev") // Only runs in dev profile for safety
public class DatabaseResetComponent implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseResetComponent.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        logger.warn("🚨 TEMPORARY: Resetting auth-service database - TODO: DELETE THIS LATER");

        try {
            // Drop existing tables
            logger.info("Dropping existing tables...");
            jdbcTemplate.execute("DROP TABLE IF EXISTS users CASCADE");
            jdbcTemplate.execute("DROP TABLE IF EXISTS otp_store CASCADE");

            logger.info("✅ Database reset completed for auth-service");
            logger.warn("⚠️  Remember to DELETE this DatabaseResetComponent later!");

        } catch (Exception e) {
            logger.error("❌ Error resetting database: {}", e.getMessage(), e);
        }
    }
}
