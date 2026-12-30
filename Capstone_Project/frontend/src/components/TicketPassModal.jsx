import React from 'react';
import { X, Download, Printer, MapPin, Calendar, User, CheckCircle2 } from 'lucide-react';
import { formatDateTime, formatCurrency, statusBadgeClass } from '../utils/format';

export default function TicketPassModal({ ticket, onClose }) {
  if (!ticket) return null;

  const handleDownload = () => {
    if (!ticket.qrCodeBase64) return;
    const link = document.createElement('a');
    link.href = ticket.qrCodeBase64;
    link.download = `${ticket.ticketCode}.png`;
    link.click();
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 440 }}>
        <div className="modal-header no-print">
          <div style={{ fontWeight: 700 }}>QR Entry Pass</div>
          <button className="btn btn-secondary btn-sm btn-icon" onClick={onClose}><X size={16} /></button>
        </div>
        <div className="modal-body">
          <div className="qr-pass">
            <span className={`badge ${statusBadgeClass(ticket.status)}`}>
              {ticket.status === 'CHECKED_IN' && <CheckCircle2 size={12} />}
              {ticket.status}
            </span>
            <h2 style={{ fontSize: '1.2rem', fontWeight: 800, marginTop: 10 }}>{ticket.eventTitle}</h2>
            <p style={{ fontSize: '0.82rem', color: 'var(--ink-muted)', marginTop: 4 }}>
              Booking Ref: <strong>{ticket.bookingReference}</strong>
            </p>

            {ticket.qrCodeBase64 && <img src={ticket.qrCodeBase64} alt={`QR Pass ${ticket.ticketCode}`} />}

            <div style={{
              fontFamily: 'monospace',
              fontSize: '0.96rem',
              fontWeight: 700,
              letterSpacing: '0.06em',
              background: 'var(--surface-alt)',
              padding: '8px 12px',
              borderRadius: 8,
              display: 'inline-block',
              marginBottom: 14,
            }}>
              {ticket.ticketCode}
            </div>

            <div style={{ textAlign: 'left', fontSize: '0.85rem', display: 'grid', gap: 8, borderTop: '1px solid var(--border)', paddingTop: 14 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}><User size={15} color="#4f46e5" /> <strong>{ticket.attendeeName}</strong> ({ticket.attendeeEmail})</div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}><Calendar size={15} color="#4f46e5" /> {formatDateTime(ticket.eventStartTime)}</div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}><MapPin size={15} color="#4f46e5" /> {ticket.venue}, {ticket.city}</div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 4 }}>
                <span style={{ color: 'var(--ink-muted)' }}>Pass Value</span>
                <strong>{formatCurrency(ticket.pricePaid)}</strong>
              </div>
              {ticket.checkedInAt && (
                <div style={{ color: 'var(--success)', fontSize: '0.8rem', fontWeight: 600 }}>
                  Checked in at {formatDateTime(ticket.checkedInAt)}
                </div>
              )}
            </div>
          </div>

          <div className="no-print" style={{ display: 'flex', gap: 10, marginTop: 16 }}>
            <button className="btn btn-primary" style={{ flex: 1 }} onClick={handleDownload}>
              <Download size={16} /> Download QR
            </button>
            <button className="btn btn-secondary" style={{ flex: 1 }} onClick={() => window.print()}>
              <Printer size={16} /> Print Pass
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
