package com.eco.habittracker.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;

@Entity
@Table(name = "eco_tasks")
public class EcoTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private Integer ecoScore; // e.g., 50 for good, 10 for bad
    private String habitType; // "GOOD" or "BAD"
    private LocalDate dateLogged = LocalDate.now(); // Automatically saves today's date!

    // THE FIX: Added the massive text column to store Image Base64 strings!
    @Column(columnDefinition = "TEXT")
    private String imageBase64;

    // This links the task directly to the user who created it
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore // This stops infinite loops when sending data to the frontend
    private User user;

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getEcoScore() { return ecoScore; }
    public void setEcoScore(Integer ecoScore) { this.ecoScore = ecoScore; }

    public String getHabitType() { return habitType; }
    public void setHabitType(String habitType) { this.habitType = habitType; }

    public LocalDate getDateLogged() { return dateLogged; }
    public void setDateLogged(LocalDate dateLogged) { this.dateLogged = dateLogged; }
    
    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}