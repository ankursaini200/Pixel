package com.pixel.persistence.repository;

import com.pixel.persistence.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Integer> {
    Optional<Player> findByNameIgnoreCase(String name);
    Optional<Player> findFirstByIsDefaultTrue();
    List<Player> findAllByOrderByIdAsc();
    boolean existsByNameIgnoreCase(String name);
}
