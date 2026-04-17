package com.ecommerce.controller;

import com.ecommerce.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/{userId}")
    public String chat(@PathVariable Long userId, @RequestBody String message) {
        return chatService.chat(userId, message);
    }
}