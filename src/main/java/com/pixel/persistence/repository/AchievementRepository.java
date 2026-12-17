package com.pixel.persistence.repository;

import com.pixel.persistence.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Integer> {
    Optional<Achievement> findByCode(String code);
    List<Achievement> findAllByOrderByIdAsc();
}
