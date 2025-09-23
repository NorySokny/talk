package com.chat.talk.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import com.chat.talk.model.Message;
import com.chat.talk.service.MessageService;


@Controller
public class ChatController {

    @Autowired
    private MessageService messageService;

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload Message chatMessage) {
        messagingTemplate.convertAndSend("/topic/public", chatMessage);
    }

    @MessageMapping("/chat.addUser")
    public void addUser(@Payload Message chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        messagingTemplate.convertAndSend("/topic/public", chatMessage);
    }

    @MessageMapping("/chat.privateMessage")
    @SendToUser("/queue/messages")
    public Message sendToUser(@Payload Message message, Principal principal) {

        messageService.saveMessage(
            message.getSender(),
            message.getReceiver(),
            message.getContent()
        );

        // Send to destination
        if (message.getReceiver() != null) {
            messagingTemplate.convertAndSendToUser(message.getReceiver(), "/queue/messages", message);
        } else {
            messagingTemplate.convertAndSend("/topic/public", message);
        }

        return message;
    }
}