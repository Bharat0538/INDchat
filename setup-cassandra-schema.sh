#!/bin/bash

echo "🗃️  Setting up Cassandra schema for Message Service..."

# Check if Cassandra is running
if ! nc -z localhost 9042 2>/dev/null; then
    echo "❌ Cassandra is not running on localhost:9042"
    echo "💡 Please start the infrastructure services first:"
    echo "   ./start-dev.sh"
    exit 1
fi

echo "✅ Cassandra is running"

# Wait a bit for Cassandra to be fully ready
echo "⏳ Waiting for Cassandra to be fully ready..."
sleep 5

# Execute the schema
echo "📋 Creating keyspace and tables..."
docker exec -i $(docker ps -q -f "ancestor=cassandra:4.1") cqlsh localhost 9042 << 'EOF'
-- Create keyspace if it doesn't exist
CREATE KEYSPACE IF NOT EXISTS indchat_messages
WITH REPLICATION = {
    'class': 'SimpleStrategy',
    'replication_factor': 1
};

-- Use the keyspace
USE indchat_messages;

-- Create the messages table
CREATE TABLE IF NOT EXISTS messages (
    chat_id UUID,
    message_id UUID,
    sender_id UUID,
    content TEXT,
    message_type TEXT,
    media_url TEXT,
    status TEXT,
    timestamp TIMESTAMP,
    PRIMARY KEY (chat_id, message_id)
) WITH CLUSTERING ORDER BY (message_id ASC);
package com.indchat.message.config;
-- Verify the setup
DESCRIBE KEYSPACE indchat_messages;
DESCRIBE TABLE messages;
EOF

if [ $? -eq 0 ]; then
    echo "✅ Cassandra schema setup completed successfully!"
    echo "🚀 You can now run the message service locally:"
    echo "   cd message-service"
    echo "   ./run-local.sh"
else
    echo "❌ Failed to setup Cassandra schema"
    exit 1
fi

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
