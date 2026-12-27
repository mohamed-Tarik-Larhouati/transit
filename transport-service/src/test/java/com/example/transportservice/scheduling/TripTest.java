package com.example.transportservice.scheduling;
import com.example.transportservice.line.domain.*;
import com.example.transportservice.scheduling.domain.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class TripTest {
 private Schedule schedule(){
  var line=Line.builder().code("T").name("Test line").status(EntityStatus.ACTIVE).build();
  return Schedule.builder().line(line).name("Test").validFrom(LocalDate.of(2026,1,1)).validUntil(LocalDate.of(2026,12,31)).firstDepartureTime(LocalTime.of(8,0)).lastDepartureTime(LocalTime.of(18,0)).frequencyMinutes(30).operatingDays(Set.of(DayOfWeek.MONDAY)).status(ScheduleStatus.ACTIVE).build();
 }
 private Trip trip(){return Trip.builder().schedule(schedule()).tripDate(LocalDate.of(2026,1,5)).departureTime(LocalTime.of(8,0)).status(TripStatus.SCHEDULED).build();}
 @Test void validTransitions(){var t=trip();t.changeStatus(TripStatus.IN_PROGRESS);t.changeStatus(TripStatus.COMPLETED);assertEquals(TripStatus.COMPLETED,t.getStatus());}
 @Test void cancelledTripCannotRestart(){var t=trip();t.changeStatus(TripStatus.CANCELLED);assertThrows(IllegalArgumentException.class,()->t.changeStatus(TripStatus.IN_PROGRESS));}
 @Test void scheduleRejectsNonOperatingDay(){assertThrows(IllegalArgumentException.class,()->Trip.builder().schedule(schedule()).tripDate(LocalDate.of(2026,1,6)).departureTime(LocalTime.of(8,0)).status(TripStatus.SCHEDULED).build());}
}
