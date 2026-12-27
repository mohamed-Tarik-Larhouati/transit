import { apiClient } from "../../../core/api/api-client";

import type {
  AssignVehicleRequest,
  VehicleAssignmentResponse,
} from "../types/vehicle-assignment.types";

export const vehicleAssignmentService = {
  getAll: async (): Promise<VehicleAssignmentResponse[]> => {
    const { data } = await apiClient.get<VehicleAssignmentResponse[]>(
      "/api/v1/assignments"
    );
    return data;
  },

  getByDriver: async (driverId: number): Promise<VehicleAssignmentResponse[]> => {
    const { data } = await apiClient.get<VehicleAssignmentResponse[]>(
      `/api/v1/assignments/driver/${driverId}`
    );
    return data;
  },

  getDriverTrips: async (driverId: number): Promise<VehicleAssignmentResponse[]> => {
    const { data } = await apiClient.get<VehicleAssignmentResponse[]>(
      `/api/v1/assignments/driver/${driverId}/trips`
    );
    return data;
  },

  getDriverVehicles: async (driverId: number): Promise<VehicleAssignmentResponse[]> => {
    const { data } = await apiClient.get<VehicleAssignmentResponse[]>(
      `/api/v1/assignments/driver/${driverId}/vehicles`
    );
    return data;
  },

  assign: async (
    tripId: string,
    request: AssignVehicleRequest
  ): Promise<VehicleAssignmentResponse> => {
    const { data } = await apiClient.post<VehicleAssignmentResponse>(
      `/api/v1/trips/${tripId}/assignments`,
      request
    );
    return data;
  },

  release: async (assignmentId: string): Promise<VehicleAssignmentResponse> => {
    const { data } = await apiClient.patch<VehicleAssignmentResponse>(
      `/api/v1/assignments/${assignmentId}/release`
    );
    return data;
  },
};
