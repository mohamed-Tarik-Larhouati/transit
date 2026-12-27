package com.example.transportservice.line.repository;


import com.example.transportservice.line.domain.EntityStatus;
import com.example.transportservice.line.domain.Station;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, UUID> {
    Optional<Station> findByCode(String code);
    boolean existsByCode(String code);
    List<Station> findByStatus(EntityStatus status);
}