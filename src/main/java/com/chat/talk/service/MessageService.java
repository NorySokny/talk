package com.chat.talk.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public MessageDto saveMessage(String senderUsername, MessageRequest messageRequest) {
        User sender = userService.findByUsername(senderUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Sender could not be found!"));
        User receiver = userService.findByUsername(messageRequest.getReceiver())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver could not be found!"));

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(messageRequest.getContent());
        message.setType(messageRequest.getType());

        Message saved = messageRepository.save(message);
        return MessageMapper.tMessageDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<MessageDto> getMessageHistories(String sender, String receiver, int page, int size) {
        User senderUser = userService.findByUsername(sender)
                .orElseThrow(() -> new ResourceNotFoundException("Sender could not be found!"));
        User receiverUser = userService.findByUsername(receiver)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver could not be found!"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").ascending());
        return messageRepository.findConversation(senderUser, receiverUser, pageable)
                .map(MessageMapper::tMessageDto);
    }

    @Transactional(readOnly = true)
    public Page<MessageDto> getMessage(Long id, int page, int size) {
        User receiver = userService.getById(id);
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findBySenderOrReceiver(receiver, receiver, pageable)
                .map(MessageMapper::tMessageDto);
    }

    @Transactional(readOnly = true)
    public Page<MessageDto> getMessageByUsername(String username, int page, int size) {
        User userReceiver = userService.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found with this username " + username));
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findBySenderOrReceiver(userReceiver, userReceiver, pageable)
                .map(MessageMapper::tMessageDto);
    }
}
