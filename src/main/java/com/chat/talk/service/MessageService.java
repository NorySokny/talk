package com.chat.talk.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.chat.talk.dto.MessageDto;
import com.chat.talk.dto.MessageMapper;
import com.chat.talk.dto.MessageRequest;
import com.chat.talk.exception.ResourceNotFoundException;
import com.chat.talk.model.Message;
import com.chat.talk.model.User;
import com.chat.talk.repository.MessageRepository;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserService userService;

    // public Message saveMessage(MessageRequest messageRequest) {
    //     Message message = new Message();
    //     message.setSender(messageRequest.getSender());
    //     message.setReceiver(messageRequest.getReceiver());
    //     message.setContent(messageRequest.getContent());
    //     message.setTimestamp(LocalDateTime.now());
        
    //     return messageRepository.save(message);
    // }

    public void saveMessage(MessageRequest messageRequest) {
        Message message = new Message();

        Optional<User> getSender = userService.findByUsername(messageRequest.getSender());
        Optional<User> getReceiver = userService.findByUsername(messageRequest.getReceiver());
        message.setSender(getSender.get());
        message.setReceiver(getReceiver.get());
        message.setContent(messageRequest.getContent());
        message.setTimestamp(LocalDateTime.now());
        
        messageRepository.save(message);
    }

    public List<MessageDto> getMessageHistories(String sender, String receiver) {
        Optional<User> senderUser = userService.findByUsername(sender);
        if (senderUser.isEmpty()) {
            throw new ResourceNotFoundException("Sender could not found!");
        }
        Optional<User> receiverUser = userService.findByUsername(receiver);
        if (receiverUser.isEmpty()) {
            throw new ResourceNotFoundException("Receiver could not found!");
        }

        List<Message> messages = messageRepository.findBySenderAndReceiver(senderUser.get(), receiverUser.get());
        List<MessageDto> messageHistories = new ArrayList<>();
        for (Message message : messages) {
            messageHistories.add(MessageMapper.tMessageDto(message));
        }
        return messageHistories;
    }

    public Page<MessageDto> getMessage(Long id, int page, int size) {
        User receiver = userService.getById(id);
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageDto> mPage = messageRepository.findBySenderOrReceiver(receiver, receiver, pageable).map(message -> MessageMapper.tMessageDto(message));
        // Page<MessageDto> mPage = messageRepository.findByReceiver(receiver, pageable).map(message -> MessageMapper.tMessageDto(message));
        return mPage;
    }
    
    public Page<MessageDto> getMessageByUsername(String username, int page, int size) {
        Optional<User> receiver = userService.findByUsername(username);
        if (receiver.isEmpty()) {
            throw new ResourceNotFoundException("Receiver not found with this username " + username);
        }
        User userReceiver = receiver.get();
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageDto> mPage = messageRepository.findBySenderOrReceiver(userReceiver, userReceiver, pageable).map(message -> MessageMapper.tMessageDto(message));
        // Page<MessageDto> mPage = messageRepository.findByReceiver(receiver, pageable).map(message -> MessageMapper.tMessageDto(message));
        return mPage;
    }
}
