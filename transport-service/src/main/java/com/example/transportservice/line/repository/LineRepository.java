package com.example.transportservice.line.repository;


import com.example.transportservice.line.domain.EntityStatus;
import com.example.transportservice.line.domain.Line;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LineRepository extends JpaRepository<Line, UUID> {
    Optional<Line> findByCode(String code);
    boolean existsByCode(String code);
    List<Line> findByStatus(EntityStatus status);

}
