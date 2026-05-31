package com.eco.habittracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class GeminiService {

    @Value("${GEMINI_API_KEY}")
    private String apiKey;

    public String analyzeTask(String taskDescription) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            String prompt = "Analyze this eco habit: '" + taskDescription + "'. " +
                            "Score it out of 50 (50 is extremely green/good, 0 is terribly harmful). " +
                            "Classify it as exactly 'GOOD' or 'BAD'. " +
                            "Reply ONLY with a pure JSON object in this exact format with no extra text or markdown: {\"score\": 45, \"type\": \"GOOD\"}";

            // Safely escape the JSON
            String safePrompt = mapper.writeValueAsString(prompt);

            String requestBody = "{ \"contents\": [{ \"parts\": [{\"text\": " + safePrompt + "}] }] }";

            HttpClient client = HttpClient.newHttpClient();
            
            // Using the gemini-3.5-flash model
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            System.out.println("GOOGLE'S RAW RESPONSE: " + response.body());

            JsonNode rootNode = mapper.readTree(response.body());
            
            if (rootNode.has("error")) {
                 System.out.println("API ERROR DETECTED: " + rootNode.get("error").get("message").asText());
                 return "{\"score\": 25, \"type\": \"GOOD\"}";
            }

            String aiResponseText = rootNode.path("candidates").get(0)
                                            .path("content").path("parts").get(0)
                                            .path("text").asText();

            return aiResponseText.replace("```json", "").replace("```", "").trim();

        } catch (Exception e) {
            System.out.println("CRASH IN GEMINI SERVICE: " + e.getMessage());
            return "{\"score\": 25, \"type\": \"GOOD\"}"; 
        }
    }

    // NEW METHOD: Dedicated to returning readable text paragraphs for the Leaderboard Analysis
    public String generateTextAnalysis(String rawPrompt) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            
            // Add strict instructions so Gemini doesn't use Markdown or weird formatting
            String prompt = rawPrompt + "\n\nPlease format your response as plain text paragraphs without any markdown, asterisks, or hash symbols. Keep it under 100 words.";
            
            String safePrompt = mapper.writeValueAsString(prompt);
            String requestBody = "{ \"contents\": [{ \"parts\": [{\"text\": " + safePrompt + "}] }] }";

            HttpClient client = HttpClient.newHttpClient();
            
            // Using the exact same gemini-3.5-flash model
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode rootNode = mapper.readTree(response.body());
            
            if (rootNode.has("error")) {
                 return "Error from Google API: " + rootNode.get("error").get("message").asText();
            }

            // Extract the raw text directly
            return rootNode.path("candidates").get(0)
                           .path("content").path("parts").get(0)
                           .path("text").asText().trim();

        } catch (Exception e) {
            return "Failed to analyze habits. Connection error: " + e.getMessage(); 
        }
    }
}