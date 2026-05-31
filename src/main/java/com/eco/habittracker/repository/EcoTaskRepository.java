package com.eco.habittracker.repository;

import com.eco.habittracker.model.EcoTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EcoTaskRepository extends JpaRepository<EcoTask, Long> {
}
