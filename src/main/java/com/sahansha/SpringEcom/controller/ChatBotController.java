package com.sahansha.SpringEcom.controller;

import com.sahansha.SpringEcom.service.ChatBotService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
@AllArgsConstructor
public class ChatBotController {

    private final ChatBotService chatBotService;

    @GetMapping("/ask")
    public ResponseEntity<String> askBot(@RequestParam String message)
    {
        String response=chatBotService.getBotResponse(message);
        return ResponseEntity.ok(response);
    }

}
