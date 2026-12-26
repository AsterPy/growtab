package com.mylian.growtab.domain.repository;

import com.mylian.growtab.domain.entity.Plant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantRepository extends JpaRepository<Plant, Integer> {
}