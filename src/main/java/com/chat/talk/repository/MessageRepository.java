package com.chat.talk.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.chat.talk.model.Message;
import com.chat.talk.model.User;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    // Optional queries for chat history
    List<Message> findBySender(User sender);
    List<Message> findByReceiver(User receiver);
    List<Message> findBySenderAndReceiver(User sender, User receiver);
    List<Message> findBySenderUsername(String username);
    List<Message> findBySenderId(Long username);
    List<Message> findByReceiverUsername(String username);
    List<Message> findByReceiverId(Long username);

    Page<Message> findByReceiver(User receiver, Pageable pageable);
}
