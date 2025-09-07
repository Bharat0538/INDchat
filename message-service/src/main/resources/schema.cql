-- Cassandra schema initialization for message service
-- This script creates the keyspace and tables needed for the message service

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

-- Create additional indexes if needed
-- CREATE INDEX IF NOT EXISTS idx_messages_sender ON messages (sender_id);
-- CREATE INDEX IF NOT EXISTS idx_messages_timestamp ON messages (timestamp);

DESCRIBE TABLES;
