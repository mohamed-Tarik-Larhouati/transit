package com.example.transportservice.booking;
import com.example.transportservice.scheduling.domain.*;
import com.example.transportservice.scheduling.repository.TripRepository;
import com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus;
import com.example.transportservice.vehicle.domain.VehicleStatus;
import com.example.transportservice.line.domain.EntityStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.*;
@Service
@Transactional
public class BookingService {
 @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
 private final BookingRepository bookings; private final TripRepository trips; private final VehicleAssignmentRepository assignments; private final BigDecimal fare;
 public BookingService(BookingRepository bookings,TripRepository trips,VehicleAssignmentRepository assignments,@Value("${booking.fare-per-segment}") BigDecimal fare) {
  this.bookings=bookings;this.trips=trips;this.assignments=assignments;this.fare=fare;
  if(fare.signum()<0) throw new IllegalArgumentException("Fare must be non-negative");
 }
 public record Request(@NotNull UUID tripId,@NotNull UUID originStationId,@NotNull UUID destinationStationId,@NotEmpty @Size(max=8) List<@NotNull @Positive Integer> seats) {}
 public record Availability(UUID tripId,int capacity,List<Integer> occupiedSeats,BigDecimal pricePerSeat,String currency,String origin,String destination) {}
 public record Ticket(UUID id, UUID tripId,UUID originStationId,UUID destinationStationId,int seatNumber,BigDecimal price,String status,Instant createdAt,Instant checkedInAt,String currency,String origin,String destination,LocalDate tripDate,LocalTime departureTime) {}
 private record Segment(Trip trip,TripStop origin,TripStop destination,int capacity,BigDecimal price) {}
 private Segment segment(UUID tripId,UUID origin,UUID destination,boolean lock) {
  Trip trip=(lock?trips.lockById(tripId):trips.findById(tripId)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Trip not found"));
  if(trip.getStatus()!=TripStatus.SCHEDULED || trip.getSchedule().getStatus()!=ScheduleStatus.ACTIVE || trip.getSchedule().getLine().getStatus()!=EntityStatus.ACTIVE)
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Trip is not bookable");
  var from=trip.getStops().stream().filter(s->s.getStation().getId().equals(origin)).findFirst().orElseThrow(()->new IllegalArgumentException("Invalid origin"));
  var to=trip.getStops().stream().filter(s->s.getStation().getId().equals(destination)).findFirst().orElseThrow(()->new IllegalArgumentException("Invalid destination"));
  if(from.getStopOrder()>=to.getStopOrder() || from.getDepartureTime()==null || to.getArrivalTime()==null || from.getStation().getStatus()!=EntityStatus.ACTIVE || to.getStation().getStatus()!=EntityStatus.ACTIVE)
   throw new IllegalArgumentException("Invalid journey segment");
  if(!LocalDateTime.of(trip.getTripDate(),from.getDepartureTime()).isAfter(LocalDateTime.now(ZoneId.of("Africa/Casablanca"))))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Departure already passed");
  var assignment=assignments.findByTrip_Id(tripId).stream().filter(a->a.getStatus()==VehicleAssignmentStatus.ACTIVE && a.getDriverId()!=null && a.getVehicle().getStatus()==VehicleStatus.AVAILABLE).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"No bookable vehicle assigned"));
  long segments=trip.getStops().stream().filter(stop->stop.getStopOrder()>from.getStopOrder()&&stop.getStopOrder()<=to.getStopOrder()).count();
  BigDecimal price=fare.multiply(BigDecimal.valueOf(segments)).setScale(2,java.math.RoundingMode.HALF_UP);
  return new Segment(trip,from,to,assignment.getVehicle().getCapacity(),price);
 }
 private List<Integer> occupied(Segment s){
  return bookings.findByTripIdAndStatus(s.trip().getId(),"CONFIRMED").stream()
   .filter(b->b.getOriginOrder()<s.destination().getStopOrder() && b.getDestinationOrder()>s.origin().getStopOrder())
   .map(Booking::getSeatNumber).distinct().sorted().toList();
 }
 @Transactional(readOnly=true)
 public Availability availability(UUID tripId,UUID origin,UUID destination) {
  var s=segment(tripId,origin,destination,false);
  return new Availability(tripId,s.capacity(),occupied(s),s.price(),"MAD",s.origin().getStation().getName(),s.destination().getStation().getName());
 }
 public List<Ticket> reserve(Long passenger,Request r) {
  var s=segment(r.tripId(),r.originStationId(),r.destinationStationId(),true);
  var selected=new HashSet<>(r.seats());
  if(selected.size()!=r.seats().size() || selected.stream().anyMatch(n->n==null || n<1 || n>s.capacity()))
   throw new IllegalArgumentException("Invalid seat selection");
  if(occupied(s).stream().anyMatch(selected::contains))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"One or more seats are no longer available");
  return r.seats().stream().map(seat->bookings.saveAndFlush(new Booking(passenger,r.tripId(),r.originStationId(),r.destinationStationId(),s.origin().getStopOrder(),s.destination().getStopOrder(),seat,s.price()))).map(this::dto).toList();
 }
 private Ticket dto(Booking b){
  var trip=trips.findById(b.getTripId()).orElseThrow();
  var origin=trip.getStops().stream().filter(s->s.getStation().getId().equals(b.getOriginStationId())).findFirst().orElseThrow();
  var dest=trip.getStops().stream().filter(s->s.getStation().getId().equals(b.getDestinationStationId())).findFirst().orElseThrow();
  return new Ticket(b.getId(),b.getTripId(),b.getOriginStationId(),b.getDestinationStationId(),b.getSeatNumber(),b.getPrice(),b.getStatus(),b.getCreatedAt(),b.getCheckedInAt(),"MAD",origin.getStation().getName(),dest.getStation().getName(),trip.getTripDate(),origin.getDepartureTime());
 }
 @Transactional(readOnly=true) public List<Ticket> mine(Long passenger){return bookings.findByPassengerIdOrderByCreatedAtDesc(passenger).stream().map(this::dto).toList();}
 public record CheckIn(UUID ticketId,int seat,String origin,String destination,Instant checkedInAt) {}
 public CheckIn checkIn(Long driver, UUID id){
  var b=bookings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));
  var trip=trips.lockById(b.getTripId()).orElseThrow();
  entityManager.refresh(b);
  if(assignments.findByTrip_Id(trip.getId()).stream().noneMatch(a->Objects.equals(a.getDriverId(),driver)&&a.getStatus()==VehicleAssignmentStatus.ACTIVE))
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Ticket is not for an assigned trip");
  if(trip.getStatus()!=TripStatus.IN_PROGRESS||!"CONFIRMED".equals(b.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ticket is not valid for boarding");
  if(b.getCheckedInAt()!=null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ticket already checked in");
  b.checkIn();
  var ticket=dto(b);
  return new CheckIn(id,b.getSeatNumber(),ticket.origin(),ticket.destination(),ticket.checkedInAt());
 }
 public Ticket cancel(Long passenger,UUID id){
  var b=bookings.findById(id).filter(x->x.getPassengerId().equals(passenger)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));
  var trip=trips.lockById(b.getTripId()).orElseThrow();
  entityManager.refresh(b);
  if(b.getCheckedInAt()!=null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ticket already checked in");
  if(trip.getStatus()==TripStatus.IN_PROGRESS || trip.getStatus()==TripStatus.COMPLETED) throw new ResponseStatusException(HttpStatus.CONFLICT,"Trip already started");
  b.cancel();return dto(b);
 }
}
