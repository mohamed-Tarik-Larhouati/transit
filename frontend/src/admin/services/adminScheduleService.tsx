
import { apiClient } from "../../core/api/api-client";
import type { ScheduleResponse } from "../../types/transport.types";

export interface SchedulePayload {
  lineId: string;
  name: string;
  validFrom: string;
  validUntil: string;
  firstDepartureTime: string;
  lastDepartureTime: string;
  frequencyMinutes: number;
  operatingDays: string[];
}

export const adminScheduleService = {
  create: async (payload: SchedulePayload): Promise<ScheduleResponse> => {
    const { data } = await apiClient.post<ScheduleResponse>(
      "/api/v1/schedules",
      payload
    );
    return data;
  },

  update: async (
    id: string,
    payload: SchedulePayload
  ): Promise<ScheduleResponse> => {
    const { data } = await apiClient.put<ScheduleResponse>(
      `/api/v1/schedules/${id}`,
      payload
    );
    return data;
  },

  updateStatus: async (
    id: string,
    status: "ACTIVE" | "INACTIVE"
  ): Promise<ScheduleResponse> => {
    const { data } = await apiClient.patch<ScheduleResponse>(
      `/api/v1/schedules/${id}/status`,
      { status }
    );
    return data;
  },
};
