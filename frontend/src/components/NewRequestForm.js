import React, { useState } from 'react';
import api from '../services/api';

const NewRequestForm = () => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: 'PLUMBING',
    priority: 'MEDIUM'
  });
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const response = await api.post('/customer/requests', {
        title: formData.title,
        description: formData.description,
        category: formData.category,
        priority: formData.priority
      });

      if (response.status === 201 || response.status === 200) {
        setFormData({
          title: '',
          description: '',
          category: 'PLUMBING',
          priority: 'MEDIUM'
        });
      } else {
        alert('Failed to create request');
      }
    } catch (err) {
      alert('Failed to create request');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginBottom: '2rem', display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1rem' }}>
      <h3 style={{ marginTop: 0, gridColumn: 'span 2' }}>Submit New Request</h3>
      <div style={{ gridColumn: 'span 2' }}>
        <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Title</label>
        <input
          type="text"
          value={formData.title}
          onChange={(e) => setFormData({ ...formData, title: e.target.value })}
          required
          style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
        />
      </div>
      <div style={{ gridColumn: 'span 2' }}>
        <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Description</label>
        <textarea
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          required
          rows={3}
          style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', border: '1px solid #d1d5db', boxSizing: 'border-box' }}
        />
      </div>
      <div>
        <label style={{ display: 'block', marginBottom: '0.25rem', color: '#374151' }}>Category</label>
        <select
          value={formData.category}
          onChange={(e) => setFormData({ ...formData, category: e.target.value })}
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
          value={formData.priority}
          onChange={(e) => setFormData({ ...formData, priority: e.target.value })}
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
  );
};

export default NewRequestForm;
