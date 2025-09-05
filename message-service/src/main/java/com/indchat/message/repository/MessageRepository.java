package com.indchat.message.repository;

import com.indchat.message.entity.Message;
import com.indchat.message.entity.MessagePrimaryKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends CassandraRepository<Message, MessagePrimaryKey> {

    @Query("SELECT * FROM messages WHERE chat_id = ?0 ORDER BY timestamp DESC LIMIT ?1 OFFSET ?2")
    List<Message> findByChatIdOrderByTimestampDesc(UUID chatId, int limit, int offset);

    @Query("SELECT * FROM messages WHERE chat_id = ?0 AND message_id IN ?1")
    List<Message> findByIds(UUID chatId, List<UUID> messageIds);

    @Query("DELETE FROM messages WHERE chat_id = ?0")
    void deleteByChatId(UUID chatId);
}
