package com.example.transportservice.itinerary.controller;

import com.example.transportservice.itinerary.dto.ItineraryResponse;
import com.example.transportservice.itinerary.service.ItineraryService;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryService itineraryService;

    @GetMapping("/search")
    public List<ItineraryResponse> searchItineraries(
            @RequestParam UUID originStationId,
            @RequestParam UUID destinationStationId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate travelDate
    ) {
        return itineraryService.searchItineraries(
                originStationId,
                destinationStationId,
                travelDate
        );
    }
}