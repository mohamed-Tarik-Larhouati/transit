
import { useQuery } from "@tanstack/react-query";
import { transportService } from "../services/transport.service";

export function useTransportData() {
  const lines = useQuery({
    queryKey: ["transport", "lines"],
    queryFn: transportService.getAllLines,
  });

  const stations = useQuery({
    queryKey: ["transport", "stations"],
    queryFn: transportService.getAllStations,
  });

  const schedules = useQuery({
    queryKey: ["transport", "schedules"],
    queryFn: transportService.getAllSchedules,
  });

  const trips = useQuery({
    queryKey: ["transport", "trips"],
    queryFn: transportService.getAllTrips,
  });

  return {
    lines,
    stations,
    schedules,
    trips,
    isLoading:
      lines.isLoading ||
      stations.isLoading ||
      schedules.isLoading ||
      trips.isLoading,
    isError:
      lines.isError ||
      stations.isError ||
      schedules.isError ||
      trips.isError,
  };
}

export function useItineraries(
  originStationId: string | null,
  destinationStationId: string | null,
  travelDate: string | null
) {
  return useQuery({
    queryKey: [
      "transport",
      "itineraries",
      originStationId,
      destinationStationId,
      travelDate,
    ],
    queryFn: () =>
      transportService.searchItineraries(
        originStationId!,
        destinationStationId!,
        travelDate!
      ),
    enabled: Boolean(
      originStationId &&
      destinationStationId &&
      travelDate &&
      originStationId !== destinationStationId
    ),
  });
}
