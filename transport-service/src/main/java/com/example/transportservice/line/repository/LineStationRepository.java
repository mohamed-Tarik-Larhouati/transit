
package com.example.transportservice.line.repository;

import com.example.transportservice.line.domain.LineStation;
import com.example.transportservice.line.domain.LineStationId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LineStationRepository
        extends JpaRepository<LineStation, LineStationId> {

    boolean existsByLine_IdAndStation_Id(
            UUID lineId,
            UUID stationId
    );

    List<LineStation> findByLine_IdOrderBySequenceOrderAsc(
            UUID lineId
    );
}
