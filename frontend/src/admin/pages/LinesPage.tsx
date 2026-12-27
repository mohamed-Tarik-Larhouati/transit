
import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";

import { transportService } from "../../modules/transport/services/transport.service";
import { adminLineService } from "../services/adminLineService";

import type {
  LineResponse,
  LineStationResponse,
  StationResponse,
} from "../../types/transport.types";

type LineForm = {
  code: string;
  name: string;
  description: string;
};

const emptyForm: LineForm = {
  code: "",
  name: "",
  description: "",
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

export default function LinesPage() {
  const [lines, setLines] = useState<LineResponse[]>([]);
  const [stations, setStations] = useState<StationResponse[]>([]);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const [lineModalOpen, setLineModalOpen] = useState(false);
  const [editingLine, setEditingLine] = useState<LineResponse | null>(null);
  const [form, setForm] = useState<LineForm>(emptyForm);

  const [selectedLine, setSelectedLine] = useState<LineResponse | null>(null);
  const [lineStations, setLineStations] = useState<LineStationResponse[]>([]);
  const [availableStationId, setAvailableStationId] = useState("");
  const [stationsLoading, setStationsLoading] = useState(false);

  const loadData = async () => {
    setLoading(true);
    setError("");

    try {
      const [lineData, stationData] = await Promise.all([
        adminLineService.getAll(),
        transportService.getAllStations(),
      ]);

      setLines(lineData);
      setStations(stationData);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, []);

  const filteredLines = useMemo(() => {
    return lines.filter((line) => {
      const query = search.toLowerCase();

      const matchesSearch =
        line.code.toLowerCase().includes(query) ||
        line.name.toLowerCase().includes(query) ||
        (line.description || "").toLowerCase().includes(query);

      const matchesStatus =
        statusFilter === "ALL" || line.status === statusFilter;

      return matchesSearch && matchesStatus;
    });
  }, [lines, search, statusFilter]);

  const openCreateModal = () => {
    setEditingLine(null);
    setForm(emptyForm);
    setError("");
    setLineModalOpen(true);
  };

  const openEditModal = (line: LineResponse) => {
    setEditingLine(line);
    setForm({
      code: line.code,
      name: line.name,
      description: line.description || "",
    });
    setError("");
    setLineModalOpen(true);
  };

  const closeLineModal = () => {
    if (saving) return;
    setLineModalOpen(false);
    setEditingLine(null);
    setForm(emptyForm);
  };

  const handleLineSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError("");
    setSuccess("");

    const payload = {
      code: form.code.trim().toUpperCase(),
      name: form.name.trim(),
      description: form.description.trim(),
    };

    if (!payload.code || !payload.name) {
      setError("Line code and name are required.");
      return;
    }

    setSaving(true);

    try {
      if (editingLine) {
        await adminLineService.update(editingLine.id, payload);
        setSuccess("Line updated successfully.");
      } else {
        await adminLineService.create(payload);
        setSuccess("Line created successfully.");
      }

      closeLineModal();
      await loadData();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleStatusChange = async (line: LineResponse) => {
    const nextStatus =
      line.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";

    const confirmed = window.confirm(
      `Are you sure you want to ${nextStatus === "ACTIVE" ? "activate" : "deactivate"} ${line.name}?`
    );

    if (!confirmed) return;

    setError("");
    setSuccess("");

    try {
      await adminLineService.updateStatus(line.id, nextStatus);
      setSuccess("Line status updated successfully.");
      await loadData();

      if (selectedLine?.id === line.id) {
        setSelectedLine({ ...line, status: nextStatus });
      }
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const openStationManager = async (line: LineResponse) => {
    setSelectedLine(line);
    setLineStations([]);
    setAvailableStationId("");
    setStationsLoading(true);
    setError("");

    try {
      const data = await adminLineService.getStations(line.id);
      setLineStations(data);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setStationsLoading(false);
    }
  };

  const closeStationManager = () => {
    setSelectedLine(null);
    setLineStations([]);
    setAvailableStationId("");
  };

  const assignedStationIds = lineStations.map((item) => item.stationId);

  const availableStations = stations.filter(
    (station) =>
      station.status === "ACTIVE" &&
      !assignedStationIds.includes(station.id)
  );

  const handleAddStation = async () => {
    if (!selectedLine || !availableStationId) return;

    setError("");
    setSuccess("");

    try {
      const nextOrder =
        lineStations.length === 0
          ? 1
          : Math.max(...lineStations.map((item) => item.sequenceOrder)) + 1;

      await adminLineService.addStation(selectedLine.id, {
        stationId: availableStationId,
        sequenceOrder: nextOrder,
      });

      const updated = await adminLineService.getStations(selectedLine.id);
      setLineStations(updated);
      setAvailableStationId("");
      setSuccess("Station added successfully.");
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleRemoveStation = async (station: LineStationResponse) => {
    if (!selectedLine) return;

    const confirmed = window.confirm(
      `Remove ${station.stationName} from ${selectedLine.name}?`
    );

    if (!confirmed) return;

    setError("");
    setSuccess("");

    try {
      await adminLineService.removeStation(
        selectedLine.id,
        station.stationId
      );

      const updated = await adminLineService.getStations(selectedLine.id);
      setLineStations(updated);
      setSuccess("Station removed from line.");
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleMoveStation = async (
    index: number,
    direction: -1 | 1
  ) => {
    if (!selectedLine) return;

    const targetIndex = index + direction;

    if (targetIndex < 0 || targetIndex >= lineStations.length) return;

    const reordered = [...lineStations];
    [reordered[index], reordered[targetIndex]] = [
      reordered[targetIndex],
      reordered[index],
    ];

    const payload = reordered.map((station, position) => ({
      stationId: station.stationId,
      sequenceOrder: position + 1,
    }));

    setError("");
    setSuccess("");

    try {
      const updated = await adminLineService.reorderStations(
        selectedLine.id,
        payload
      );

      setLineStations(updated);
      setSuccess("Station order updated.");
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div className="admin-management-page">
      <div className="admin-management-heading">
        <div>
          <span className="admin-eyebrow">TRANSPORT MANAGEMENT</span>
          <h1>Lines</h1>
          <p>Manage transport routes and their station sequences.</p>
        </div>

        <button
          className="admin-primary-button"
          onClick={openCreateModal}
        >
          + Create line
        </button>
      </div>

      {error && !lineModalOpen && (
        <div className="admin-alert">{error}</div>
      )}

      {success && (
        <div className="admin-alert">{success}</div>
      )}

      <div className="admin-management-toolbar">
        <input
          type="search"
          placeholder="Search by code, name or description..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />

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
              <th>Code</th>
              <th>Line</th>
              <th>Description</th>
              <th>Stations</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {loading ? (
              <tr>
                <td colSpan={6} className="admin-table-message">
                  Loading lines...
                </td>
              </tr>
            ) : filteredLines.length === 0 ? (
              <tr>
                <td colSpan={6} className="admin-table-message">
                  No lines found.
                </td>
              </tr>
            ) : (
              filteredLines.map((line) => (
                <tr key={line.id}>
                  <td><strong>{line.code}</strong></td>
                  <td>{line.name}</td>
                  <td>{line.description || "—"}</td>
                  <td>
                    <button
                      className="admin-edit-button"
                      onClick={() => void openStationManager(line)}
                    >
                      Manage stations
                    </button>
                  </td>
                  <td>
                    <span
                      className={`admin-status-badge ${line.status.toLowerCase()}`}
                    >
                      {line.status}
                    </span>
                  </td>
                  <td>
                    <div className="admin-table-actions">
                      <button
                        className="admin-edit-button"
                        onClick={() => openEditModal(line)}
                      >
                        Edit
                      </button>
                      <button
                        className="admin-edit-button"
                        onClick={() => void handleStatusChange(line)}
                      >
                        {line.status === "ACTIVE" ? "Deactivate" : "Activate"}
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
        Showing {filteredLines.length} of {lines.length} lines
      </div>

      {lineModalOpen && (
        <div
          className="admin-modal-backdrop"
          onClick={(event) => {
            if (event.target === event.currentTarget) closeLineModal();
          }}
        >
          <div className="admin-modal">
            <div className="admin-modal-heading">
              <div>
                <span className="admin-eyebrow">LINE CONFIGURATION</span>
                <h2>{editingLine ? "Edit line" : "Create line"}</h2>
              </div>
              <button
                className="admin-close-button"
                onClick={closeLineModal}
                disabled={saving}
              >
                ×
              </button>
            </div>

            {error && <div className="admin-alert">{error}</div>}

            <form onSubmit={handleLineSubmit}>
              <div className="admin-form-row">
                <label>
                  Line code
                  <input
                    required
                    maxLength={20}
                    value={form.code}
                    onChange={(event) =>
                      setForm({ ...form, code: event.target.value })
                    }
                    placeholder="e.g. CAS-RAB"
                  />
                </label>

                <label>
                  Line name
                  <input
                    required
                    maxLength={150}
                    value={form.name}
                    onChange={(event) =>
                      setForm({ ...form, name: event.target.value })
                    }
                    placeholder="e.g. Casablanca - Rabat"
                  />
                </label>
              </div>

              <div className="admin-form-row">
                <label>
                  Description
                  <textarea
                    rows={4}
                    value={form.description}
                    onChange={(event) =>
                      setForm({ ...form, description: event.target.value })
                    }
                    placeholder="Describe this transport line..."
                  />
                </label>
              </div>

              <div className="admin-modal-actions">
                <button
                  type="button"
                  className="admin-secondary-button"
                  onClick={closeLineModal}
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
                    : editingLine
                      ? "Save changes"
                      : "Create line"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {selectedLine && (
        <div className="admin-modal-backdrop">
          <div className="admin-modal admin-line-stations-modal">
            <div className="admin-modal-heading">
              <div>
                <span className="admin-eyebrow">ROUTE CONFIGURATION</span>
                <h2>{selectedLine.code} — Stations</h2>
                <p>{selectedLine.name}</p>
              </div>

              <button
                className="admin-close-button"
                onClick={closeStationManager}
              >
                ×
              </button>
            </div>

            {error && <div className="admin-alert">{error}</div>}

            {selectedLine.status === "INACTIVE" && (
              <div className="admin-alert">
                This line is inactive. Activate it before modifying its stations.
              </div>
            )}

            {selectedLine.status === "ACTIVE" && (
              <div className="admin-add-station">
                <select
                  value={availableStationId}
                  onChange={(event) => setAvailableStationId(event.target.value)}
                >
                  <option value="">Select a station to add</option>
                  {availableStations.map((station) => (
                    <option key={station.id} value={station.id}>
                      {station.code} — {station.name}
                    </option>
                  ))}
                </select>

                <button
                  className="admin-primary-button"
                  onClick={() => void handleAddStation()}
                  disabled={!availableStationId}
                >
                  Add station
                </button>
              </div>
            )}

            <div className="admin-line-stations-list">
              {stationsLoading ? (
                <p className="admin-table-message">Loading stations...</p>
              ) : lineStations.length === 0 ? (
                <p className="admin-table-message">
                  No stations assigned to this line.
                </p>
              ) : (
                lineStations.map((station, index) => (
                  <div
                    className="admin-line-station-item"
                    key={station.stationId}
                  >
                    <div className="admin-line-station-order">
                      {index + 1}
                    </div>

                    <div className="admin-line-station-info">
                      <strong>{station.stationName}</strong>
                      <span>{station.stationCode}</span>
                    </div>

                    <div className="admin-line-station-actions">
                      <button
                        className="admin-edit-button"
                        disabled={
                          selectedLine.status !== "ACTIVE" || index === 0
                        }
                        onClick={() => void handleMoveStation(index, -1)}
                      >
                        ↑
                      </button>

                      <button
                        className="admin-edit-button"
                        disabled={
                          selectedLine.status !== "ACTIVE" ||
                          index === lineStations.length - 1
                        }
                        onClick={() => void handleMoveStation(index, 1)}
                      >
                        ↓
                      </button>

                      <button
                        className="admin-edit-button"
                        disabled={selectedLine.status !== "ACTIVE"}
                        onClick={() => void handleRemoveStation(station)}
                      >
                        Remove
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>

            <div className="admin-modal-actions">
              <button
                className="admin-secondary-button"
                onClick={closeStationManager}
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
