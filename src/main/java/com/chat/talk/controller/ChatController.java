package com.chat.talk.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.chat.talk.dto.MessageDto;
import com.chat.talk.dto.MessageRequest;
import com.chat.talk.service.MessageService;

@Controller
public class ChatController {

    @Autowired
    private MessageService messageService;

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.addUser")
    public void addUser(SimpMessageHeaderAccessor headerAccessor, Principal principal) {
        headerAccessor.getSessionAttributes().put("username", principal.getName());
    }

    @MessageMapping("/chat.privateMessage")
    public void sendToUser(@Payload MessageRequest message, Principal principal) {
        MessageDto saved = messageService.saveMessage(principal.getName(), message);
        messagingTemplate.convertAndSendToUser(saved.getReceiver(), "/queue/messages", saved);
        // Echo back to the sender's own session so their sent message renders in their chat window too.
        messagingTemplate.convertAndSendToUser(principal.getName(), "/queue/messages", saved);
    }
}
