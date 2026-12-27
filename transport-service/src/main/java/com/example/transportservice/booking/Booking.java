package com.example.transportservice.booking;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="bookings") @Getter @NoArgsConstructor(access=lombok.AccessLevel.PROTECTED)
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false) private Long passengerId;
 @Column(nullable=false) private UUID tripId;
 @Column(nullable=false) private UUID originStationId;
 @Column(nullable=false) private UUID destinationStationId;
 @Column(nullable=false) private Integer originOrder;
 @Column(nullable=false) private Integer destinationOrder;
 @Column(nullable=false) private Integer seatNumber;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
 @Column(nullable=false,length=20) private String status;
 @Column(nullable=false) private Instant createdAt;
 private Instant checkedInAt;
 Booking(Long passengerId,UUID tripId, UUID origin,UUID destination,int start,int end,int seat,BigDecimal price) {
  this.passengerId=passengerId; this.tripId=tripId; this.originStationId=origin; this.destinationStationId=destination;
  this.originOrder=start; this.destinationOrder=end; this.seatNumber=seat; this.price=price;
  this.status="CONFIRMED"; this.createdAt=Instant.now();
 }
 public void cancel(){status="CANCELLED";}
 void checkIn(){checkedInAt=Instant.now();}
}
