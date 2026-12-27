
import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";

import { transportService } from "../../modules/transport/services/transport.service";
import { adminScheduleService } from "../services/adminScheduleService";

import type {
  LineResponse,
  ScheduleResponse,
} from "../../types/transport.types";

type ScheduleForm = {
  lineId: string;
  name: string;
  validFrom: string;
  validUntil: string;
  firstDepartureTime: string;
  lastDepartureTime: string;
  frequencyMinutes: string;
  operatingDays: string[];
};

const DAYS = [
  { value: "MONDAY", label: "Monday" },
  { value: "TUESDAY", label: "Tuesday" },
  { value: "WEDNESDAY", label: "Wednesday" },
  { value: "THURSDAY", label: "Thursday" },
  { value: "FRIDAY", label: "Friday" },
  { value: "SATURDAY", label: "Saturday" },
  { value: "SUNDAY", label: "Sunday" },
];

const emptyForm: ScheduleForm = {
  lineId: "",
  name: "",
  validFrom: "",
  validUntil: "",
  firstDepartureTime: "",
  lastDepartureTime: "",
  frequencyMinutes: "30",
  operatingDays: [],
};

function getErrorMessage(error: unknown): string {
  const candidate = error as {
    response?: { data?: { message?: string } };
    message?: string;
  };

  return (
    candidate.response?.data?.message ||
    candidate.message ||
    "An unexpected error occurred."
  );
}

export default function SchedulesPage() {
  const [schedules, setSchedules] = useState<ScheduleResponse[]>([]);
  const [lines, setLines] = useState<LineResponse[]>([]);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [search, setSearch] = useState("");
  const [lineFilter, setLineFilter] = useState("ALL");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const [modalOpen, setModalOpen] = useState(false);
  const [editingSchedule, setEditingSchedule] =
    useState<ScheduleResponse | null>(null);

  const [form, setForm] = useState<ScheduleForm>(emptyForm);

  const loadData = async () => {
    setLoading(true);
    setError("");

    try {
      const [scheduleData, lineData] = await Promise.all([
        transportService.getAllSchedules(),
        transportService.getAllLines(),
      ]);

      setSchedules(scheduleData);
      setLines(lineData);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, []);

  const filteredSchedules = useMemo(() => {
    return schedules.filter((schedule) => {
      const matchesSearch =
        schedule.name.toLowerCase().includes(search.toLowerCase());

      const matchesLine =
        lineFilter === "ALL" || schedule.lineId === lineFilter;

      const matchesStatus =
        statusFilter === "ALL" || schedule.status === statusFilter;

      return matchesSearch && matchesLine && matchesStatus;
    });
  }, [schedules, search, lineFilter, statusFilter]);

  const getLineName = (lineId: string) => {
    const line = lines.find((item) => item.id === lineId);
    return line ? `${line.code} — ${line.name}` : "Unknown line";
  };

  const openCreateModal = () => {
    setEditingSchedule(null);

    setForm({
      ...emptyForm,
      lineId: lines[0]?.id || "",
    });

    setError("");
    setModalOpen(true);
  };

  const openEditModal = (schedule: ScheduleResponse) => {
    setEditingSchedule(schedule);

    setForm({
      lineId: schedule.lineId,
      name: schedule.name,
      validFrom: schedule.validFrom,
      validUntil: schedule.validUntil,
      firstDepartureTime: schedule.firstDepartureTime.slice(0, 5),
      lastDepartureTime: schedule.lastDepartureTime.slice(0, 5),
      frequencyMinutes: String(schedule.frequencyMinutes),
      operatingDays: schedule.operatingDays,
    });

    setError("");
    setModalOpen(true);
  };

  const closeModal = () => {
    if (saving) return;

    setModalOpen(false);
    setEditingSchedule(null);
    setForm(emptyForm);
  };

  const updateField = (
    field: keyof ScheduleForm,
    value: string
  ) => {
    setForm((previous) => ({
      ...previous,
      [field]: value,
    }));
  };

  const toggleDay = (day: string) => {
    setForm((previous) => ({
      ...previous,
      operatingDays: previous.operatingDays.includes(day)
        ? previous.operatingDays.filter((item) => item !== day)
        : [...previous.operatingDays, day],
    }));
  };

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    setError("");
    setSuccess("");

    if (!form.lineId) {
      setError("Please select a transport line.");
      return;
    }

    if (form.validUntil < form.validFrom) {
      setError("The validity end date must be after the start date.");
      return;
    }

    if (form.lastDepartureTime < form.firstDepartureTime) {
      setError("The last departure must be after the first departure.");
      return;
    }

    if (form.operatingDays.length === 0) {
      setError("Select at least one operating day.");
      return;
    }

    const frequency = Number(form.frequencyMinutes);

    if (!Number.isInteger(frequency) || frequency <= 0) {
      setError("Frequency must be a positive integer.");
      return;
    }

    const payload = {
      lineId: form.lineId,
      name: form.name.trim(),
      validFrom: form.validFrom,
      validUntil: form.validUntil,
      firstDepartureTime: `${form.firstDepartureTime}:00`,
      lastDepartureTime: `${form.lastDepartureTime}:00`,
      frequencyMinutes: frequency,
      operatingDays: form.operatingDays,
    };

    setSaving(true);

    try {
      if (editingSchedule) {
        await adminScheduleService.update(editingSchedule.id, payload);
        setSuccess("Schedule updated successfully.");
      } else {
        await adminScheduleService.create(payload);
        setSuccess("Schedule created successfully.");
      }

      setModalOpen(false);
      setEditingSchedule(null);
      setForm(emptyForm);

      await loadData();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleStatusChange = async (schedule: ScheduleResponse) => {
    const nextStatus =
      schedule.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";

    const confirmed = window.confirm(
      `Are you sure you want to ${nextStatus === "ACTIVE" ? "activate" : "deactivate"} this schedule?`
    );

    if (!confirmed) return;

    setError("");
    setSuccess("");

    try {
      await adminScheduleService.updateStatus(schedule.id, nextStatus);
      setSuccess("Schedule status updated successfully.");
      await loadData();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div className="admin-management-page">
      <div className="admin-management-heading">
        <div>
          <span className="admin-eyebrow">TRANSPORT MANAGEMENT</span>
          <h1>Schedules</h1>
          <p>Manage line schedules, departure times and operating days.</p>
        </div>

        <button
          className="admin-primary-button"
          onClick={openCreateModal}
          disabled={lines.length === 0}
        >
          + Create schedule
        </button>
      </div>

      {error && !modalOpen && (
        <div className="admin-alert">{error}</div>
      )}

      {success && (
        <div className="admin-alert">{success}</div>
      )}

      <div className="admin-management-toolbar">
        <input
          type="search"
          placeholder="Search schedules..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />

        <select
          value={lineFilter}
          onChange={(event) => setLineFilter(event.target.value)}
        >
          <option value="ALL">All lines</option>
          {lines.map((line) => (
            <option key={line.id} value={line.id}>
              {line.code} — {line.name}
            </option>
          ))}
        </select>

        <select
          value={statusFilter}
          onChange={(event) => setStatusFilter(event.target.value)}
        >
          <option value="ALL">All statuses</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
        </select>
      </div>

      <div className="admin-table-container">
        <table className="admin-table">
          <thead>
            <tr>
              <th>Schedule</th>
              <th>Line</th>
              <th>Validity</th>
              <th>Departure</th>
              <th>Frequency</th>
              <th>Operating days</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {loading ? (
              <tr>
                <td colSpan={8} className="admin-table-message">
                  Loading schedules...
                </td>
              </tr>
            ) : filteredSchedules.length === 0 ? (
              <tr>
                <td colSpan={8} className="admin-table-message">
                  No schedules found.
                </td>
              </tr>
            ) : (
              filteredSchedules.map((schedule) => (
                <tr key={schedule.id}>
                  <td>
                    <strong>{schedule.name}</strong>
                  </td>

                  <td>{getLineName(schedule.lineId)}</td>

                  <td>
                    {schedule.validFrom}
                    <br />
                    <span>to {schedule.validUntil}</span>
                  </td>

                  <td>
                    {schedule.firstDepartureTime.slice(0, 5)}
                    {" – "}
                    {schedule.lastDepartureTime.slice(0, 5)}
                  </td>

                  <td>{schedule.frequencyMinutes} min</td>

                  <td>
                    {schedule.operatingDays
                      .map((day) => day.slice(0, 3))
                      .join(", ")}
                  </td>

                  <td>
                    <span
                      className={`admin-status-badge ${schedule.status.toLowerCase()}`}
                    >
                      {schedule.status}
                    </span>
                  </td>

                  <td>
                    <div className="admin-table-actions">
                      <button
                        className="admin-edit-button"
                        onClick={() => openEditModal(schedule)}
                      >
                        Edit
                      </button>

                      <button
                        className="admin-edit-button"
                        onClick={() => void handleStatusChange(schedule)}
                      >
                        {schedule.status === "ACTIVE"
                          ? "Deactivate"
                          : "Activate"}
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <div className="admin-table-footer">
        Showing {filteredSchedules.length} of {schedules.length} schedules
      </div>

      {modalOpen && (
        <div
          className="admin-modal-backdrop"
          onClick={(event) => {
            if (event.target === event.currentTarget) closeModal();
          }}
        >
          <div className="admin-modal">
            <div className="admin-modal-heading">
              <div>
                <span className="admin-eyebrow">SCHEDULE CONFIGURATION</span>
                <h2>
                  {editingSchedule ? "Edit schedule" : "Create schedule"}
                </h2>
              </div>

              <button
                className="admin-close-button"
                onClick={closeModal}
                disabled={saving}
              >
                ×
              </button>
            </div>

            {error && <div className="admin-alert">{error}</div>}

            <form onSubmit={handleSubmit}>
              <div className="admin-form-row">
                <label>
                  Schedule name
                  <input
                    type="text"
                    required
                    maxLength={100}
                    value={form.name}
                    onChange={(event) =>
                      updateField("name", event.target.value)
                    }
                    placeholder="e.g. Morning weekday schedule"
                  />
                </label>

                <label>
                  Transport line
                  <select
                    required
                    value={form.lineId}
                    onChange={(event) =>
                      updateField("lineId", event.target.value)
                    }
                  >
                    <option value="">Select a line</option>
                    {lines.map((line) => (
                      <option key={line.id} value={line.id}>
                        {line.code} — {line.name}
                      </option>
                    ))}
                  </select>
                </label>
              </div>

              <div className="admin-form-row">
                <label>
                  Valid from
                  <input
                    type="date"
                    required
                    value={form.validFrom}
                    onChange={(event) =>
                      updateField("validFrom", event.target.value)
                    }
                  />
                </label>

                <label>
                  Valid until
                  <input
                    type="date"
                    required
                    min={form.validFrom || undefined}
                    value={form.validUntil}
                    onChange={(event) =>
                      updateField("validUntil", event.target.value)
                    }
                  />
                </label>
              </div>

              <div className="admin-form-row">
                <label>
                  First departure
                  <input
                    type="time"
                    required
                    value={form.firstDepartureTime}
                    onChange={(event) =>
                      updateField("firstDepartureTime", event.target.value)
                    }
                  />
                </label>

                <label>
                  Last departure
                  <input
                    type="time"
                    required
                    min={form.firstDepartureTime || undefined}
                    value={form.lastDepartureTime}
                    onChange={(event) =>
                      updateField("lastDepartureTime", event.target.value)
                    }
                  />
                </label>
              </div>

              <div className="admin-form-row">
                <label>
                  Frequency (minutes)
                  <input
                    type="number"
                    required
                    min={1}
                    step={1}
                    value={form.frequencyMinutes}
                    onChange={(event) =>
                      updateField("frequencyMinutes", event.target.value)
                    }
                  />
                </label>
              </div>

              <div className="admin-days-field">
                <span>Operating days</span>

                <div className="admin-days-grid">
                  {DAYS.map((day) => (
                    <label key={day.value}>
                      <input
                        type="checkbox"
                        checked={form.operatingDays.includes(day.value)}
                        onChange={() => toggleDay(day.value)}
                      />
                      {day.label}
                    </label>
                  ))}
                </div>
              </div>

              <div className="admin-modal-actions">
                <button
                  type="button"
                  className="admin-secondary-button"
                  onClick={closeModal}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="admin-primary-button"
                  disabled={saving}
                >
                  {saving
                    ? "Saving..."
                    : editingSchedule
                      ? "Save changes"
                      : "Create schedule"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
