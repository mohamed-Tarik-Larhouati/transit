export interface VehicleAssignmentResponse {
  id: string;
  vehicleId: string;
  vehicleRegistrationNumber: string;
  tripId: string;
  tripDate: string;
  scheduledStartAt: string;
  scheduledEndAt: string;
  status: string;
  tripStatus: string;
  driverId: number | null;
  assignedAt: string;
  releasedAt: string | null;
}

export interface AssignVehicleRequest {
  vehicleId: string;
  driverId: number;
}

export type AssignmentView = "all" | "driver" | "driver-trips" | "driver-vehicles";
