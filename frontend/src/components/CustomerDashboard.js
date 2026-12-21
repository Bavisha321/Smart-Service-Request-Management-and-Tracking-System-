import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import NewRequestForm from './NewRequestForm';


const CustomerDashboard = () => {
  const [stats, setStats] = useState(null);
  const [requests, setRequests] = useState([]);
  const [newRequest, setNewRequest] = useState({
    title: '',
    description: '',
    category: 'PLUMBING',
    priority: 'MEDIUM',
  });
  const [feedback, setFeedback] = useState(null);
  const [feedbackForm, setFeedbackForm] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    fetchDashboardStats();
    fetchRequests();
  }, []);

  const fetchDashboardStats = async () => {
    try {
      const res = await api.get('/customer/dashboard');
      setStats(res.data);
    } catch (err) {
      console.error('Failed to load dashboard stats', err);
    }
  };

  const fetchRequests = async () => {
    try {
      const res = await api.get('/customer/requests');
      setRequests(res.data.content || res.data);
    } catch (err) {
      console.error('Failed to load requests', err);
    }
  };

  const handleSubmitRequest = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await api.post('/customer/requests', newRequest);
      setNewRequest({ title: '', description: '', category: 'PLUMBING', priority: 'MEDIUM' });
      fetchRequests();
      fetchDashboardStats();
    } catch (err) {
      console.error('Failed to submit request', err);
    } finally {
      setSubmitting(false);
    }
  };

  const fetchFeedback = async (requestId) => {
    try {
      const res = await api.get(`/customer/requests/${requestId}/feedback`);
      setFeedback(res.data);
    } catch (err) {
      setFeedback(null);
    }
  };

  const handleSubmitFeedback = async (e) => {
    e.preventDefault();
    if (!feedbackForm) return;
    try {
      await api.post(`/customer/requests/${feedbackForm.requestId}/feedback`, feedbackForm);
      fetchFeedback(feedbackForm.requestId);
      setFeedbackForm(null);
    } catch (err) {
      console.error('Failed to submit feedback', err);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div style={{ display: 'flex', height: '100vh', backgroundColor: '#f3f4f6' }}>
      {/* Sidebar */}
      <div style={{ width: '240px', backgroundColor: '#1e293b', color: 'white', padding: '1.5rem', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
        <div>
          <h2 style={{ fontSize: '1.25rem', marginBottom: '2rem', color: '#38bdf8' }}>Customer Portal</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <button onClick={() => {}} style={navBtnStyle(true)}>
              📊 Dashboard
            </button>
            <button onClick={() => {}} style={navBtnStyle(true)}>
              📝 New Request
            </button>
          </div>
        </div>
        <button onClick={handleLogout} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', background: '#ef4444', color: 'white', border: 'none', padding: '0.75rem', borderRadius: '4px', cursor: 'pointer', fontSize: '0.9rem' }}>
          Logout
        </button>
      </div>

      {/* Main Content */}
      <div style={{ flex: 1, padding: '2rem', overflowY: 'auto' }}>
        <header style={{ marginBottom: '2rem' }}>
          <h1 style={{ margin: 0, color: '#1e293b' }}>Welcome, {user?.fullName}</h1>
          <span style={{ background: '#e0f2fe', color: '#0369a1', padding: '0.25rem 0.75rem', borderRadius: '9999px', fontWeight: 'bold', fontSize: '0.875rem' }}>CUSTOMER</span>
        </header>

        {stats && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '1.5rem', marginBottom: '2rem' }}>
            <StatCard title="Total Requests" value={stats.totalRequests} icon="📋" color="#2563eb" />
            <StatCard title="Open Requests" value={stats.openRequests} icon="🕒" color="#d97706" />
            <StatCard title="Overdue Requests" value={stats.overdueRequests} icon="⚠️" color="#dc2626" />
          </div>
        )}

        {/* New Request Form */}
        <NewRequestForm />
        <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginBottom: '2rem' }}>
          <h3 style={{ marginTop: 0 }}>Submit New Request</h3>
          <form onSubmit={handleSubmitRequest} style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1rem' }}>
            <div style={{ gridColumn: 'span 2' }}>
              <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Title</label>
              <input
                type="text"
                value={newRequest.title}
                onChange={(e) => setNewRequest({ ...newRequest, title: e.target.value })}
                required
                style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
              />
            </div>
            <div style={{ gridColumn: 'span 2' }}>
              <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Description</label>
              <textarea
                value={newRequest.description}
                onChange={(e) => setNewRequest({ ...newRequest, description: e.target.value })}
                required
                rows={3}
                style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Category</label>
              <select
                value={newRequest.category}
                onChange={(e) => setNewRequest({ ...newRequest, category: e.target.value })}
                style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db' }}
              >
                <option value="PLUMBING">Plumbing</option>
                <option value="ELECTRICAL">Electrical</option>
                <option value="MAINTENANCE">Maintenance</option>
                <option value="GENERAL_SERVICE">General Service</option>
                <option value="TECHNICAL_SUPPORT">Technical Support</option>
              </select>
            </div>
            <div>
              <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Priority</label>
              <select
                value={newRequest.priority}
                onChange={(e) => setNewRequest({ ...newRequest, priority: e.target.value })}
                style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db' }}
              >
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="CRITICAL">Critical</option>
              </select>
            </div>
            <button type="submit" style={{ gridColumn: 'span 2', padding: '0.75rem', backgroundColor: '#2563eb', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '1rem', fontWeight: '600', disabled: submitting }}>
              {submitting ? 'Submitting...' : 'Submit Request'}
            </button>
          </form>
        </div>

        {/* My Requests */}
        <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
          <h3 style={{ marginTop: 0 }}>My Service Requests</h3>
          {requests.length === 0 ? (
            <p style={{ color: '#6b7280' }}>No requests yet. Submit one above!</p>
          ) : (
            <table style={{ width: '100%', marginTop: '1rem', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #e5e7eb', textAlign: 'left' }}>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Title</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Status</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Priority</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Created</th>
                </tr>
              </thead>
              <tbody>
                {requests.map(req => (
                  <tr key={req.id} style={{ borderBottom: '1px solid #e5e7eb' }}>
                    <td style={{ padding: '0.75rem' }}>{req.title}</td>
                    <td style={{ padding: '0.75rem' }}>{req.status}</td>
                    <td style={{ padding: '0.75rem' }}>{req.priority}</td>
                    <td style={{ padding: '0.75rem' }}>{req.createdAt ? new Date(req.createdAt).toLocaleDateString() : '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};

const StatCard = ({ title, value, icon, color }) => (
  <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
    <div>
      <p style={{ color: '#6b7280', margin: 0, fontSize: '0.875rem' }}>{title}</p>
      <h2 style={{ margin: '0.5rem 0 0 0', fontSize: '1.875rem', color: '#1e293b' }}>{value}</h2>
    </div>
    <div style={{ background: color + '15', padding: '0.75rem', borderRadius: '50%', color: color, fontSize: '1.5rem' }}>
      {icon}
    </div>
  </div>
);

const navBtnStyle = (isActive) => ({
  background: isActive ? '#334155' : 'transparent',
  color: 'white',
  border: 'none',
  padding: '0.75rem 1rem',
  textAlign: 'left',
  borderRadius: '4px',
  cursor: 'pointer',
  fontSize: '0.9rem',
  display: 'flex',
  alignItems: 'center',
  gap: '0.5rem',
  width: '100%',
  fontWeight: '500'
});

export default CustomerDashboard;