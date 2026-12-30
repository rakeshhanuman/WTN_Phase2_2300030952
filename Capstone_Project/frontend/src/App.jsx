import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/Navbar';
import HomePage from './pages/HomePage';
import EventDetailPage from './pages/EventDetailPage';
import AuthPage from './pages/AuthPage';
import MyTicketsPage from './pages/MyTicketsPage';
import OrganizerPage from './pages/OrganizerPage';
import CheckInPage from './pages/CheckInPage';
import NotificationsPage from './pages/NotificationsPage';

function ProtectedRoute({ children, roles }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/auth" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar />
        <main className="container">
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/events/:id" element={<EventDetailPage />} />
            <Route path="/auth" element={<AuthPage />} />
            <Route path="/my-tickets" element={<ProtectedRoute><MyTicketsPage /></ProtectedRoute>} />
            <Route path="/organizer" element={<ProtectedRoute roles={['ORGANIZER', 'ADMIN']}><OrganizerPage /></ProtectedRoute>} />
            <Route path="/check-in" element={<ProtectedRoute roles={['STAFF', 'ORGANIZER', 'ADMIN']}><CheckInPage /></ProtectedRoute>} />
            <Route path="/notifications" element={<ProtectedRoute><NotificationsPage /></ProtectedRoute>} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
        <footer className="footer">
          EventPulse — Capstone Event Management &amp; Ticket Booking System • Spring Boot Microservices • JWT • MySQL • Apache Kafka • React
        </footer>
      </BrowserRouter>
    </AuthProvider>
  );
}
