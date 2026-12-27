package com.example.transportservice.booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,UUID> {
 List<Booking> findByTripIdAndStatus(UUID tripId,String status);
 List<Booking> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);
 boolean existsByTripIdAndStatus(UUID tripId,String status);
}
