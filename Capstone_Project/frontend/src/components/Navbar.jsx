import React from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import { CalendarDays, Ticket, LayoutDashboard, QrCode, Bell, LogOut, Sparkles } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, isOrganizer, isStaff } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand">
          <span className="brand-badge"><Sparkles size={19} /></span>
          <span>EventPulse</span>
        </Link>

        <nav className="nav-links">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <CalendarDays size={16} /> Events
          </NavLink>
          {user && (
            <NavLink to="/my-tickets" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Ticket size={16} /> My Tickets
            </NavLink>
          )}
          {isOrganizer && (
            <NavLink to="/organizer" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <LayoutDashboard size={16} /> Organizer
            </NavLink>
          )}
          {isStaff && (
            <NavLink to="/check-in" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <QrCode size={16} /> Check-In
            </NavLink>
          )}
          {user && (
            <NavLink to="/notifications" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Bell size={16} /> Alerts
            </NavLink>
          )}
        </nav>

        <div className="nav-actions">
          {user ? (
            <>
              <div className="user-chip">
                <span className="user-avatar">{user.fullName?.charAt(0)?.toUpperCase() || 'U'}</span>
                <div>
                  <div style={{ fontWeight: 700, lineHeight: 1.1 }}>{user.fullName?.split(' ')[0]}</div>
                  <div style={{ fontSize: '0.68rem', color: 'var(--ink-muted)' }}>{user.role}</div>
                </div>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={handleLogout} title="Sign out">
                <LogOut size={15} /> Logout
              </button>
            </>
          ) : (
            <Link to="/auth" className="btn btn-primary btn-sm">Sign In / Register</Link>
          )}
        </div>
      </div>
    </header>
  );
}
