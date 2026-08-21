package com.chat.talk.config;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.chat.talk.dto.MessageDto;
import com.chat.talk.model.MessageType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        String username = event.getUser() != null ? event.getUser().getName() : null;
        if (username == null) {
            return;
        }
        log.debug("User connected: {}", username);
        broadcastPresence(username, MessageType.JOIN);
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String username = event.getUser() != null ? event.getUser().getName() : null;
        if (username == null) {
            return;
        }
        log.debug("User disconnected: {}", username);
        broadcastPresence(username, MessageType.LEAVE);
    }

    private void broadcastPresence(String username, MessageType type) {
        MessageDto message = new MessageDto();
        message.setSender(username);
        message.setType(type);
        messagingTemplate.convertAndSend("/topic/public", message);
    }
}
