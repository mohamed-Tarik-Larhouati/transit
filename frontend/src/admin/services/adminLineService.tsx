
import { apiClient } from "../../core/api/api-client";
import type {
  LineResponse,
  LineStationResponse,
  StationResponse,
} from "../../types/transport.types";

export interface LinePayload {
  code: string;
  name: string;
  description: string;
}

export interface LineStationPayload {
  stationId: string;
  sequenceOrder: number;
}

export const adminLineService = {
  getAll: async (): Promise<LineResponse[]> => {
    const { data } = await apiClient.get<LineResponse[]>("/api/v1/lines", {
      params: { includeInactive: true },
    });
    return data;
  },

  create: async (payload: LinePayload): Promise<LineResponse> => {
    const { data } = await apiClient.post<LineResponse>(
      "/api/v1/lines",
      payload
    );
    return data;
  },

  update: async (
    id: string,
    payload: LinePayload
  ): Promise<LineResponse> => {
    const { data } = await apiClient.put<LineResponse>(
      `/api/v1/lines/${id}`,
      payload
    );
    return data;
  },

  updateStatus: async (
    id: string,
    status: "ACTIVE" | "INACTIVE"
  ): Promise<LineResponse> => {
    const { data } = await apiClient.patch<LineResponse>(
      `/api/v1/lines/${id}/status`,
      { status }
    );
    return data;
  },

  getStations: async (
    lineId: string
  ): Promise<LineStationResponse[]> => {
    const { data } = await apiClient.get<LineStationResponse[]>(
      `/api/v1/lines/${lineId}/stations`,
      { params: { includeInactive: true } }
    );
    return data;
  },

  addStation: async (
    lineId: string,
    payload: LineStationPayload
  ): Promise<LineStationResponse> => {
    const { data } = await apiClient.post<LineStationResponse>(
      `/api/v1/lines/${lineId}/stations`,
      payload
    );
    return data;
  },

  reorderStations: async (
    lineId: string,
    stations: LineStationPayload[]
  ): Promise<LineStationResponse[]> => {
    const { data } = await apiClient.put<LineStationResponse[]>(
      `/api/v1/lines/${lineId}/stations`,
      stations
    );
    return data;
  },

  removeStation: async (
    lineId: string,
    stationId: string
  ): Promise<void> => {
    await apiClient.delete(
      `/api/v1/lines/${lineId}/stations/${stationId}`
    );
  },
};
