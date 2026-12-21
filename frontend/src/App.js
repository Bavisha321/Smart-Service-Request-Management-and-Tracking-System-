import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Home from './components/Home';
import Login from './components/Login';
import AdminDashboard from './components/AdminDashboard';
import CustomerDashboard from './components/CustomerDashboard';
import WorkerDashboard from './components/WorkerDashboard';
import ProfilePage from './components/ProfilePage';

const PrivateRoute = ({ children, allowedRoles }) => {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" />;
  if (allowedRoles && !allowedRoles.includes(user.role)) return <Navigate to="/" />;
  return children;
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/" element={<Home />} />

          {/* Login Page */}
          <Route path="/login" element={<Login />} />

          {/* Admin Routes */}
          <Route path="/admin" element={
            <PrivateRoute allowedRoles={['ADMIN']}>
              <AdminDashboard />
            </PrivateRoute>
          } />
          <Route path="/admin/dashboard" element={
            <PrivateRoute allowedRoles={['ADMIN']}>
              <AdminDashboard />
            </PrivateRoute>
          } />

          {/* Customer Routes */}
          <Route path="/customer" element={
            <PrivateRoute allowedRoles={['CUSTOMER']}>
              <CustomerDashboard />
            </PrivateRoute>
          } />
          <Route path="/customer/dashboard" element={
            <PrivateRoute allowedRoles={['CUSTOMER']}>
              <CustomerDashboard />
            </PrivateRoute>
          } />

          {/* Worker Routes */}
          <Route path="/worker" element={
            <PrivateRoute allowedRoles={['WORKER']}>
              <WorkerDashboard />
            </PrivateRoute>
          } />
          <Route path="/worker/dashboard" element={
            <PrivateRoute allowedRoles={['WORKER']}>
              <WorkerDashboard />
            </PrivateRoute>
          } />

          {/* Profile Route (all roles) */}
          <Route path="/profile" element={
            <PrivateRoute>
              <ProfilePage />
            </PrivateRoute>
          } />

          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;