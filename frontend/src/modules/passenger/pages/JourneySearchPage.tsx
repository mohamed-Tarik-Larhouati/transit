
import { useSearchParams, Link } from "react-router-dom";
import {
  ArrowLeft,
  ArrowRight,
  Bus,
  CalendarDays,
  Clock,
  MapPin,
} from "lucide-react";

import { useItineraries } from "../../transport/hooks/useTransport";

function calculateDuration(departure: string, arrival: string) {
  const toMinutes = (time: string) => {
    const [hours, minutes] = time.split(":").map(Number);
    return hours * 60 + minutes;
  };

  const departureMinutes = toMinutes(departure);
  const arrivalMinutes = toMinutes(arrival);

  let duration = arrivalMinutes - departureMinutes;

  if (duration < 0) {
    duration += 24 * 60;
  }

  const hours = Math.floor(duration / 60);
  const minutes = duration % 60;

  return `${hours}h ${minutes}min`;
}

function formatTime(time: string) {
  return time.slice(0, 5);
}

export default function JourneySearchPage() {
  const [searchParams] = useSearchParams();

  const originStationId = searchParams.get("originStationId");
  const destinationStationId = searchParams.get("destinationStationId");
  const travelDate = searchParams.get("travelDate");

  const {
    data: journeys = [],
    isLoading,
    isError,
    error,
  } = useItineraries(
    originStationId,
    destinationStationId,
    travelDate
  );

  const hasValidSearch =
    Boolean(originStationId && destinationStationId && travelDate) &&
    originStationId !== destinationStationId;

  return (
    <main className="min-h-screen bg-slate-50">
      <section className="border-b border-slate-200 bg-white">
        <div className="container py-10">
          <Link
            to="/"
            className="mb-6 inline-flex items-center gap-2 text-sm text-slate-500 hover:text-indigo-600"
          >
            <ArrowLeft size={16} />
            Back to home
          </Link>

          <h1 className="text-3xl font-bold text-slate-950">
            Find your journey
          </h1>

          <p className="mt-2 text-slate-500">
            Compare available journeys and choose the one that suits you.
          </p>

          <div className="mt-7 flex flex-wrap items-center gap-5 rounded-xl border border-slate-200 bg-slate-50 p-5">
            <div>
              <span className="text-xs text-slate-500">Departure</span>
              <p className="font-semibold text-slate-900">
                {journeys[0]?.originStationName ?? originStationId ?? "Not selected"}
              </p>
            </div>

            <ArrowRight className="text-indigo-500" size={18} />

            <div>
              <span className="text-xs text-slate-500">Destination</span>
              <p className="font-semibold text-slate-900">
                {journeys[0]?.destinationStationName ??
                  destinationStationId ??
                  "Not selected"}
              </p>
            </div>

            <div className="flex items-center gap-2 text-sm text-slate-600">
              <CalendarDays size={17} />
              {travelDate || "Date not selected"}
            </div>
          </div>
        </div>
      </section>

      <section className="container py-10">
        <div className="mb-6">
          <h2 className="text-xl font-bold text-slate-950">
            Available journeys
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            {isLoading
              ? "Searching for journeys..."
              : `${journeys.length} journeys found`}
          </p>
        </div>

        {!hasValidSearch ? (
          <div className="rounded-2xl border border-amber-200 bg-white p-10 text-center">
            <MapPin className="mx-auto mb-4 text-amber-500" size={36} />
            <h3 className="font-semibold text-slate-900">
              Invalid search
            </h3>
            <p className="mt-2 text-sm text-slate-500">
              Please select a departure station, destination station and travel date.
            </p>
            <Link
              to="/"
              className="mt-5 inline-flex rounded-lg bg-indigo-600 px-5 py-3 text-sm font-semibold text-white hover:bg-indigo-700"
            >
              Back to search
            </Link>
          </div>
        ) : isLoading ? (
          <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center">
            <Bus className="mx-auto mb-4 animate-pulse text-indigo-500" size={36} />
            <p className="text-slate-600">
              Searching available journeys...
            </p>
          </div>
        ) : isError ? (
          <div className="rounded-2xl border border-red-200 bg-white p-10 text-center">
            <h3 className="font-semibold text-red-600">
              Unable to load journeys
            </h3>
            <p className="mt-2 text-sm text-slate-500">
              {error instanceof Error
                ? error.message
                : "An unexpected error occurred."}
            </p>
          </div>
        ) : journeys.length === 0 ? (
          <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center">
            <Bus className="mx-auto mb-4 text-slate-400" size={36} />
            <h3 className="font-semibold text-slate-900">
              No journeys found
            </h3>
            <p className="mt-2 text-sm text-slate-500">
              No trips are currently available for this route and date.
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {journeys.map((journey) => (
              <article
                key={journey.tripId}
                className="rounded-2xl border border-slate-200 bg-white p-6 transition hover:border-indigo-300 hover:shadow-sm"
              >
                <div className="flex flex-col justify-between gap-6 lg:flex-row lg:items-center">
                  <div className="flex items-start gap-4">
                    <div className="rounded-xl bg-indigo-50 p-3 text-indigo-600">
                      <Bus size={24} />
                    </div>

                    <div>
                      <h3 className="font-semibold text-slate-900">
                        {journey.lineName}
                      </h3>

                      <p className="mt-1 text-sm text-slate-500">
                        {journey.status}
                      </p>
                    </div>
                  </div>

                  <div className="flex flex-1 items-center justify-center gap-5">
                    <div>
                      <p className="text-2xl font-bold text-slate-950">
                        {formatTime(journey.departureTime)}
                      </p>
                      <p className="text-sm text-slate-500">
                        {journey.originStationName}
                      </p>
                    </div>

                    <div className="flex flex-col items-center gap-1">
                      <span className="text-xs text-slate-500">
                        {calculateDuration(
                          journey.departureTime,
                          journey.arrivalTime
                        )}
                      </span>

                      <div className="flex items-center gap-2">
                        <div className="h-px w-10 bg-slate-300" />
                        <Bus size={16} className="text-indigo-500" />
                        <div className="h-px w-10 bg-slate-300" />
                      </div>

                      <span className="text-xs text-slate-400">
                        Direct journey
                      </span>
                    </div>

                    <div>
                      <p className="text-2xl font-bold text-slate-950">
                        {formatTime(journey.arrivalTime)}
                      </p>
                      <p className="text-sm text-slate-500">
                        {journey.destinationStationName}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-center gap-2 border-t border-slate-100 pt-5 lg:border-l lg:border-t-0 lg:pl-6 lg:pt-0">
                    <Clock size={16} className="text-slate-400" />
                    <span className="text-sm text-slate-500">
                      {journey.travelDate}
                    </span>
                    <Link className="tf-button" to={`/journeys/${journey.tripId}/seats?originStationId=${journey.originStationId}&destinationStationId=${journey.destinationStationId}`}>Choose seats</Link>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}
