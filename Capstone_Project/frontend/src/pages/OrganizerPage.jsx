import React, { useEffect, useState } from 'react';
import { Plus, Download, Trash2, Edit3, BarChart3, Tags, FileSpreadsheet, X, CheckCircle2, AlertCircle } from 'lucide-react';
import api, { extractError } from '../api/client';
import { formatCurrency, formatDateTime, statusBadgeClass } from '../utils/format';

const emptyEventForm = {
  title: '',
  description: '',
  categoryId: '',
  venue: '',
  city: 'Hyderabad',
  startTime: '',
  endTime: '',
  ticketPrice: '499',
  capacity: '150',
  status: 'PUBLISHED',
  bannerUrl: '',
  tags: 'Conference,Tech,Students',
};

export default function OrganizerPage() {
  const [tab, setTab] = useState('dashboard');
  const [dashboard, setDashboard] = useState(null);
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedReport, setSelectedReport] = useState(null);
  const [showEventModal, setShowEventModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [eventForm, setEventForm] = useState(emptyEventForm);
  const [catForm, setCatForm] = useState({ name: '', description: '', accentColor: '#4f46e5' });
  const [health, setHealth] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadAll = async () => {
    setError('');
    try {
      const [evRes, catRes, dashRes, healthRes] = await Promise.all([
        api.get('/events/my'),
        api.get('/categories'),
        api.get('/organizer/dashboard'),
        api.get('/gateway/health').catch(() => ({ data: null })),
      ]);
      setEvents(evRes.data);
      setCategories(catRes.data);
      setDashboard(dashRes.data);
      setHealth(healthRes.data);
    } catch (err) {
      setError(extractError(err));
    }
  };

  useEffect(() => { loadAll(); }, []);

  const openCreate = () => {
    setEditingId(null);
    setEventForm({
      ...emptyEventForm,
      categoryId: categories[0]?.id || '',
    });
    setShowEventModal(true);
  };

  const openEdit = (ev) => {
    setEditingId(ev.id);
    setEventForm({
      title: ev.title,
      description: ev.description,
      categoryId: ev.category?.id || '',
      venue: ev.venue,
      city: ev.city,
      startTime: (ev.startTime || '').slice(0, 16),
      endTime: (ev.endTime || '').slice(0, 16),
      ticketPrice: String(ev.ticketPrice ?? 0),
      capacity: String(ev.capacity ?? 100),
      status: ev.status,
      bannerUrl: ev.bannerUrl || '',
      tags: ev.tags || '',
    });
    setShowEventModal(true);
  };

  const saveEvent = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = {
        ...eventForm,
        categoryId: Number(eventForm.categoryId),
        ticketPrice: Number(eventForm.ticketPrice),
        capacity: Number(eventForm.capacity),
      };
      if (editingId) {
        await api.put(`/events/${editingId}`, payload);
        setMsg('Event updated successfully.');
      } else {
        await api.post('/events', payload);
        setMsg('New event published! Kafka event.created dispatched.');
      }
      setShowEventModal(false);
      loadAll();
    } catch (err) {
      setError(extractError(err));
    }
  };

  const deleteEvent = async (id) => {
    if (!window.confirm('Delete this event permanently?')) return;
    try {
      await api.delete(`/events/${id}`);
      setMsg('Event deleted.');
      loadAll();
    } catch (err) {
      setError(extractError(err));
    }
  };

  const addCategory = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/categories', catForm);
      setCatForm({ name: '', description: '', accentColor: '#4f46e5' });
      setMsg('Category created.');
      loadAll();
    } catch (err) {
      setError(extractError(err));
    }
  };

  const viewReport = async (eventId) => {
    try {
      const { data } = await api.get(`/organizer/reports/events/${eventId}`);
      setSelectedReport(data);
    } catch (err) {
      setError(extractError(err));
    }
  };

  const exportCsv = async (eventId) => {
    try {
      const res = await api.get(`/organizer/reports/events/${eventId}/csv`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = `event-${eventId}-attendance-report.csv`;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setError(extractError(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Organizer Command Center</h1>
          <p className="page-subtitle">Manage conferences, categories, attendee reports, and live check-in analytics.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreate}><Plus size={16} /> Create Event</button>
      </div>

      {msg && <div className="alert alert-success"><CheckCircle2 size={16} /> {msg}</div>}
      {error && <div className="alert alert-error"><AlertCircle size={16} /> {error}</div>}

      <div className="tabs">
        <button className={`tab ${tab === 'dashboard' ? 'active' : ''}`} onClick={() => setTab('dashboard')}>
          <BarChart3 size={14} style={{ marginRight: 5 }} /> Reports &amp; KPIs
        </button>
        <button className={`tab ${tab === 'events' ? 'active' : ''}`} onClick={() => setTab('events')}>
          <FileSpreadsheet size={14} style={{ marginRight: 5 }} /> My Events ({events.length})
        </button>
        <button className={`tab ${tab === 'categories' ? 'active' : ''}`} onClick={() => setTab('categories')}>
          <Tags size={14} style={{ marginRight: 5 }} /> Categories ({categories.length})
        </button>
      </div>

      {tab === 'dashboard' && dashboard && (
        <div>
          <div className="grid-4" style={{ marginBottom: 20 }}>
            <div className="card kpi-card">
              <div className="kpi-label">Total Events</div>
              <div className="kpi-value">{dashboard.totalEvents}</div>
            </div>
            <div className="card kpi-card">
              <div className="kpi-label">Tickets Sold</div>
              <div className="kpi-value" style={{ color: 'var(--primary)' }}>{dashboard.totalTicketsSold}</div>
            </div>
            <div className="card kpi-card">
              <div className="kpi-label">Total Revenue</div>
              <div className="kpi-value" style={{ color: 'var(--success)' }}>{formatCurrency(dashboard.totalRevenue)}</div>
            </div>
            <div className="card kpi-card">
              <div className="kpi-label">Attendance Rate</div>
              <div className="kpi-value">{dashboard.overallAttendanceRate}%</div>
            </div>
          </div>

          <div className="card table-wrap" style={{ marginBottom: 20 }}>
            <table>
              <thead>
                <tr>
                  <th>Event</th>
                  <th>Category</th>
                  <th>Sold / Cap</th>
                  <th>Checked In</th>
                  <th>Fill %</th>
                  <th>Revenue</th>
                  <th>Report</th>
                </tr>
              </thead>
              <tbody>
                {dashboard.events.map((row) => (
                  <tr key={row.eventId}>
                    <td><strong>{row.title}</strong><div style={{ fontSize: '0.78rem', color: 'var(--ink-muted)' }}>{row.city}</div></td>
                    <td><span className="badge badge-primary">{row.categoryName}</span></td>
                    <td>{row.ticketsSold} / {row.capacity}</td>
                    <td>{row.checkedInCount} ({row.attendanceRatePercent}%)</td>
                    <td style={{ minWidth: 110 }}>
                      <div style={{ fontSize: '0.78rem', marginBottom: 3 }}>{row.fillRatePercent}%</div>
                      <div className="progress"><div style={{ width: `${Math.min(100, row.fillRatePercent)}%` }} /></div>
                    </td>
                    <td><strong>{formatCurrency(row.revenue)}</strong></td>
                    <td style={{ display: 'flex', gap: 6 }}>
                      <button className="btn btn-secondary btn-sm" onClick={() => viewReport(row.eventId)}>Roster</button>
                      <button className="btn btn-primary btn-sm" onClick={() => exportCsv(row.eventId)}><Download size={13} /> CSV</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {selectedReport && (
            <div className="card card-body" style={{ marginBottom: 20 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
                <div>
                  <h3 style={{ fontWeight: 800 }}>Attendee Roster — {selectedReport.title}</h3>
                  <p style={{ fontSize: '0.84rem', color: 'var(--ink-muted)' }}>
                    {selectedReport.ticketsSold} issued • {selectedReport.checkedInCount} checked in • Revenue: {formatCurrency(selectedReport.totalRevenue)}
                  </p>
                </div>
                <button className="btn btn-secondary btn-sm" onClick={() => setSelectedReport(null)}>Close</button>
              </div>
              {selectedReport.attendees.length === 0 ? (
                <p style={{ color: 'var(--ink-muted)', fontSize: '0.88rem' }}>No tickets issued for this event yet.</p>
              ) : (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Ticket Code</th>
                        <th>Attendee</th>
                        <th>Email</th>
                        <th>Status</th>
                        <th>Price</th>
                        <th>Checked In</th>
                      </tr>
                    </thead>
                    <tbody>
                      {selectedReport.attendees.map((a) => (
                        <tr key={a.ticketCode}>
                          <td style={{ fontFamily: 'monospace' }}>{a.ticketCode}</td>
                          <td>{a.attendeeName}</td>
                          <td>{a.attendeeEmail}</td>
                          <td><span className={`badge ${statusBadgeClass(a.status)}`}>{a.status}</span></td>
                          <td>{formatCurrency(a.pricePaid)}</td>
                          <td>{formatDateTime(a.checkedInAt)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {health?.services && (
            <div className="card card-body">
              <h3 style={{ fontWeight: 700, fontSize: '0.96rem', marginBottom: 12 }}>Microservices Health Status</h3>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                {Object.entries(health.services).map(([svc, state]) => (
                  <span key={svc} className={`badge ${state === 'UP' ? 'badge-success' : 'badge-danger'}`}>
                    ● {svc}: {state}
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>
      )}

      {tab === 'events' && (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>City</th>
                <th>Starts</th>
                <th>Price</th>
                <th>Seats</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {events.map((ev) => (
                <tr key={ev.id}>
                  <td><strong>{ev.title}</strong></td>
                  <td>{ev.city}</td>
                  <td>{formatDateTime(ev.startTime)}</td>
                  <td>{formatCurrency(ev.ticketPrice)}</td>
                  <td>{ev.seatsBooked} / {ev.capacity}</td>
                  <td><span className={`badge ${statusBadgeClass(ev.status)}`}>{ev.status}</span></td>
                  <td style={{ display: 'flex', gap: 6 }}>
                    <button className="btn btn-secondary btn-sm" onClick={() => openEdit(ev)}><Edit3 size={13} /> Edit</button>
                    <button className="btn btn-danger btn-sm" onClick={() => deleteEvent(ev.id)}><Trash2 size={13} /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'categories' && (
        <div className="grid-2">
          <div className="card card-body">
            <h3 style={{ fontWeight: 800, marginBottom: 14 }}>Create New Category</h3>
            <form onSubmit={addCategory}>
              <div className="field">
                <label>Category Name</label>
                <input className="input" value={catForm.name} onChange={(e) => setCatForm({ ...catForm, name: e.target.value })} required placeholder="Cybersecurity Summit" />
              </div>
              <div className="field">
                <label>Description</label>
                <input className="input" value={catForm.description} onChange={(e) => setCatForm({ ...catForm, description: e.target.value })} placeholder="Security, AppSec, and CTF events" />
              </div>
              <div className="field">
                <label>Accent Color</label>
                <input className="input" type="color" style={{ height: 42, padding: 4 }} value={catForm.accentColor} onChange={(e) => setCatForm({ ...catForm, accentColor: e.target.value })} />
              </div>
              <button className="btn btn-primary" type="submit"><Plus size={15} /> Add Category</button>
            </form>
          </div>
          <div className="card card-body">
            <h3 style={{ fontWeight: 800, marginBottom: 14 }}>Existing Categories</h3>
            <div style={{ display: 'grid', gap: 10 }}>
              {categories.map((c) => (
                <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: 12, border: '1px solid var(--border)', borderRadius: 10 }}>
                  <div>
                    <div style={{ fontWeight: 700, display: 'flex', alignItems: 'center', gap: 8 }}>
                      <span style={{ width: 10, height: 10, borderRadius: '50%', background: c.accentColor }} />
                      {c.name}
                    </div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--ink-muted)' }}>{c.description}</div>
                  </div>
                  <span className="badge badge-neutral">{c.slug}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {showEventModal && (
        <div className="modal-backdrop" onClick={() => setShowEventModal(false)}>
          <div className="modal" style={{ maxWidth: 620 }} onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <strong>{editingId ? 'Edit Event' : 'Create Technical Conference / Event'}</strong>
              <button className="btn btn-secondary btn-sm btn-icon" onClick={() => setShowEventModal(false)}><X size={16} /></button>
            </div>
            <div className="modal-body">
              <form onSubmit={saveEvent}>
                <div className="field">
                  <label>Event Title</label>
                  <input className="input" required value={eventForm.title} onChange={(e) => setEventForm({ ...eventForm, title: e.target.value })} />
                </div>
                <div className="field">
                  <label>Description</label>
                  <textarea className="textarea" rows={3} required value={eventForm.description} onChange={(e) => setEventForm({ ...eventForm, description: e.target.value })} />
                </div>
                <div className="grid-2" style={{ gap: 12 }}>
                  <div className="field">
                    <label>Category</label>
                    <select className="select" required value={eventForm.categoryId} onChange={(e) => setEventForm({ ...eventForm, categoryId: e.target.value })}>
                      {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                    </select>
                  </div>
                  <div className="field">
                    <label>Status</label>
                    <select className="select" value={eventForm.status} onChange={(e) => setEventForm({ ...eventForm, status: e.target.value })}>
                      <option value="PUBLISHED">PUBLISHED</option>
                      <option value="DRAFT">DRAFT</option>
                      <option value="CANCELLED">CANCELLED</option>
                    </select>
                  </div>
                  <div className="field">
                    <label>Venue</label>
                    <input className="input" required value={eventForm.venue} onChange={(e) => setEventForm({ ...eventForm, venue: e.target.value })} />
                  </div>
                  <div className="field">
                    <label>City</label>
                    <input className="input" required value={eventForm.city} onChange={(e) => setEventForm({ ...eventForm, city: e.target.value })} />
                  </div>
                  <div className="field">
                    <label>Start Date &amp; Time</label>
                    <input className="input" type="datetime-local" required value={eventForm.startTime} onChange={(e) => setEventForm({ ...eventForm, startTime: e.target.value })} />
                  </div>
                  <div className="field">
                    <label>End Date &amp; Time</label>
                    <input className="input" type="datetime-local" required value={eventForm.endTime} onChange={(e) => setEventForm({ ...eventForm, endTime: e.target.value })} />
                  </div>
                  <div className="field">
                    <label>Ticket Price (INR, 0 for Free)</label>
                    <input className="input" type="number" min="0" step="1" required value={eventForm.ticketPrice} onChange={(e) => setEventForm({ ...eventForm, ticketPrice: e.target.value })} />
                  </div>
                  <div className="field">
                    <label>Capacity</label>
                    <input className="input" type="number" min="1" required value={eventForm.capacity} onChange={(e) => setEventForm({ ...eventForm, capacity: e.target.value })} />
                  </div>
                </div>
                <div className="field">
                  <label>Banner Image URL (optional)</label>
                  <input className="input" value={eventForm.bannerUrl} onChange={(e) => setEventForm({ ...eventForm, bannerUrl: e.target.value })} placeholder="https://..." />
                </div>
                <div className="field">
                  <label>Tags (comma separated)</label>
                  <input className="input" value={eventForm.tags} onChange={(e) => setEventForm({ ...eventForm, tags: e.target.value })} />
                </div>
                <button className="btn btn-primary" style={{ width: '100%' }} type="submit">
                  {editingId ? 'Save Changes' : 'Publish Event'}
                </button>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
