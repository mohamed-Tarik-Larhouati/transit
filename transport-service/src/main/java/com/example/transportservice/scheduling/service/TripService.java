
package com.example.transportservice.scheduling.service;

import com.example.transportservice.common.exception.ResourceNotFoundException;

import com.example.transportservice.line.domain.LineStation;
import com.example.transportservice.line.domain.Station;
import com.example.transportservice.line.repository.LineStationRepository;
import com.example.transportservice.line.repository.StationRepository;

import com.example.transportservice.scheduling.domain.Schedule;
import com.example.transportservice.scheduling.domain.ScheduleStatus;
import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.scheduling.domain.TripStatus;
import com.example.transportservice.scheduling.domain.TripStop;

import com.example.transportservice.scheduling.dto.CreateTripRequest;
import com.example.transportservice.scheduling.dto.TripResponse;
import com.example.transportservice.scheduling.dto.TripStopRequest;

import com.example.transportservice.scheduling.repository.ScheduleRepository;
import com.example.transportservice.scheduling.repository.TripRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TripService {

    private final TripRepository tripRepository;
    private final ScheduleRepository scheduleRepository;
    private final StationRepository stationRepository;
    private final LineStationRepository lineStationRepository;
    private final com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository assignments;
    private final com.example.transportservice.booking.BookingRepository bookings;


    // CREATE A TRIP
    public TripResponse createTrip(CreateTripRequest request) {

        Schedule schedule = scheduleRepository.findById(request.scheduleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Schedule not found"));

        if (schedule.getLine().getStatus()!=com.example.transportservice.line.domain.EntityStatus.ACTIVE || schedule.getStatus() != ScheduleStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Cannot create a trip from an inactive schedule"
            );
        }

        // Validate departure time against schedule frequency.
        long minutesFromFirstDeparture = Duration.between(
                schedule.getFirstDepartureTime(),
                request.departureTime()
        ).toMinutes();

        if (request.departureTime().getSecond() != 0 ||
                request.departureTime().getNano() != 0 ||
                minutesFromFirstDeparture < 0 ||
                request.departureTime().isAfter(
                        schedule.getLastDepartureTime()
                ) ||
                minutesFromFirstDeparture %
                        schedule.getFrequencyMinutes() != 0) {

            throw new IllegalArgumentException(
                    "Departure time does not respect the schedule frequency"
            );
        }

        // Prevent duplicate departures.
        boolean alreadyExists =
                tripRepository.existsBySchedule_IdAndTripDateAndDepartureTime(
                        schedule.getId(),
                        request.tripDate(),
                        request.departureTime()
                );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "A trip already exists for this schedule, date and departure time"
            );
        }

        Trip trip = Trip.builder()
                .schedule(schedule)
                .tripDate(request.tripDate())
                .departureTime(request.departureTime())
                .status(TripStatus.SCHEDULED)
                .build();

        return TripResponse.from(tripRepository.save(trip));
    }


    public List<TripResponse> generate(UUID scheduleId, LocalDate date, int minutesPerSegment) {
        if(minutesPerSegment<1 || minutesPerSegment>240) throw new IllegalArgumentException("Segment duration must be 1–240 minutes");
        Schedule schedule=scheduleRepository.findById(scheduleId).orElseThrow(()->new ResourceNotFoundException("Schedule not found"));
        if(schedule.getFirstDepartureTime().getSecond()!=0 || schedule.getLastDepartureTime().getSecond()!=0 || schedule.getFirstDepartureTime().getNano()!=0 || schedule.getLastDepartureTime().getNano()!=0) throw new IllegalArgumentException("Schedule requires minute-aligned departures");
        var route=lineStationRepository.findByLine_IdOrderBySequenceOrderAsc(schedule.getLine().getId());
        if(route.size()<2) throw new IllegalArgumentException("Line requires at least two stations");
        if(route.stream().anyMatch(x->x.getStation().getStatus()!=com.example.transportservice.line.domain.EntityStatus.ACTIVE)) throw new IllegalArgumentException("All route stations must be active");
        List<TripResponse> result=new ArrayList<>();
        for(int minute=schedule.getFirstDepartureTime().toSecondOfDay()/60; minute<=schedule.getLastDepartureTime().toSecondOfDay()/60; minute+=schedule.getFrequencyMinutes()){
            if(minute+(route.size()-1)*minutesPerSegment>=1440) throw new IllegalArgumentException("Overnight trips are not supported");
            LocalTime departure=LocalTime.of(minute/60,minute%60);
            if(tripRepository.existsBySchedule_IdAndTripDateAndDepartureTime(scheduleId,date,departure)) continue;
            TripResponse created=createTrip(new CreateTripRequest(scheduleId,date,departure));
            for(int i=0;i<route.size();i++){
                var station=route.get(i);
                LocalTime time=departure.plusMinutes((long)i*minutesPerSegment);
                created=addStopToTrip(created.id(),new TripStopRequest(station.getStation().getId(),station.getSequenceOrder(),i==0?null:time,i==route.size()-1?null:time,null));
            }
            result.add(created);
        }
        return result;
    }

    // ADD A STOP TO A TRIP
    public TripResponse addStopToTrip(
            UUID tripId,
            TripStopRequest request
    ) {

        Trip trip = tripRepository.lockById(tripId).orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (trip.getStatus() != TripStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Stops can only be modified for scheduled trips"
            );
        }

        if (assignments.existsByTrip_IdAndStatus(tripId,com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE))
            throw new IllegalArgumentException("Release assignment before editing trip stops");
        // Find the station.
        Station station = stationRepository.findById(request.stationId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Station not found"));

        UUID lineId = trip.getSchedule().getLine().getId();

        // Retrieve the official ordered stations of the line.
        List<LineStation> lineStations =
                lineStationRepository.findByLine_IdOrderBySequenceOrderAsc(
                        lineId
                );

        // Verify that the station belongs to the line.
        LineStation routeStation = lineStations.stream()
                .filter(lineStation ->
                        lineStation.getStation().getId().equals(station.getId())
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "This station does not belong to the trip's line"
                        )
                );

        // Validate the official sequence order.
        if (request.stopOrder() == null ||
                !request.stopOrder().equals(routeStation.getSequenceOrder())) {

            throw new IllegalArgumentException(
                    "Invalid stop order. Expected sequence: "
                            + routeStation.getSequenceOrder()
            );
        }

        // Prevent the same station from appearing twice.
        boolean alreadyIncluded = trip.getStops().stream()
                .anyMatch(stop ->
                        stop.getStation().getId().equals(station.getId())
                );

        if (alreadyIncluded) {
            throw new IllegalArgumentException(
                    "This station is already included in the trip"
            );
        }

        // Create the stop.
        TripStop stop = new TripStop(
                station,
                request.stopOrder(),
                request.arrivalTime(),
                request.departureTime(),
                request.notes()
        );

        // Validate chronological consistency.
        validateStopChronology(trip, stop);

        trip.addStop(stop);

        return TripResponse.from(tripRepository.save(trip));
    }


    // VALIDATE CHRONOLOGICAL CONSISTENCY BETWEEN STOPS
    private void validateStopChronology(Trip trip, TripStop newStop) {

        List<TripStop> orderedStops = new ArrayList<>(trip.getStops());

        orderedStops.add(newStop);

        // Sort stops according to their official route sequence.
        orderedStops.sort(
                Comparator.comparing(TripStop::getStopOrder)
        );

        for (int i = 0; i < orderedStops.size(); i++) {

            TripStop current = orderedStops.get(i);

            LocalTime arrival = current.getArrivalTime();
            LocalTime departure = current.getDepartureTime();

            // Departure cannot be earlier than arrival.
            if (arrival != null &&
                    departure != null &&
                    departure.isBefore(arrival)) {

                throw new IllegalArgumentException(
                        "Departure time cannot be earlier than arrival time "
                                + "at stop " + current.getStopOrder()
                );
            }

            // The first station cannot depart before the trip departure.
            if (current.getStopOrder() == 1 &&
                    departure != null &&
                    departure.isBefore(trip.getDepartureTime())) {

                throw new IllegalArgumentException(
                        "The first stop cannot depart before the scheduled trip departure"
                );
            }

            // Compare the current stop with the previous stop.
            if (i > 0) {

                TripStop previous = orderedStops.get(i - 1);

                LocalTime previousDeparture = previous.getDepartureTime();

                if (previousDeparture != null &&
                        arrival != null &&
                        arrival.isBefore(previousDeparture)) {

                    throw new IllegalArgumentException(
                            "Invalid chronology between stop "
                                    + previous.getStopOrder()
                                    + " and stop "
                                    + current.getStopOrder()
                    );
                }
            }
        }
    }


    // GET A TRIP BY ID
    @Transactional(readOnly = true)
    public TripResponse getTripById(UUID id) {

        return TripResponse.from(findTrip(id));
    }


    // GET ALL TRIPS
    @Transactional(readOnly = true)
    public List<TripResponse> getAllTrips() {

        return tripRepository.findAll()
                .stream()
                .map(TripResponse::from)
                .toList();
    }


    // GET TRIPS FOR A SPECIFIC DATE
    @Transactional(readOnly = true)
    public List<TripResponse> getTripsByDate(LocalDate date) {

        return tripRepository.findByTripDate(date)
                .stream()
                .map(TripResponse::from)
                .toList();
    }


    // GET TRIPS FOR A LINE ON A SPECIFIC DATE
    @Transactional(readOnly = true)
    public List<TripResponse> getTripsByLineAndDate(
            UUID lineId,
            LocalDate date
    ) {

        return tripRepository.findBySchedule_Line_IdAndTripDate(
                        lineId,
                        date
                )
                .stream()
                .map(TripResponse::from)
                .toList();
    }


    // CHANGE TRIP STATUS
    public TripResponse changeTripStatus(
            UUID tripId,
            TripStatus status
    ) {

        Trip trip = tripRepository.lockById(tripId).orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (status==TripStatus.IN_PROGRESS && !assignments.existsByTrip_IdAndStatus(tripId,com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE))
            throw new IllegalArgumentException("Trip requires an active assignment");
        trip.changeStatus(status);
        if(status==TripStatus.CANCELLED || status==TripStatus.COMPLETED) {
            assignments.findByTrip_Id(tripId).stream().filter(a->a.getStatus()==com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE).forEach(a->a.release());
        }
        if(status==TripStatus.CANCELLED) bookings.findByTripIdAndStatus(tripId,"CONFIRMED").forEach(com.example.transportservice.booking.Booking::cancel);

        return TripResponse.from(trip);
    }


    // FIND TRIP OR THROW EXCEPTION
    private Trip findTrip(UUID id) {

        return tripRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Trip not found"));
    }
}
