package com.eco.habittracker.service;

import com.eco.habittracker.model.EcoTask;
import com.eco.habittracker.model.User;
import com.eco.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class WeeklyRewardEngine {

    @Autowired
    private UserRepository userRepository;

    // THE FIX: Restored to normal! Runs automatically every Sunday at 00:01 AM (Midnight)
    @Scheduled(cron = "0 1 0 * * SUN")
    @Transactional
    public void distributeWeeklyMedalsAndPoints() {
        System.out.println("⏰ Waking up Weekly Reward Engine...");
        
        List<User> allUsers = userRepository.findAll();
        List<UserRank> ranks = new ArrayList<>();
        
        LocalDate startOfLastWeek = LocalDate.now().minusDays(7).with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate startOfThisWeek = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        for (User user : allUsers) {
            int weeklyScore = 0;
            for (EcoTask task : user.getTasks()) {
                if (task.getDateLogged() != null) {
                    LocalDate taskDate = LocalDate.parse(task.getDateLogged().toString().substring(0, 10));
                    if (!taskDate.isBefore(startOfLastWeek) && taskDate.isBefore(startOfThisWeek)) {
                        if ("GOOD".equals(task.getHabitType())) weeklyScore += task.getEcoScore();
                        else weeklyScore -= task.getEcoScore();
                    }
                }
            }
            ranks.add(new UserRank(user, weeklyScore));
        }

        Collections.sort(ranks);

        if (ranks.size() > 0 && ranks.get(0).score > 0) {
            User goldWinner = ranks.get(0).user;
            int currentGold = goldWinner.getGoldMedals() == null ? 0 : goldWinner.getGoldMedals();
            int currentScore = goldWinner.getTotalEcoScore() == null ? 0 : goldWinner.getTotalEcoScore();
            
            goldWinner.setGoldMedals(currentGold + 1);
            goldWinner.setTotalEcoScore(currentScore + 1000);
            userRepository.save(goldWinner);
            System.out.println("🥇 Gold Awarded to: " + goldWinner.getUsername());
        }
        
        if (ranks.size() > 1 && ranks.get(1).score > 0) {
            User silverWinner = ranks.get(1).user;
            int currentSilver = silverWinner.getSilverMedals() == null ? 0 : silverWinner.getSilverMedals();
            int currentScore = silverWinner.getTotalEcoScore() == null ? 0 : silverWinner.getTotalEcoScore();
            
            silverWinner.setSilverMedals(currentSilver + 1);
            silverWinner.setTotalEcoScore(currentScore + 600);
            userRepository.save(silverWinner);
            System.out.println("🥈 Silver Awarded to: " + silverWinner.getUsername());
        }
        
        if (ranks.size() > 2 && ranks.get(2).score > 0) {
            User bronzeWinner = ranks.get(2).user;
            int currentBronze = bronzeWinner.getBronzeMedals() == null ? 0 : bronzeWinner.getBronzeMedals();
            int currentScore = bronzeWinner.getTotalEcoScore() == null ? 0 : bronzeWinner.getTotalEcoScore();
            
            bronzeWinner.setBronzeMedals(currentBronze + 1);
            bronzeWinner.setTotalEcoScore(currentScore + 300);
            userRepository.save(bronzeWinner);
            System.out.println("🥉 Bronze Awarded to: " + bronzeWinner.getUsername());
        }
    }

    private class UserRank implements Comparable<UserRank> {
        User user;
        int score;
        public UserRank(User user, int score) { this.user = user; this.score = score; }
        @Override
        public int compareTo(UserRank o) { return Integer.compare(o.score, this.score); }
    }
}