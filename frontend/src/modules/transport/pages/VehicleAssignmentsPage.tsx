import { useMemo, useState } from "react";
import {
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { Link } from "react-router-dom";
import {
  ArrowLeft,
  BusFront,
  CalendarDays,
  CheckCircle2,
  ClipboardList,
  RefreshCw,
  UserRound,
  XCircle,
} from "lucide-react";
import axios from "axios";
import {apiClient} from "../../../core/api/api-client";

import { transportService } from "../services/transport.service";
import { vehicleAssignmentService } from "../services/vehicle-assignment.service";
import type {
  AssignmentView,
  VehicleAssignmentResponse,
} from "../types/vehicle-assignment.types";

function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const responseMessage = error.response?.data;

    if (typeof responseMessage === "string" && responseMessage.trim()) {
      return responseMessage;
    }

    if (
      responseMessage &&
      typeof responseMessage === "object" &&
      "message" in responseMessage &&
      typeof responseMessage.message === "string"
    ) {
      return responseMessage.message;
    }

    return error.message || "The request could not be completed.";
  }

  return error instanceof Error
    ? error.message
    : "An unexpected error occurred.";
}

function formatDateTime(value: string | null | undefined): string {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) return value.replace("T", " ");

  return new Intl.DateTimeFormat("en-GB", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

function StatusBadge({ status }: { status: string }) {
  const active = status === "ACTIVE";

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-1 text-xs font-semibold ${
        active
          ? "bg-emerald-50 text-emerald-700"
          : "bg-slate-100 text-slate-600"
      }`}
    >
      <span
        className={`mr-2 h-1.5 w-1.5 rounded-full ${
          active ? "bg-emerald-500" : "bg-slate-400"
        }`}
      />
      {status}
    </span>
  );
}

export default function VehicleAssignmentsPage() {
  const queryClient = useQueryClient();

  const [view, setView] = useState<AssignmentView>("all");
  const [driverFilter, setDriverFilter] = useState("");
  const [tripId, setTripId] = useState("");
  const [vehicleId, setVehicleId] = useState("");
  const [driverId, setDriverId] = useState("");
  const [formError, setFormError] = useState("");
  const [formSuccess, setFormSuccess] = useState("");

  const parsedDriverFilter = Number(driverFilter);
  const hasValidDriverFilter =
    Number.isSafeInteger(parsedDriverFilter) && parsedDriverFilter > 0;

  const tripsQuery = useQuery({
    queryKey: ["transport", "trips"],
    queryFn: transportService.getAllTrips,
  });

  const vehiclesQuery=useQuery({queryKey:["vehicles"],queryFn:async()=>(await apiClient.get<{id:string;registrationNumber:string;brand:string;model:string;status:string}[]>("/api/v1/vehicles")).data});
  const driversQuery=useQuery({queryKey:["drivers"],queryFn:async()=>(await apiClient.get<{id:number;firstName:string;lastName:string;status:string}[]>("/api/auth/drivers")).data});
  const assignmentsQuery = useQuery({
    queryKey: [
      "transport",
      "vehicle-assignments",
      view,
      view === "all" ? null : parsedDriverFilter,
    ],
    queryFn: () => {
      if (view === "all") {
        return vehicleAssignmentService.getAll();
      }

      if (!hasValidDriverFilter) {
        return Promise.resolve([]);
      }

      if (view === "driver-trips") {
        return vehicleAssignmentService.getDriverTrips(parsedDriverFilter);
      }

      if (view === "driver-vehicles") {
        return vehicleAssignmentService.getDriverVehicles(parsedDriverFilter);
      }

      return vehicleAssignmentService.getByDriver(parsedDriverFilter);
    },
    enabled: view === "all" || hasValidDriverFilter,
  });

  const assignments = assignmentsQuery.data ?? [];
  const activeCount = useMemo(
    () => assignments.filter((assignment) => assignment.status === "ACTIVE").length,
    [assignments]
  );
  const releasedCount = assignments.length - activeCount;

  const assignMutation = useMutation({
    mutationFn: () =>
      vehicleAssignmentService.assign(tripId, {
        vehicleId,
        driverId: Number(driverId),
      }),
    onSuccess: async () => {
      setFormError("");
      setFormSuccess("The vehicle and driver have been assigned to the trip.");
      setTripId("");
      setVehicleId("");
      setDriverId("");
      setView("all");

      await queryClient.invalidateQueries({
        queryKey: ["transport", "vehicle-assignments"],
      });
    },
    onError: (error: unknown) => {
      setFormSuccess("");
      setFormError(getErrorMessage(error));
    },
  });

  const releaseMutation = useMutation({
    mutationFn: (assignmentId: string) =>
      vehicleAssignmentService.release(assignmentId),
    onSuccess: async () => {
      await queryClient.invalidateQueries({
        queryKey: ["transport", "vehicle-assignments"],
      });
    },
  });

  function handleAssign(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFormError("");
    setFormSuccess("");

    const numericDriverId = Number(driverId);

    if (!tripId || !vehicleId.trim()) {
      setFormError("Select a trip and vehicle.");
      return;
    }

    if (!Number.isSafeInteger(numericDriverId) || numericDriverId <= 0) {
      setFormError("Enter a valid positive driver ID.");
      return;
    }

    assignMutation.mutate();
  }

  function handleRelease(assignment: VehicleAssignmentResponse) {
    const confirmed = window.confirm(
      "Release this vehicle and driver assignment?"
    );

    if (confirmed) {
      releaseMutation.mutate(assignment.id);
    }
  }

  const trips = tripsQuery.data ?? [];

  return (
    <main className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
          <div>
            <Link
              to="/"
              className="mb-3 inline-flex items-center gap-2 text-sm text-slate-500 transition hover:text-indigo-600"
            >
              <ArrowLeft size={16} />
              Back to passenger home
            </Link>
            <p className="text-xs font-bold uppercase tracking-[0.18em] text-indigo-600">
              TransitFlow / Transport management
            </p>
            <h1 className="mt-2 text-2xl font-bold tracking-tight text-slate-950 sm:text-3xl">
              Vehicle assignments
            </h1>
            <p className="mt-2 text-sm text-slate-500">
              Assign vehicles and drivers to scheduled trips.
            </p>
          </div>

          <button
            type="button"
            onClick={() => {
              void queryClient.invalidateQueries({
                queryKey: ["transport", "vehicle-assignments"],
              });
              void queryClient.invalidateQueries({
                queryKey: ["transport", "trips"],
              });
            }}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-700 shadow-sm transition hover:bg-slate-50"
          >
            <RefreshCw size={15} />
            <span className="hidden sm:inline">Refresh</span>
          </button>
        </div>
      </header>

      <div className="mx-auto max-w-7xl space-y-7 px-6 py-8">
        {(formError || assignmentsQuery.isError || tripsQuery.isError) && (
          <div
            role="alert"
            className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700"
          >
            <XCircle className="mt-0.5 shrink-0" size={18} />
            <span>
              {formError ||
                (assignmentsQuery.isError
                  ? getErrorMessage(assignmentsQuery.error)
                  : getErrorMessage(tripsQuery.error))}
            </span>
          </div>
        )}

        {formSuccess && (
          <div
            role="status"
            className="flex items-start gap-3 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700"
          >
            <CheckCircle2 className="mt-0.5 shrink-0" size={18} />
            {formSuccess}
          </div>
        )}

        {releaseMutation.isError && (
          <div
            role="alert"
            className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700"
          >
            {getErrorMessage(releaseMutation.error)}
          </div>
        )}

        {releaseMutation.isSuccess && (
          <div
            role="status"
            className="rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700"
          >
            Assignment released successfully.
          </div>
        )}

        <section className="grid gap-4 sm:grid-cols-3">
          <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <p className="text-sm font-medium text-slate-500">
                Displayed assignments
              </p>
              <ClipboardList className="text-indigo-500" size={19} />
            </div>
            <p className="mt-3 text-3xl font-bold text-slate-950">
              {assignmentsQuery.isLoading ? "—" : assignments.length}
            </p>
          </article>

          <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <p className="text-sm font-medium text-slate-500">
                Active assignments
              </p>
              <BusFront className="text-emerald-600" size={19} />
            </div>
            <p className="mt-3 text-3xl font-bold text-slate-950">
              {assignmentsQuery.isLoading ? "—" : activeCount}
            </p>
          </article>

          <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <p className="text-sm font-medium text-slate-500">
                Released assignments
              </p>
              <CalendarDays className="text-slate-500" size={19} />
            </div>
            <p className="mt-3 text-3xl font-bold text-slate-950">
              {assignmentsQuery.isLoading ? "—" : releasedCount}
            </p>
          </article>
        </section>

        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-6">
            <p className="text-xs font-bold uppercase tracking-wider text-indigo-600">
              Allocation
            </p>
            <h2 className="mt-1 text-lg font-bold text-slate-950">
              Create an assignment
            </h2>
            <p className="mt-1 text-sm text-slate-500">
              Choose a scheduled trip, then provide the vehicle and driver.
            </p>
          </div>

          <form onSubmit={handleAssign} className="grid gap-5 lg:grid-cols-3">
            <div>
              <label
                htmlFor="assignment-trip"
                className="mb-2 block text-sm font-semibold text-slate-700"
              >
                Scheduled trip
              </label>
              <select
                id="assignment-trip"
                value={tripId}
                onChange={(event) => setTripId(event.target.value)}
                required
                disabled={tripsQuery.isLoading}
                className="h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-sm text-slate-800 outline-none transition focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100 disabled:bg-slate-50"
              >
                <option value="">
                  {tripsQuery.isLoading ? "Loading trips..." : "Select a trip"}
                </option>
                {trips.map((trip) => (
                  <option key={trip.id} value={trip.id}>
                    {trip.tripDate} · {trip.departureTime} · {trip.status} · {trip.id}
                  </option>
                ))}
              </select>
              {tripsQuery.isError && (
                <p className="mt-2 text-xs text-red-600">
                  Could not load trips. Check the transport API.
                </p>
              )}
            </div>

            <div>
              <label
                htmlFor="assignment-vehicle"
                className="mb-2 block text-sm font-semibold text-slate-700"
              >
                Vehicle
              </label>
              <select id="assignment-vehicle" value={vehicleId} onChange={e=>setVehicleId(e.target.value)} required className="tf-input"><option value="">Choose vehicle</option>{vehiclesQuery.data?.filter(v=>v.status==="AVAILABLE").map(v=><option key={v.id} value={v.id}>{v.registrationNumber} · {v.brand} {v.model}</option>)}</select>
            </div>

            <div>
              <label
                htmlFor="assignment-driver"
                className="mb-2 block text-sm font-semibold text-slate-700"
              >
                Driver
              </label>
              <select id="assignment-driver" value={driverId} onChange={e=>setDriverId(e.target.value)} required className="tf-input"><option value="">Choose driver</option>{driversQuery.data?.filter(d=>d.status==="ACTIVE").map(d=><option key={d.id} value={d.id}>{d.firstName} {d.lastName}</option>)}</select>
              <p className="mt-1.5 text-xs text-slate-400">
                Choose an active driver.
              </p>
            </div>

            <div className="lg:col-span-3">
              <button
                type="submit"
                disabled={assignMutation.isPending || trips.length === 0}
                className="inline-flex h-11 items-center justify-center rounded-lg bg-indigo-600 px-5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {assignMutation.isPending
                  ? "Creating assignment..."
                  : "Assign vehicle and driver"}
              </button>
            </div>
          </form>
        </section>

        <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
          <div className="border-b border-slate-200 p-6">
            <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-end">
              <div>
                <p className="text-xs font-bold uppercase tracking-wider text-indigo-600">
                  Fleet operations
                </p>
                <h2 className="mt-1 text-lg font-bold text-slate-950">
                  Assignment records
                </h2>
                <p className="mt-1 text-sm text-slate-500">
                  Inspect allocations and release active assignments.
                </p>
              </div>

              <div className="flex flex-col gap-3 sm:flex-row">
                <div>
                  <label
                    htmlFor="assignment-view"
                    className="mb-1.5 block text-xs font-semibold text-slate-600"
                  >
                    Filter records
                  </label>
                  <select
                    id="assignment-view"
                    value={view}
                    onChange={(event) => setView(event.target.value as AssignmentView)}
                    className="h-10 w-full rounded-lg border border-slate-200 bg-white px-3 text-sm outline-none focus:border-indigo-500 sm:w-52"
                  >
                    <option value="all">All assignments</option>
                    <option value="driver">By driver</option>
                    <option value="driver-trips">Driver trips</option>
                    <option value="driver-vehicles">Driver active vehicles</option>
                  </select>
                </div>

                {view !== "all" && (
                  <div>
                    <label
                      htmlFor="assignment-driver-filter"
                      className="mb-1.5 block text-xs font-semibold text-slate-600"
                    >
                      Driver
                    </label>
                    <input
                      id="assignment-driver-filter"
                      type="number"
                      min="1"
                      step="1"
                      value={driverFilter}
                      onChange={(event) => setDriverFilter(event.target.value)}
                      placeholder="Driver ID"
                      className="h-10 w-full rounded-lg border border-slate-200 px-3 text-sm outline-none focus:border-indigo-500 sm:w-36"
                    />
                  </div>
                )}
              </div>
            </div>
          </div>

          {view !== "all" && !hasValidDriverFilter ? (
            <div className="p-10 text-center text-sm text-slate-500">
              Enter a valid driver ID to retrieve that driver's assignments.
            </div>
          ) : assignmentsQuery.isLoading ? (
            <div className="p-10 text-center text-sm text-slate-500">
              Loading assignment records...
            </div>
          ) : assignments.length === 0 ? (
            <div className="p-10 text-center">
              <UserRound className="mx-auto mb-3 text-slate-300" size={30} />
              <p className="font-semibold text-slate-700">
                No assignments found
              </p>
              <p className="mt-1 text-sm text-slate-500">
                There are no records for the selected filter.
              </p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full min-w-[950px] text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
                  <tr>
                    <th className="px-6 py-4 font-semibold">Vehicle</th>
                    <th className="px-6 py-4 font-semibold">Trip</th>
                    <th className="px-6 py-4 font-semibold">Driver ID</th>
                    <th className="px-6 py-4 font-semibold">Scheduled start</th>
                    <th className="px-6 py-4 font-semibold">Scheduled end</th>
                    <th className="px-6 py-4 font-semibold">Status</th>
                    <th className="px-6 py-4 text-right font-semibold">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {assignments.map((assignment) => (
                    <tr key={assignment.id} className="hover:bg-slate-50/70">
                      <td className="px-6 py-4">
                        <p className="font-semibold text-slate-900">
                          {assignment.vehicleRegistrationNumber || "Vehicle"}
                        </p>
                        <p className="mt-1 max-w-44 truncate font-mono text-xs text-slate-400">
                          {assignment.vehicleId}
                        </p>
                      </td>
                      <td className="px-6 py-4">
                        <p className="font-medium text-slate-800">
                          {assignment.tripDate || "—"}
                        </p>
                        <p className="mt-1 max-w-44 truncate font-mono text-xs text-slate-400">
                          {assignment.tripId}
                        </p>
                      </td>
                      <td className="px-6 py-4 text-slate-700">
                        {assignment.driverId ?? "Not assigned"}
                      </td>
                      <td className="px-6 py-4 text-slate-600">
                        {formatDateTime(assignment.scheduledStartAt)}
                      </td>
                      <td className="px-6 py-4 text-slate-600">
                        {formatDateTime(assignment.scheduledEndAt)}
                      </td>
                      <td className="px-6 py-4">
                        <StatusBadge status={assignment.status} />
                      </td>
                      <td className="px-6 py-4 text-right">
                        {assignment.status === "ACTIVE" ? (
                          <button
                            type="button"
                            onClick={() => handleRelease(assignment)}
                            disabled={releaseMutation.isPending}
                            className="rounded-lg border border-red-200 px-3 py-2 text-xs font-semibold text-red-600 transition hover:bg-red-50 disabled:opacity-50"
                          >
                            Release
                          </button>
                        ) : (
                          <span className="text-slate-300">—</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  );
}
