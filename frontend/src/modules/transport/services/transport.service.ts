
import { apiClient } from "../../../core/api/api-client";

import type {
  LineResponse,
  StationResponse,
  LineStationResponse,
  ScheduleResponse,
  TripResponse,
  ItineraryResponse,
} from "../../../types/transport.types";

export const transportService = {
  // Retrieve all transport lines
  getAllLines: async (): Promise<LineResponse[]> => {
    const { data } = await apiClient.get<LineResponse[]>("/api/v1/lines");
    return data;
  },

  // Retrieve all stations
  getAllStations: async (): Promise<StationResponse[]> => {
    const { data } = await apiClient.get<StationResponse[]>("/api/v1/stations");
    return data;
  },

  // Retrieve stations belonging to a specific line
  getLineStations: async (lineId: string): Promise<LineStationResponse[]> => {
    const { data } = await apiClient.get<LineStationResponse[]>(
      `/api/v1/lines/${lineId}/stations`
    );
    return data;
  },

  // Retrieve all schedules
  getAllSchedules: async (): Promise<ScheduleResponse[]> => {
    const { data } = await apiClient.get<ScheduleResponse[]>("/api/v1/schedules");
    return data;
  },

  // Retrieve all trips
  getAllTrips: async (): Promise<TripResponse[]> => {
    const { data } = await apiClient.get<TripResponse[]>("/api/v1/trips");
    return data;
  },

  // Search itineraries between two stations on a specific date
  searchItineraries: async (
    originStationId: string,
    destinationStationId: string,
    travelDate: string
  ): Promise<ItineraryResponse[]> => {
    const { data } = await apiClient.get<ItineraryResponse[]>(
      "/api/v1/itineraries/search",
      {
        params: {
          originStationId,
          destinationStationId,
          travelDate,
        },
      }
    );

    return data;
  },
};
