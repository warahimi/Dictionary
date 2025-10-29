package com.cwc.dictionary.controller;
import com.cwc.dictionary.dto.AskRequest;
import com.cwc.dictionary.service.AiService;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }
    @GetMapping("/ask")
    public String ask(@PathVariable String prompt) {
        return aiService.ask(prompt);
    }

    @PostMapping("/ask")
    public String ask(@RequestBody AskRequest request) {
        return aiService.ask(request.getPrompt());
    }
}
