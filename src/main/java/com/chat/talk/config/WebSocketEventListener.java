// package com.chat.talk.config;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.event.EventListener;
// import org.springframework.messaging.simp.SimpMessageSendingOperations;
// import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
// import org.springframework.stereotype.Component;
// import org.springframework.web.socket.messaging.SessionConnectedEvent;
// import org.springframework.web.socket.messaging.SessionDisconnectEvent;

// import com.chat.talk.auth.SessionManager;

// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// @Component
// @Slf4j
// @RequiredArgsConstructor
// public class WebSocketEventListener {
    
//     private final SimpMessageSendingOperations messagingTemplate;

//     @Autowired
//     private SessionManager sessionManager;


//     @EventListener
//     public void handleWebSocketConnectListener(SessionConnectedEvent event) {
//         StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
//         String sessionId = headerAccessor.getSessionId();
        
//         // Get username safely - check for null
//         String username = null;
        
//         // Try to get from user principal first
//         if (headerAccessor.getUser() != null) {
//             username = headerAccessor.getUser().getName();
//         }
        
//         // If still null, try to get from native headers
//         if (username == null) {
//             username = headerAccessor.getFirstNativeHeader("username");
//         }
        
//         // Only add if both username and sessionId are not null
//         if (username != null && sessionId != null) {
//             sessionManager.addUserSession(username, sessionId);
//             System.out.println("User " + username + " connected with session " + sessionId);
//         } else {
//             System.out.println("Failed to get username or sessionId - username: " + username + ", sessionId: " + sessionId);
//         }
//     }
    
//     @EventListener
//     public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
//         StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
//         String sessionId = headerAccessor.getSessionId();
        
//         if (sessionId != null) {
//             sessionManager.removeSession(sessionId);
//             System.out.println("Session " + sessionId + " disconnected");
//         }
//     }

    
//     // @EventListener
//     // public void handleWebSocketConnectListener(SessionConnectedEvent event) {
//     //     StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
//     //     String sessionId = headerAccessor.getSessionId();
        
//     //     // Get username from headers or principal
//     //     // String username = headerAccessor.getUser().getName(); // if you have principal
//     //     // OR get from native headers: headerAccessor.getFirstNativeHeader("username");
//     //     String username = headerAccessor.getFirstNativeHeader("username");
        
//     //     sessionManager.addUserSession(username, sessionId);
//     //     System.out.println("User " + username + " connected with session " + sessionId);
//     // }

//     // @EventListener
//     // public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
//     //     StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
//     //     String username = (String) headerAccessor.getSessionAttributes().get("username");
//     //     if (username != null) {
//     //         log.info("user disconnected: {}", username);
//     //         var chatMessage = Message.builder()
//     //                 .type(MessageType.LEAVE)
//     //                 .sender(username)
//     //                 .build();
//     //         messagingTemplate.convertAndSend("/topic/public", chatMessage);
//     //     }
//     // }
// }
