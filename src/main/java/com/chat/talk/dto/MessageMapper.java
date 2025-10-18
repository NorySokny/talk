package com.chat.talk.dto;

import com.chat.talk.model.Message;

public class MessageMapper {
    public static MessageDto tMessageDto(Message message) {
        MessageDto messageDto = new MessageDto();
        messageDto.setId(message.getId());
        messageDto.setContent(message.getContent());
        messageDto.setReceiver(message.getReceiver().getUsername());
        messageDto.setSender(message.getSender().getUsername());
        messageDto.setTimestamp(message.getTimestamp());
        messageDto.setType(message.getType());
        return messageDto;
    }
}
