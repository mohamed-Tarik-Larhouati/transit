package com.example.transportservice.line.controller;
import com.example.transportservice.line.service.StationService;
import com.example.transportservice.line.dto.StationResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/public")
public class PublicTransportController {
 private final StationService stations;
 public PublicTransportController(StationService stations){this.stations=stations;}
 @GetMapping("/stations") List<StationResponse> stations(){return stations.getAllActiveStations();}
}
