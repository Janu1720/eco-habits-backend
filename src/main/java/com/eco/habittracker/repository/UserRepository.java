package com.eco.habittracker.repository;

import com.eco.habittracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Spring Boot reads this method name and automatically writes a "SELECT * FROM users WHERE email = ?" SQL query!
    User findByEmail(String email); 
    
}