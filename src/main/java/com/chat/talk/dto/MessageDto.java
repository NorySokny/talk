package com.chat.talk.dto;

import java.time.LocalDateTime;

import com.chat.talk.model.MessageType;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MessageDto {

    private Long id;
    
    @NotBlank
    private String content;
    
    private String sender;
    
    private String receiver;
    
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    private MessageType type = MessageType.CHAT;
}
