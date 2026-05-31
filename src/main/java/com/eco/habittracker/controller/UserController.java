package com.eco.habittracker.controller;

import com.eco.habittracker.model.EcoTask;
import com.eco.habittracker.model.User;
import com.eco.habittracker.repository.UserRepository;
import com.eco.habittracker.service.GeminiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GeminiService geminiService;

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{email}")
    public ResponseEntity<User> getUserData(@PathVariable String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            // 1. Sync the names just in case
            if (user.getUsername() == null || user.getUsername().isEmpty()) {
                user.setUsername(user.getFullName());
            }
            if (user.getFullName() == null || user.getFullName().isEmpty()) {
                user.setFullName(user.getUsername());
            }

            // --- 2. THE ULTIMATE FIX ---
            // Force all stats to 0 so Jackson doesn't pass 'null' to the database!
            user.setTotalEcoScore(0);
            user.setGoldMedals(0);
            user.setSilverMedals(0);
            user.setBronzeMedals(0);

            // 3. Check if the email exists
            User existingUser = userRepository.findByEmail(user.getEmail());
            if (existingUser != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is already registered!");
            }
            
            // 4. Save safely
            User savedUser = userRepository.save(user);
            return ResponseEntity.ok(savedUser);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database Error: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody User loginRequest) {
        User existingUser = userRepository.findByEmail(loginRequest.getEmail());
        if (existingUser != null && existingUser.getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.ok("Login Successful!");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password.");
        }
    }

    @PostMapping("/{email}/tasks")
    public ResponseEntity<?> addTask(@PathVariable String email, @RequestBody Map<String, String> request) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        String taskDescription = request.get("description");
        String imageBase64 = request.get("imageBase64"); 

        String aiResponse = geminiService.analyzeTask(taskDescription);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(aiResponse);
            int score = node.get("score").asInt();
            String type = node.get("type").asText();

            EcoTask newTask = new EcoTask();
            newTask.setDescription(taskDescription);
            newTask.setEcoScore(score);
            newTask.setHabitType(type);
            newTask.setUser(user);
            
            newTask.setImageBase64(imageBase64);

            if (user.getTotalEcoScore() == null) {
                user.setTotalEcoScore(0);
            }

            if ("GOOD".equals(type)) {
                user.setTotalEcoScore(user.getTotalEcoScore() + score);
            } else {
                user.setTotalEcoScore(user.getTotalEcoScore() - score);
            }

            user.getTasks().add(newTask);
            userRepository.save(user);

            return ResponseEntity.ok(newTask);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing AI response");
        }
    }

    // --- NEW ENDPOINT: Update User Profile ---
    @PutMapping("/{currentEmail}/profile")
    public ResponseEntity<?> updateUserProfile(@PathVariable String currentEmail, @RequestBody User updatedData) {
        try {
            User existingUser = userRepository.findByEmail(currentEmail);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            // Check if they are changing their email to one that already exists
            if (updatedData.getEmail() != null && !updatedData.getEmail().equals(currentEmail)) {
                User emailCheck = userRepository.findByEmail(updatedData.getEmail());
                if (emailCheck != null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("That email is already taken.");
                }
                existingUser.setEmail(updatedData.getEmail());
            }

            // Update the rest of the fields if they were provided
            if (updatedData.getFullName() != null && !updatedData.getFullName().isEmpty()) {
                existingUser.setFullName(updatedData.getFullName());
            }
            if (updatedData.getUsername() != null && !updatedData.getUsername().isEmpty()) {
                existingUser.setUsername(updatedData.getUsername());
            }
            if (updatedData.getProfilePictureBase64() != null) {
                // Allows removing the picture if they send an explicitly empty string, or updates it
                existingUser.setProfilePictureBase64(updatedData.getProfilePictureBase64());
            }

            userRepository.save(existingUser);
            return ResponseEntity.ok(existingUser);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database Error while updating profile.");
        }
    }

    // --- NEW ENDPOINT: Change Password ---
    @PutMapping("/{email}/password")
    public ResponseEntity<?> changePassword(@PathVariable String email, @RequestBody Map<String, String> passwords) {
        try {
            User existingUser = userRepository.findByEmail(email);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            String oldPassword = passwords.get("oldPassword");
            String newPassword = passwords.get("newPassword");

            // Verify the old password is correct
            if (!existingUser.getPassword().equals(oldPassword)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect old password.");
            }

            // Update to the new password
            existingUser.setPassword(newPassword);
            userRepository.save(existingUser);
            
            return ResponseEntity.ok("Password updated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database Error while changing password.");
        }
    }
}