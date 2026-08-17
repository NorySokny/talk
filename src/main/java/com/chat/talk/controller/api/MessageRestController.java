package com.chat.talk.controller.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.ApiResponse;
import com.chat.talk.dto.MessageDto;
import com.chat.talk.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageRestController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/history/{sender}/{receiver}")
    @PreAuthorize("hasAuthority('MESSAGE_VIEW')")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> getConversation(
            @PathVariable String sender,
            @PathVariable String receiver,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        String caller = authentication.getName();
        if (!caller.equals(sender) && !caller.equals(receiver)) {
            throw new AuthorizationDeniedException("You may only view your own conversations");
        }

        Page<MessageDto> messageDtos = messageService.getMessageHistories(sender, receiver, page, size);
        return ResponseEntity.ok(ApiResponse.success(messageDtos));
    }

    @GetMapping("/histories/{id}")
    @PreAuthorize("hasAuthority('MESSAGE_VIEW')")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> getHistoriesByReceiverId(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(messageService.getMessage(id, page, size)));
    }

    @GetMapping("/histories/username/{username}")
    @PreAuthorize("hasAuthority('MESSAGE_VIEW')")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> getMessageByUsername(@PathVariable String username, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(messageService.getMessageByUsername(username, page, size)));
    }
}
