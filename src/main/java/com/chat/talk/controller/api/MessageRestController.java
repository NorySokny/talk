package com.chat.talk.controller.api;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.model.Message;
import com.chat.talk.repository.MessageRepository;

@RestController
@RequestMapping("/api/messages")
public class MessageRestController {
    
    private final MessageRepository messageRepository;

    public MessageRestController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @GetMapping("/history/{sender}/{receiver}")
    @PreAuthorize("hasAuthority('MESSAGE_VIEW')")
    public List<Message> getConversation(@PathVariable String sender, @PathVariable String receiver) {
        return messageRepository.findBySenderAndReceiver(sender, receiver);
    }
}
