import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [requests, setRequests] = useState([]);
  const [activeTab, setActiveTab] = useState('dashboard');
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    fetchDashboardStats();
    fetchUsers();
    fetchRequests();
  }, []);

  const fetchDashboardStats = async () => {
    try {
      const res = await api.get('/admin/dashboard');
      setStats(res.data);
    } catch (err) {
      console.error('Failed to load dashboard stats', err);
    }
  };

  const fetchUsers = async () => {
    try {
      const res = await api.get('/admin/users');
      setUsers(res.data.content || res.data);
    } catch (err) {
      console.error('Failed to load users', err);
    }
  };

  const fetchRequests = async () => {
    try {
      const res = await api.get('/admin/requests');
      setRequests(res.data.content || res.data);
    } catch (err) {
      console.error('Failed to load requests', err);
    }
  };

  const handleToggleUserStatus = async (userId, currentActive) => {
    try {
      await api.patch(`/admin/users/${userId}/status`, { active: !currentActive });
      fetchUsers();
    } catch (err) {
      console.error('Failed to toggle user status', err);
    }
  };

  const handleAssignRequest = async (requestId, workerId) => {
    try {
      await api.post(`/admin/requests/${requestId}/assign`, { workerId });
      fetchRequests();
    } catch (err) {
      console.error('Failed to assign request', err);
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
          <h2 style={{ fontSize: '1.25rem', marginBottom: '2rem', color: '#38bdf8' }}>Admin Portal</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <button onClick={() => setActiveTab('dashboard')} style={navBtnStyle(activeTab === 'dashboard')}>
              📊 Dashboard
            </button>
            <button onClick={() => setActiveTab('requests')} style={navBtnStyle(activeTab === 'requests')}>
              📋 All Requests
            </button>
            <button onClick={() => setActiveTab('users')} style={navBtnStyle(activeTab === 'users')}>
              👥 Manage Users
            </button>
          </div>
        </div>
        <button onClick={handleLogout} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', background: '#ef4444', color: 'white', border: 'none', padding: '0.75rem', borderRadius: '4px', cursor: 'pointer', fontSize: '0.9rem' }}>
          Logout
        </button>
      </div>

      {/* Main Content */}
      <div style={{ flex: 1, padding: '2rem', overflowY: 'auto' }}>
        <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
          <div>
            <h1 style={{ margin: 0, color: '#1e293b' }}>Welcome, {user?.fullName}</h1>
            <span style={{ background: '#e0f2fe', color: '#0369a1', padding: '0.25rem 0.75rem', borderRadius: '9999px', fontWeight: 'bold', fontSize: '0.875rem' }}>ADMIN</span>
          </div>
        </header>

        {activeTab === 'dashboard' && stats && (
          <div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '1.5rem', marginBottom: '2rem' }}>
              <StatCard title="Total Requests" value={stats.totalRequests} icon="📋" color="#2563eb" />
              <StatCard title="Awaiting Assignment" value={stats.awaitingAssignment} icon="🕒" color="#d97706" />
              <StatCard title="Overdue Requests" value={stats.overdueRequests} icon="⚠️" color="#dc2626" />
              <StatCard title="Average Rating" value={stats.averageRating || 'N/A'} icon="⭐" color="#16a34a" />
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1.5rem' }}>
              <StatCard title="Requests by Status" icon="📊" color="#4f46e5">
                <pre style={{ fontSize: '0.875rem', color: '#4b5563', margin: '0.5rem 0 0 0' }}>
{JSON.stringify(stats.requestsByStatus || {}, null, 2)}
                </pre>
              </StatCard>
              <StatCard title="Users by Role" icon="👥" color="#7c3aed">
                <pre style={{ fontSize: '0.875rem', color: '#4b5563', margin: '0.5rem 0 0 0' }}>
{JSON.stringify(stats.usersByRole || {}, null, 2)}
                </pre>
              </StatCard>
              <StatCard title="Feedback" icon="💬" color="#059669">
                <pre style={{ fontSize: '0.875rem', color: '#4b5563', margin: '0.5rem 0 0 0' }}>
Total: {stats.feedbackCount || 0}
Avg Rating: {stats.averageRating || 'N/A'}
                </pre>
              </StatCard>
            </div>
          </div>
        )}

        {activeTab === 'requests' && (
          <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
            <h3 style={{ marginTop: 0 }}>All Service Requests</h3>
            <table style={{ width: '100%', marginTop: '1rem', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #e5e7eb', textAlign: 'left' }}>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>ID</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Title</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Category</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Priority</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Status</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Customer</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Assigned To</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {requests.length === 0 && (
                  <tr>
                    <td colSpan={8} style={{ padding: '2rem', textAlign: 'center', color: '#6b7280' }}>No requests found</td>
                  </tr>
                )}
                {requests.map(req => (
                  <tr key={req.id} style={{ borderBottom: '1px solid #e5e7eb' }}>
                    <td style={{ padding: '0.75rem' }}>#{req.id}</td>
                    <td style={{ padding: '0.75rem' }}>{req.title}</td>
                    <td style={{ padding: '0.75rem' }}>{req.category}</td>
                    <td style={{ padding: '0.75rem' }}>{req.priority}</td>
                    <td style={{ padding: '0.75rem' }}>{req.status}</td>
                    <td style={{ padding: '0.75rem' }}>{req.customerName || 'N/A'}</td>
                    <td style={{ padding: '0.75rem' }}>{req.assignedToName || 'Unassigned'}</td>
                    <td style={{ padding: '0.75rem' }}>
                      {req.status === 'PENDING' && (
                        <select onChange={(e) => handleAssignRequest(req.id, e.target.value)} style={{ padding: '0.4rem', borderRadius: '4px' }}>
                          <option value="">Assign to worker</option>
                          {users.filter(u => u.role === 'WORKER').map(w => (
                            <option key={w.id} value={w.id}>{w.fullName}</option>
                          ))}
                        </select>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {activeTab === 'users' && (
          <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
            <h3 style={{ marginTop: 0 }}>System Users</h3>
            <table style={{ width: '100%', marginTop: '1rem', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #e5e7eb', textAlign: 'left' }}>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Name</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Email</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Role</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Status</th>
                  <th style={{ padding: '0.75rem', color: '#4b5563' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {users.map(u => (
                  <tr key={u.id} style={{ borderBottom: '1px solid #e5e7eb' }}>
                    <td style={{ padding: '0.75rem' }}>{u.fullName}</td>
                    <td style={{ padding: '0.75rem' }}>{u.email}</td>
                    <td style={{ padding: '0.75rem' }}>{u.role}</td>
                    <td style={{ padding: '0.75rem' }}>{u.active ? 'Active' : 'Inactive'}</td>
                    <td style={{ padding: '0.75rem' }}>
                      <button onClick={() => handleToggleUserStatus(u.id, u.active)} style={{ padding: '0.4rem 0.8rem', borderRadius: '4px', border: 'none', cursor: 'pointer', background: u.active ? '#dc2626' : '#16a34a', color: 'white' }}>
                        {u.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

const StatCard = ({ title, value, icon, color, children }) => (
  <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
    <div>
      <p style={{ color: '#6b7280', margin: 0, fontSize: '0.875rem' }}>{title}</p>
      <h2 style={{ margin: '0.5rem 0 0 0', fontSize: '1.875rem', color: '#1e293b' }}>{value}</h2>
    </div>
    <div style={{ background: color + '15', padding: '0.75rem', borderRadius: '50%', color: color, fontSize: '1.5rem' }}>
      {icon}
    </div>
    {children && <div style={{ marginLeft: '1rem' }}>{children}</div>}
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

export default AdminDashboard;