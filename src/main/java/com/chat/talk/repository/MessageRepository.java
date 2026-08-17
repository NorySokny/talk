package com.chat.talk.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.chat.talk.model.Message;
import com.chat.talk.model.User;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findBySenderOrReceiver(User sender, User receiver, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE (m.sender = :userA AND m.receiver = :userB) OR (m.sender = :userB AND m.receiver = :userA)")
    Page<Message> findConversation(@Param("userA") User userA, @Param("userB") User userB, Pageable pageable);
}
