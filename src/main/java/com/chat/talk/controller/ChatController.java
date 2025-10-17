package com.chat.talk.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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

    @GetMapping("/chat")
    public String index(Model model) {
        model.addAttribute("message", "Hello from Spring Boot!");
        return "index";
    }

    @MessageMapping("/chat.addUser")
    public void addUser(@Payload MessageRequest chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        messagingTemplate.convertAndSend("/topic/public", chatMessage);
    }

    @MessageMapping("/chat.privateMessage")
    // @SendToUser("/queue/messages")
    public MessageRequest sendToUser(@Payload MessageRequest message, Principal principal) {

        messageService.saveMessage(message);

        // Send to destination
        if (message.getReceiver() != null) {
            messagingTemplate.convertAndSendToUser(message.getReceiver(), "/queue/messages", message);
        } else {
            messagingTemplate.convertAndSend("/topic/public", message);
        }

        return message;
    }
}