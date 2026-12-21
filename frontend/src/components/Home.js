import React from 'react';
import { Link } from 'react-router-dom';

const Home = () => {
  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#f3f4f6', fontFamily: "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif" }}>
      {/* Header */}
      <header style={{ backgroundColor: '#1e293b', color: 'white', padding: '1.5rem 2rem' }}>
        <div style={{ maxWidth: '1200px', margin: '0 auto' }}>
          <h1 style={{ margin: 0, fontSize: '2rem', fontWeight: 'bold' }}>Service Request System</h1>
          <p style={{ margin: '0.5rem 0 0 0', color: '#94a3b8' }}>Smart Service Request Management Platform</p>
        </div>
      </header>

      {/* Main Content */}
      <div style={{ maxWidth: '1000px', margin: '3rem auto', padding: '0 1rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '4rem' }}>
          <h2 style={{ color: '#1e293b', fontSize: '2rem', marginBottom: '1rem' }}>Choose Your Role</h2>
          <p style={{ color: '#6b7280', fontSize: '1.1rem' }}>Select how you want to access the system</p>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '2rem', justifyItems: 'center' }}>
          {/* Admin Card */}
          <div style={{ 
            background: 'white', 
            padding: '3rem 2rem', 
            borderRadius: '12px', 
            boxShadow: '0 10px 25px rgba(0,0,0,0.1)',
            border: '2px solid #2563eb',
            width: '280px',
            textAlign: 'center',
            transition: 'transform 0.2s'
          }}>
            <div style={{ fontSize: '3rem', marginBottom: '1.5rem' }}>👨‍💼</div>
            <h3 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>Administrator</h3>
            <p style={{ color: '#6b7280', marginBottom: '2rem', fontSize: '0.9rem' }}>
              Manage users, assign requests, view all dashboards, and monitor system performance.
            </p>
            <Link to="/login?role=ADMIN" style={{
              backgroundColor: '#2563eb',
              color: 'white',
              padding: '0.75rem 1.5rem',
              borderRadius: '6px',
              textDecoration: 'none',
              fontWeight: '600',
              fontSize: '1rem',
              display: 'inline-block',
              transition: 'background-color 0.2s'
            }}>
              Login as Admin
            </Link>
          </div>

          {/* Customer Card */}
          <div style={{ 
            background: 'white', 
            padding: '3rem 2rem', 
            borderRadius: '12px', 
            boxShadow: '0 10px 25px rgba(0,0,0,0.1)',
            border: '2px solid #16a34a',
            width: '280px',
            textAlign: 'center',
            transition: 'transform 0.2s'
          }}>
            <div style={{ fontSize: '3rem', marginBottom: '1.5rem' }}>👤</div>
            <h3 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>Customer</h3>
            <p style={{ color: '#6b7280', marginBottom: '2rem', fontSize: '0.9rem' }}>
              Submit service requests, track their status, view your request history, and provide feedback.
            </p>
            <Link to="/login?role=CUSTOMER" style={{
              backgroundColor: '#16a34a',
              color: 'white',
              padding: '0.75rem 1.5rem',
              borderRadius: '6px',
              textDecoration: 'none',
              fontWeight: '600',
              fontSize: '1rem',
              display: 'inline-block',
              transition: 'background-color 0.2s'
            }}>
              Login as Customer
            </Link>
          </div>

          {/* Worker Card */}
          <div style={{ 
            background: 'white', 
            padding: '3rem 2rem', 
            borderRadius: '12px', 
            boxShadow: '0 10px 25px rgba(0,0,0,0.1)',
            border: '2px solid #d97706',
            width: '280px',
            textAlign: 'center',
            transition: 'transform 0.2s'
          }}>
            <div style={{ fontSize: '3rem', marginBottom: '1.5rem' }}>🛠️</div>
            <h3 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>Worker</h3>
            <p style={{ color: '#6b7280', marginBottom: '2rem', fontSize: '0.9rem' }}>
              View assigned tasks, accept requests, mark work as in progress, and resolve completed tasks.
            </p>
            <Link to="/login?role=WORKER" style={{
              backgroundColor: '#d97706',
              color: 'white',
              padding: '0.75rem 1.5rem',
              borderRadius: '6px',
              textDecoration: 'none',
              fontWeight: '600',
              fontSize: '1rem',
              display: 'inline-block',
              transition: 'background-color 0.2s'
            }}>
              Login as Worker
            </Link>
          </div>
        </div>

        {/* Features Section */}
        <div style={{ marginTop: '5rem', textAlign: 'center' }}>
          <h2 style={{ color: '#1e293b', marginBottom: '2rem' }}>Key Features</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1.5rem', maxWidth: '900px', margin: '0 auto' }}>
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}>
              <div style={{ fontSize: '2rem', marginBottom: '1rem' }}>📋</div>
              <h4 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>Request Management</h4>
              <p style={{ color: '#6b7280', fontSize: '0.9rem', margin: 0 }}>Create, track, and manage service requests end-to-end.</p>
            </div>
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}>
              <div style={{ fontSize: '2rem', marginBottom: '1rem' }}>👥</div>
              <h4 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>User Management</h4>
              <p style={{ color: '#6b7280', fontSize: '0.9rem', margin: 0 }}>Admins can manage users, roles, and account status.</p>
            </div>
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}>
              <div style={{ fontSize: '2rem', marginBottom: '1rem' }}>📊</div>
              <h4 style={{ color: '#1e293b', marginBottom: '0.5rem' }}>Dashboards</h4>
              <p style={{ color: '#6b7280', fontSize: '0.9rem', margin: 0 }}>Role-specific dashboards with real-time statistics.</p>
            </div>
          </div>
        </div>
      </div>

      {/* Footer */}
      <footer style={{ backgroundColor: '#1e293b', color: 'white', padding: '2rem', textAlign: 'center', marginTop: '4rem' }}>
        <p style={{ margin: 0, color: '#94a3b8' }}>Service Request System &copy; 2024. All rights reserved.</p>
      </footer>
    </div>
  );
};

export default Home;