package com.chat.talk.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.chat.talk.model.Message;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    // Optional queries for chat history
    List<Message> findBySender(String sender);
    List<Message> findByReceiver(String receiver);
    List<Message> findBySenderAndReceiver(String sender, String receiver);
}
