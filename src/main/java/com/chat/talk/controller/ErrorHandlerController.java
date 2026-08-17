package com.chat.talk.controller;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ErrorHandlerController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageExceptionHandler
    public void handleException(Exception e, Principal principal) {
        log.error("Error handling STOMP message", e);
        if (principal != null) {
            messagingTemplate.convertAndSendToUser(
                    principal.getName(), "/queue/errors", "Something went wrong. Please try again.");
        }
    }
}
