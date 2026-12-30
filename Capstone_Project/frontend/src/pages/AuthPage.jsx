import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { Sparkles, AlertCircle, LogIn, UserPlus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { extractError } from '../api/client';

export default function AuthPage() {
  const [mode, setMode] = useState('login');
  const [email, setEmail] = useState('student@eventpulse.io');
  const [password, setPassword] = useState('Student@123');
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [organization, setOrganization] = useState('');
  const [role, setRole] = useState('STUDENT');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const { login, register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = location.state?.from;

  const fillDemo = (demoEmail, demoPass) => {
    setMode('login');
    setEmail(demoEmail);
    setPassword(demoPass);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = mode === 'login'
        ? await login(email, password)
        : await register({ fullName, email, password, phone, organization, role });

      if (redirectTo) navigate(redirectTo);
      else if (user.role === 'ORGANIZER' || user.role === 'ADMIN') navigate('/organizer');
      else if (user.role === 'STAFF') navigate('/check-in');
      else navigate('/');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 480, margin: '44px auto' }}>
      <div className="card">
        <div className="card-body" style={{ padding: 28 }}>
          <div style={{ textAlign: 'center', marginBottom: 20 }}>
            <span className="brand-badge" style={{ margin: '0 auto 10px' }}><Sparkles size={19} /></span>
            <h1 style={{ fontSize: '1.5rem', fontWeight: 800 }}>
              {mode === 'login' ? 'Welcome back to EventPulse' : 'Create your account'}
            </h1>
            <p style={{ fontSize: '0.88rem', color: 'var(--ink-muted)' }}>
              JWT-secured access powered by AuthService &amp; Spring Security
            </p>
          </div>

          <div className="tabs" style={{ justifyContent: 'center' }}>
            <button className={`tab ${mode === 'login' ? 'active' : ''}`} onClick={() => setMode('login')}>
              <LogIn size={14} style={{ marginRight: 5 }} /> Sign In
            </button>
            <button className={`tab ${mode === 'register' ? 'active' : ''}`} onClick={() => setMode('register')}>
              <UserPlus size={14} style={{ marginRight: 5 }} /> Register
            </button>
          </div>

          {error && <div className="alert alert-error"><AlertCircle size={16} /> {error}</div>}

          <form onSubmit={handleSubmit}>
            {mode === 'register' && (
              <>
                <div className="field">
                  <label>Full Name</label>
                  <input className="input" value={fullName} onChange={(e) => setFullName(e.target.value)} required placeholder="Aarav Patel" />
                </div>
                <div className="grid-2" style={{ gap: 12 }}>
                  <div className="field">
                    <label>Role</label>
                    <select className="select" value={role} onChange={(e) => setRole(e.target.value)}>
                      <option value="STUDENT">Student / Attendee</option>
                      <option value="ORGANIZER">Event Organizer</option>
                      <option value="STAFF">Check-In Staff</option>
                    </select>
                  </div>
                  <div className="field">
                    <label>Phone</label>
                    <input className="input" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="+91-98..." />
                  </div>
                </div>
                <div className="field">
                  <label>College / Organization</label>
                  <input className="input" value={organization} onChange={(e) => setOrganization(e.target.value)} placeholder="VIT Computer Science" />
                </div>
              </>
            )}

            <div className="field">
              <label>Email Address</label>
              <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <div className="field">
              <label>Password</label>
              <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} />
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: 6 }} disabled={loading}>
              {loading ? 'Authenticating...' : mode === 'login' ? 'Sign In' : 'Create Account'}
            </button>
          </form>

          <div style={{ marginTop: 22, paddingTop: 16, borderTop: '1px solid var(--border)' }}>
            <div style={{ fontSize: '0.76rem', fontWeight: 700, color: 'var(--ink-muted)', textTransform: 'uppercase', marginBottom: 8, textAlign: 'center' }}>
              Quick Demo Accounts
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 8 }}>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('student@eventpulse.io', 'Student@123')}>Student</button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('organizer@eventpulse.io', 'Organizer@123')}>Organizer</button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('staff@eventpulse.io', 'Staff@123')}>Gate Staff</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
