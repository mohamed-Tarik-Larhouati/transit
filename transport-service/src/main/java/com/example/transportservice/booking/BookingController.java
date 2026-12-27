package com.example.transportservice.booking;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.*;
@RestController
@RequestMapping("/api/v1")
public class BookingController {
 private final BookingService service;
 public BookingController(BookingService service){this.service=service;}
 @GetMapping("/public/trips/{tripId}/seats") public BookingService.Availability availability(@PathVariable UUID tripId,@RequestParam UUID originStationId,@RequestParam UUID destinationStationId){return service.availability(tripId,originStationId,destinationStationId);}
 @PostMapping("/bookings") @ResponseStatus(HttpStatus.CREATED) public List<BookingService.Ticket> book(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody BookingService.Request req){return service.reserve(Long.valueOf(jwt.getSubject()),req);}
 @GetMapping("/bookings") public List<BookingService.Ticket> mine(@AuthenticationPrincipal Jwt jwt){return service.mine(Long.valueOf(jwt.getSubject()));}
 @PostMapping("/driver/tickets/{id}/check-in") public BookingService.CheckIn checkIn(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.checkIn(Long.valueOf(jwt.getSubject()),id);}
 @PatchMapping("/bookings/{id}/cancel") public BookingService.Ticket cancel(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.cancel(Long.valueOf(jwt.getSubject()),id);}
}
