import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const WorkerDashboard = () => {
  const [stats, setStats] = useState(null);
  const [requests, setRequests] = useState([]);
  const { user, logout } = useAuth();

  useEffect(() => {
    fetchDashboardStats();
    fetchRequests();
  }, []);

  const fetchDashboardStats = async () => {
    try {
      const res = await api.get('/worker/dashboard');
      setStats(res.data);
    } catch (err) {
      console.error('Failed to load dashboard stats', err);
    }
  };

  const fetchRequests = async () => {
    try {
      const res = await api.get('/worker/requests');
      setRequests(res.data.content || res.data);
    } catch (err) {
      console.error('Failed to load requests', err);
    }
  };

  const handleAccept = async (requestId) => {
    try {
      await api.post(`/worker/requests/${requestId}/accept`);
      fetchRequests();
      fetchDashboardStats();
    } catch (err) {
      console.error('Failed to accept request', err);
    }
  };

  const handleResolve = async (requestId) => {
    const notes = prompt('Enter resolution notes:');
    if (!notes) return;
    try {
      await api.post(`/worker/requests/${requestId}/resolve`, { resolutionNotes: notes });
      fetchRequests();
      fetchDashboardStats();
    } catch (err) {
      console.error('Failed to resolve request', err);
    }
  };

  const handleLogout = () => {
    logout();
    window.location.href = '/login';
  };

  return (
    <div style={{ display: 'flex', height: '100vh', backgroundColor: '#f3f4f6' }}>
      {/* Sidebar */}
      <div style={{ width: '240px', backgroundColor: '#1e293b', color: 'white', padding: '1.5rem', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
        <div>
          <h2 style={{ fontSize: '1.25rem', marginBottom: '2rem', color: '#38bdf8' }}>Worker Portal</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <button onClick={() => {}} style={navBtnStyle(true)}>
              📊 Dashboard
            </button>
            <button onClick={() => {}} style={navBtnStyle(true)}>
              🛠️ My Tasks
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
          <span style={{ background: '#e0f2fe', color: '#0369a1', padding: '0.25rem 0.75rem', borderRadius: '9999px', fontWeight: 'bold', fontSize: '0.875rem' }}>WORKER</span>
        </header>

        {stats && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '1.5rem', marginBottom: '2rem' }}>
            <StatCard title="Total Assigned" value={stats.totalAssigned} icon="📋" color="#2563eb" />
            <StatCard title="Active Requests" value={stats.activeRequests} icon="🕒" color="#d97706" />
            <StatCard title="Completed" value={stats.completedRequests} icon="✅" color="#16a34a" />
            <StatCard title="Overdue" value={stats.overdueRequests} icon="⚠️" color="#dc2626" />
          </div>
        )}

        <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
          <h3 style={{ marginTop: 0 }}>My Assigned Requests</h3>
          {requests.length === 0 ? (
            <p style={{ color: '#6b7280' }}>No tasks assigned yet.</p>
          ) : (
            <table style={{ width: '100%', marginTop: '1rem', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #e5e7eb', textAlign: 'left' }}>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Title</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Customer</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Status</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Priority</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {requests.map(req => (
                  <tr key={req.id} style={{ borderBottom: '1px solid #e5e7eb' }}>
                    <td style={{ padding: '0.75rem' }}>{req.title}</td>
                    <td style={{ padding: '0.75rem' }}>{req.customerName || 'N/A'}</td>
                    <td style={{ padding: '0.75rem' }}>{req.status}</td>
                    <td style={{ padding: '0.75rem' }}>{req.priority}</td>
                    <td style={{ padding: '0.75rem' }}>
                      {req.status === 'ASSIGNED' && (
                        <button onClick={() => handleAccept(req.id)} style={{ padding: '0.4rem 0.8rem', borderRadius: '4px', border: 'none', cursor: 'pointer', background: '#2563eb', color: 'white', fontSize: '0.85rem' }}>
                          Accept
                        </button>
                      )}
                      {req.status === 'IN_PROGRESS' && (
                        <button onClick={() => handleResolve(req.id)} style={{ padding: '0.4rem 0.8rem', borderRadius: '4px', border: 'none', cursor: 'pointer', background: '#16a34a', color: 'white', fontSize: '0.85rem' }}>
                          Resolve
                        </button>
                      )}
                    </td>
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

export default WorkerDashboard;