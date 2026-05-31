package com.eco.habittracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // THE FIX: Added Full Name and Profile Picture fields!
    private String fullName; 
    private String username;
    private String email;
    private String password;

    @Column(columnDefinition = "TEXT")
    private String profilePictureBase64; 

    private Integer totalEcoScore = 0;
    
    @Column(name = "gold_medals")
    private Integer goldMedals = 0;

    @Column(name = "silver_medals")
    private Integer silverMedals = 0;

    @Column(name = "bronze_medals")
    private Integer bronzeMedals = 0;

    // A user can have many tasks!
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private java.util.List<EcoTask> tasks;

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfilePictureBase64() { return profilePictureBase64; }
    public void setProfilePictureBase64(String profilePictureBase64) { this.profilePictureBase64 = profilePictureBase64; }

    public Integer getTotalEcoScore() { return totalEcoScore; }
    public void setTotalEcoScore(Integer totalEcoScore) { this.totalEcoScore = totalEcoScore; }

    public Integer getGoldMedals() { return goldMedals; }
    public void setGoldMedals(Integer goldMedals) { this.goldMedals = goldMedals; }

    public Integer getSilverMedals() { return silverMedals; }
    public void setSilverMedals(Integer silverMedals) { this.silverMedals = silverMedals; }

    public Integer getBronzeMedals() { return bronzeMedals; }
    public void setBronzeMedals(Integer bronzeMedals) { this.bronzeMedals = bronzeMedals; }

    public java.util.List<EcoTask> getTasks() { return tasks; }
    public void setTasks(java.util.List<EcoTask> tasks) { this.tasks = tasks; }
}