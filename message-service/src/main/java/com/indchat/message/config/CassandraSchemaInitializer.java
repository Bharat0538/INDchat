package com.indchat.message.config;

import com.datastax.oss.driver.api.core.CqlSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class CassandraSchemaInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(CassandraSchemaInitializer.class);

    @Autowired
    private CqlSession cqlSession;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing Cassandra schema...");

        try {
            // Read and execute the schema file
            ClassPathResource resource = new ClassPathResource("schema.cql");

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

                StringBuilder sqlBuilder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();

                    // Skip comments and empty lines
                    if (line.isEmpty() || line.startsWith("--")) {
                        continue;
                    }

                    sqlBuilder.append(line).append(" ");

                    // Execute statement when we hit a semicolon
                    if (line.endsWith(";")) {
                        String statement = sqlBuilder.toString().trim();
                        if (!statement.isEmpty()) {
                            logger.info("Executing: {}", statement);
                            cqlSession.execute(statement);
                        }
                        sqlBuilder.setLength(0);
                    }
                }
            }

            logger.info("Cassandra schema initialization completed successfully");

        } catch (Exception e) {
            logger.error("Failed to initialize Cassandra schema", e);
            throw e;
        }
    }
}
