package com.mylian.growtab.domain.repository;

import com.mylian.growtab.domain.entity.UserPlant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserPlantRepository extends JpaRepository<UserPlant, UUID> {

    List<UserPlant> findByUserId(UUID userId);
}