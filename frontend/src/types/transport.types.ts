
export type EntityStatus = "ACTIVE" | "INACTIVE";

export interface LineResponse {
  id: string;
  code: string;
  name: string;
  description: string | null;
  status: EntityStatus;
  createdAt: string;
  updatedAt: string;
}

export interface StationResponse {
  id: string;
  code: string;
  name: string;
  address: string;
  latitude: number | null;
  longitude: number | null;
  status: EntityStatus;
  createdAt: string;
  updatedAt: string;
}

export interface LineStationResponse {
  stationId: string;
  stationCode: string;
  stationName: string;
  sequenceOrder: number;
}

export interface ScheduleResponse {
  id: string;
  lineId: string;
  name: string;
  validFrom: string;
  validUntil: string;
  firstDepartureTime: string;
  lastDepartureTime: string;
  frequencyMinutes: number;
  operatingDays: string[];
  status: string;
}

export interface TripStopResponse {
  id: string;
  stationId: string;
  stationName: string;
  stopOrder: number;
  arrivalTime: string | null;
  departureTime: string | null;
  notes: string | null;
}

export interface TripResponse {
  id: string;
  scheduleId: string;
  lineId: string;
  tripDate: string;
  departureTime: string;
  status: string;
  stops: TripStopResponse[];
}

export interface ItineraryResponse {
  tripId: string;
  lineId: string;
  lineName: string;
  travelDate: string;
  originStationId: string;
  originStationName: string;
  departureTime: string;
  destinationStationId: string;
  destinationStationName: string;
  arrivalTime: string;
  status: string;
}
