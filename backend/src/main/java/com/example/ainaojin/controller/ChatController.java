package com.example.ainaojin.controller;

import com.example.ainaojin.model.ChatRoomSummary;
import com.example.ainaojin.service.ChatService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import java.util.List;

@RestController
@Validated
@CrossOrigin(origins = "*")
public class ChatController {

    @Resource
    private ChatService chatService;

    @GetMapping("/rooms")
    public List<ChatRoomSummary> getChatRoomList() {
        return chatService.getChatRoomList();
    }

    @GetMapping("/{roomId}/history")
    public com.example.ainaojin.model.ChatRoom getRoomHistory(@PathVariable long roomId) {
        return chatService.getHistory(roomId);
    }

    @PostMapping(value = "/{roomId}/chat", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public String doChat(@PathVariable long roomId, @RequestParam @NotBlank String userPrompt) {
        return chatService.doChat(roomId, userPrompt);
    }
}
