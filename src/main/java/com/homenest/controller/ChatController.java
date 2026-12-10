package com.homenest.controller;

import com.homenest.entity.Conversation;
import com.homenest.entity.Message;
import com.homenest.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/conversations/{propertyId}")
    public ResponseEntity<Conversation> createConversation(
            @PathVariable Long propertyId,
            Authentication authentication) {

        return ResponseEntity.ok(
                chatService.createConversation(
                        propertyId,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<Conversation>> getConversations(
            Authentication authentication) {

        return ResponseEntity.ok(
                chatService.getConversations(
                        authentication.getName()
                )
        );
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<Message> sendMessage(
            @PathVariable Long conversationId,
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        return ResponseEntity.ok(
                chatService.sendMessage(
                        conversationId,
                        body.get("messageText"),
                        authentication.getName()
                )
        );
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<Message>> getMessages(
            @PathVariable Long conversationId,
            Authentication authentication) {

        return ResponseEntity.ok(
                chatService.getMessages(
                        conversationId,
                        authentication.getName()
                )
        );
    }
}