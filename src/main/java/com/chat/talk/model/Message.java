package com.chat.talk.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "chat_messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;
    
    @ManyToOne
    @JoinColumn(name="sender_id", nullable=false, updatable=false)
    private User sender;
    
    @ManyToOne
    @JoinColumn(name="receiver_id", nullable=false, updatable=false)
    private User receiver;
    
    @CreationTimestamp
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    private MessageType type = MessageType.CHAT;
}