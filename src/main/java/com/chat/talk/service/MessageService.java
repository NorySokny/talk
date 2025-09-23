package com.chat.talk.service;

import org.springframework.stereotype.Service;

import com.chat.talk.model.Message;
import com.chat.talk.repository.MessageRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public Message saveMessage(String sender, String receiver, String content) {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        
        return messageRepository.save(message);
    }
}
