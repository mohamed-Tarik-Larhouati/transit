
import { useTransportData } from "../hooks/useTransport";

interface SectionProps {
  title: string;
  count: number;
  loading: boolean;
  error: boolean;
  children: React.ReactNode;
}

function DataSection({
  title,
  count,
  loading,
  error,
  children,
}: SectionProps) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
        <h2 className="text-lg font-semibold text-slate-900">{title}</h2>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-sm font-medium text-slate-600">
          {count} records
        </span>
      </div>

      <div className="overflow-x-auto p-6">
        {loading ? (
          <p className="text-sm text-slate-500">Loading {title.toLowerCase()}...</p>
        ) : error ? (
          <p className="text-sm text-red-600">
            Failed to retrieve {title.toLowerCase()}.
          </p>
        ) : count === 0 ? (
          <p className="text-sm text-slate-500">No records found.</p>
        ) : (
          children
        )}
      </div>
    </section>
  );
}

function Status({ value }: { value: string }) {
  const active = value === "ACTIVE";

  return (
    <span
      className={`rounded-full px-2.5 py-1 text-xs font-medium ${
        active
          ? "bg-green-100 text-green-700"
          : "bg-slate-100 text-slate-600"
      }`}
    >
      {value}
    </span>
  );
}

function TransportDataPage() {
  const { lines, stations, schedules, trips } = useTransportData();

  const lineData = lines.data ?? [];
  const stationData = stations.data ?? [];
  const scheduleData = schedules.data ?? [];
  const tripData = trips.data ?? [];

  const totalLoading =
    lines.isLoading ||
    stations.isLoading ||
    schedules.isLoading ||
    trips.isLoading;

  const totalRecords =
    lineData.length +
    stationData.length +
    scheduleData.length +
    tripData.length;

  return (
    <main className="min-h-screen bg-slate-50">
      <div className="mx-auto max-w-7xl space-y-8 px-6 py-10">
        <header>
          <p className="text-sm font-medium uppercase tracking-wider text-indigo-600">
            TransitFlow / Backend integration
          </p>

          <h1 className="mt-2 text-3xl font-bold text-slate-950">
            Transport Data
          </h1>

          <p className="mt-2 text-slate-500">
            Data retrieved from PostgreSQL through the Spring Boot API.
          </p>
        </header>

        <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
          {[
            { label: "Lines", count: lineData.length },
            { label: "Stations", count: stationData.length },
            { label: "Schedules", count: scheduleData.length },
            { label: "Trips", count: tripData.length },
          ].map((item) => (
            <div
              key={item.label}
              className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
            >
              <p className="text-sm text-slate-500">{item.label}</p>
              <p className="mt-2 text-3xl font-bold text-slate-900">
                {totalLoading ? "—" : item.count}
              </p>
            </div>
          ))}
        </div>

        <p className="text-sm text-slate-500">
          {totalLoading
            ? "Retrieving data..."
            : `${totalRecords} records retrieved across all resources.`}
        </p>

        <DataSection
          title="Transport Lines"
          count={lineData.length}
          loading={lines.isLoading}
          error={lines.isError}
        >
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-3 pr-4">Code</th>
                <th className="pb-3 pr-4">Name</th>
                <th className="pb-3 pr-4">Description</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {lineData.map((line) => (
                <tr key={line.id}>
                  <td className="py-3 pr-4 font-medium">{line.code}</td>
                  <td className="py-3 pr-4">{line.name}</td>
                  <td className="py-3 pr-4">{line.description ?? "—"}</td>
                  <td className="py-3">
                    <Status value={line.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </DataSection>

        <DataSection
          title="Stations"
          count={stationData.length}
          loading={stations.isLoading}
          error={stations.isError}
        >
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-3 pr-4">Code</th>
                <th className="pb-3 pr-4">Name</th>
                <th className="pb-3 pr-4">Address</th>
                <th className="pb-3 pr-4">Latitude</th>
                <th className="pb-3 pr-4">Longitude</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {stationData.map((station) => (
                <tr key={station.id}>
                  <td className="py-3 pr-4 font-medium">{station.code}</td>
                  <td className="py-3 pr-4">{station.name}</td>
                  <td className="py-3 pr-4">{station.address}</td>
                  <td className="py-3 pr-4">{station.latitude ?? "—"}</td>
                  <td className="py-3 pr-4">{station.longitude ?? "—"}</td>
                  <td className="py-3">
                    <Status value={station.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </DataSection>

        <DataSection
          title="Schedules"
          count={scheduleData.length}
          loading={schedules.isLoading}
          error={schedules.isError}
        >
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-3 pr-4">Name</th>
                <th className="pb-3 pr-4">Valid from</th>
                <th className="pb-3 pr-4">Valid until</th>
                <th className="pb-3 pr-4">First departure</th>
                <th className="pb-3 pr-4">Last departure</th>
                <th className="pb-3 pr-4">Frequency</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {scheduleData.map((schedule) => (
                <tr key={schedule.id}>
                  <td className="py-3 pr-4 font-medium">{schedule.name}</td>
                  <td className="py-3 pr-4">{schedule.validFrom}</td>
                  <td className="py-3 pr-4">{schedule.validUntil}</td>
                  <td className="py-3 pr-4">{schedule.firstDepartureTime}</td>
                  <td className="py-3 pr-4">{schedule.lastDepartureTime}</td>
                  <td className="py-3 pr-4">{schedule.frequencyMinutes} min</td>
                  <td className="py-3">
                    <Status value={schedule.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </DataSection>

        <DataSection
          title="Trips"
          count={tripData.length}
          loading={trips.isLoading}
          error={trips.isError}
        >
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-3 pr-4">Trip date</th>
                <th className="pb-3 pr-4">Departure</th>
                <th className="pb-3 pr-4">Line ID</th>
                <th className="pb-3 pr-4">Schedule ID</th>
                <th className="pb-3 pr-4">Stops</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {tripData.map((trip) => (
                <tr key={trip.id}>
                  <td className="py-3 pr-4">{trip.tripDate}</td>
                  <td className="py-3 pr-4">{trip.departureTime}</td>
                  <td className="py-3 pr-4 font-mono text-xs">{trip.lineId}</td>
                  <td className="py-3 pr-4 font-mono text-xs">{trip.scheduleId}</td>
                  <td className="py-3 pr-4">{trip.stops?.length ?? 0}</td>
                  <td className="py-3">
                    <Status value={trip.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </DataSection>
      </div>
    </main>
  );
}

export default TransportDataPage;
