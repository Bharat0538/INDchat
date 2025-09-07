package com.indchat.message.repository;

import com.indchat.message.entity.Message;
import com.indchat.message.entity.MessagePrimaryKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MessageRepository extends CassandraRepository<Message, MessagePrimaryKey> {

    // Fixed: Using proper Cassandra query for message history
    @Query("SELECT * FROM messages WHERE chat_id = ?0 ORDER BY message_id DESC LIMIT ?1")
    List<Message> findByChatIdOrderByTimestampDesc(UUID chatId, int limit);

    @Query("SELECT * FROM messages WHERE chat_id = ?0 AND message_id IN ?1")
    List<Message> findByIds(UUID chatId, List<UUID> messageIds);

    @Query("DELETE FROM messages WHERE chat_id = ?0")
    void deleteByChatId(UUID chatId);

    @Query("SELECT * FROM messages WHERE message_id = ?0 ALLOW FILTERING")
    Optional<Message> findByMessageId(UUID messageId);

    // Fixed: Delete requires both partition key (chat_id) and clustering key (message_id)
    @Query("DELETE FROM messages WHERE chat_id = ?0 AND message_id = ?1")
    void deleteByMessageIdAndChatId(UUID chatId, UUID messageId);

    // Helper methods for pagination using token-based pagination
    @Query("SELECT * FROM messages WHERE chat_id = ?0 AND message_id > ?1 ORDER BY message_id ASC LIMIT ?2")
    List<Message> findByChatIdAfterMessageId(UUID chatId, UUID lastMessageId, int limit);

    @Query("SELECT * FROM messages WHERE chat_id = ?0 AND message_id < ?1 ORDER BY message_id DESC LIMIT ?2")
    List<Message> findByChatIdBeforeMessageId(UUID chatId, UUID lastMessageId, int limit);

    // Workaround: Get all messages for a user to find their conversations
    // This is not optimal but works with Cassandra limitations
    @Query("SELECT * FROM messages WHERE sender_id = ?0 ALLOW FILTERING")
    List<Message> findMessagesBySenderId(UUID senderId);

    // Get messages by status for unread functionality
    @Query("SELECT * FROM messages WHERE chat_id = ?0 AND status = ?1 ALLOW FILTERING")
    List<Message> findMessagesByChatIdAndStatus(UUID chatId, String status);
}
