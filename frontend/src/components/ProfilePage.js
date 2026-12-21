import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const ProfilePage = () => {
  const [profile, setProfile] = useState(null);
  const [updateForm, setUpdateForm] = useState({ fullName: '', phone: '' });
  const [passwordForm, setPasswordForm] = useState({ currentPassword: '', newPassword: '' });
  const [message, setMessage] = useState({ text: '', type: 'success' });
  const { user, logout } = useAuth();

  const fetchProfile = async () => {
    try {
      const res = await api.get('/users/me');
      setProfile(res.data);
      setUpdateForm({ fullName: res.data.fullName || '', phone: res.data.phone || '' });
    } catch (err) {
      console.error('Failed to load profile', err);
    }
  };

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    try {
      await api.put('/users/me', updateForm);
      setMessage({ text: 'Profile updated successfully!', type: 'success' });
      fetchProfile();
    } catch (err) {
      setMessage({ text: 'Failed to update profile', type: 'error' });
    }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault();
    try {
      await api.post('/users/me/password', passwordForm);
      setMessage({ text: 'Password changed successfully! Please log in again.', type: 'success' });
      setPasswordForm({ currentPassword: '', newPassword: '' });
      localStorage.removeItem('user');
      window.location.href = '/login';
    } catch (err) {
      setMessage({ text: err.response?.data?.message || 'Failed to change password', type: 'error' });
    }
  };

  const handleLogout = () => {
    logout();
    window.location.href = '/login';
  };

  return (
    <div style={{ maxWidth: '600px', margin: '2rem auto', padding: '0 1rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <h1 style={{ margin: 0, color: '#1e293b' }}>Profile Settings</h1>
        <button onClick={handleLogout} style={{ background: '#ef4444', color: 'white', border: 'none', padding: '0.5rem 1rem', borderRadius: '4px', cursor: 'pointer' }}>
          Logout
        </button>
      </div>

      {message.text && (
        <div style={{ padding: '1rem', borderRadius: '4px', marginBottom: '1.5rem', background: message.type === 'success' ? '#dcfce7' : '#fee2e2', color: message.type === 'success' ? '#166534' : '#991b1b' }}>
          {message.text}
        </div>
      )}

      <div style={{ background: 'white', padding: '2rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
        <h2 style={{ marginTop: 0, color: '#1e293b' }}>Profile Information</h2>
        {profile && (
          <div style={{ marginBottom: '2rem' }}>
            <p><strong>Name:</strong> {profile.fullName}</p>
            <p><strong>Email:</strong> {profile.email}</p>
            <p><strong>Role:</strong> {profile.role}</p>
            <p><strong>Phone:</strong> {profile.phone || 'Not set'}</p>
            <p><strong>Status:</strong> {profile.active ? 'Active' : 'Inactive'}</p>
          </div>
        )}
      </div>

      <div style={{ background: 'white', padding: '2rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginTop: '1rem' }}>
        <h2 style={{ marginTop: 0, color: '#1e293b' }}>Update Profile</h2>
        <form onSubmit={handleUpdateProfile} style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '1rem' }}>
          <label style={{ color: '#374151' }}>Full Name</label>
          <input
            type="text"
            value={updateForm.fullName}
            onChange={(e) => setUpdateForm({ ...updateForm, fullName: e.target.value })}
            style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
          />
          <label style={{ color: '#374151' }}>Phone Number</label>
          <input
            type="text"
            value={updateForm.phone}
            onChange={(e) => setUpdateForm({ ...updateForm, phone: e.target.value })}
            style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
          />
          <button type="submit" style={{ padding: '0.75rem', backgroundColor: '#2563eb', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: '600' }}>
            Update Profile
          </button>
        </form>
      </div>

      <div style={{ background: 'white', padding: '2rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginTop: '1rem' }}>
        <h2 style={{ marginTop: 0, color: '#1e293b' }}>Change Password</h2>
        <form onSubmit={handleChangePassword} style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '1rem' }}>
          <label style={{ color: '#374151' }}>Current Password</label>
          <input
            type="password"
            value={passwordForm.currentPassword}
            onChange={(e) => setPasswordForm({ ...passwordForm, currentPassword: e.target.value })}
            required
            style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
          />
          <label style={{ color: '#374151' }}>New Password</label>
          <input
            type="password"
            value={passwordForm.newPassword}
            onChange={(e) => setPasswordForm({ ...passwordForm, newPassword: e.target.value })}
            required
            style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
          />
          <button type="submit" style={{ padding: '0.75rem', backgroundColor: '#2563eb', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: '600' }}>
            Change Password
          </button>
        </form>
      </div>
    </div>
  );
};

export default ProfilePage;