package com.eco.habittracker.controller;

import com.eco.habittracker.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*") // Allows your JavaFX app to talk to it
public class AiController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/analyze")
    public ResponseEntity<String> analyzeWeeklyHabits(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        
        if (prompt == null || prompt.isEmpty()) {
            return ResponseEntity.badRequest().body("Prompt cannot be empty.");
        }

        // We are going to reuse your GeminiService, but we need a new method specifically for text analysis!
        String analysis = geminiService.generateTextAnalysis(prompt);
        return ResponseEntity.ok(analysis);
    }
}
