package com.chat.talk.dto;

import java.time.LocalDateTime;

import com.chat.talk.model.MessageType;

import io.micrometer.common.lang.Nullable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MessageRequest {

    @NotBlank
    private String content;
    
    @NotBlank
    private String sender;
    
    @NotBlank
    private String receiver;
    
    @Nullable
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    private MessageType type = MessageType.CHAT;
}
