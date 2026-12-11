import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { HardHat, Lock, Mail } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const DEMO_ROLES = [
  { label: 'Super Admin', email: 'superadmin@mineops.demo' },
  { label: 'Mine Manager', email: 'minemanager@mineops.demo' },
  { label: 'Production Mgr', email: 'production@mineops.demo' },
  { label: 'Equipment Mgr', email: 'equipment@mineops.demo' },
  { label: 'Inventory Mgr', email: 'inventory@mineops.demo' },
  { label: 'HR Manager', email: 'hr@mineops.demo' },
  { label: 'Safety Officer', email: 'safety@mineops.demo' },
  { label: 'Finance Mgr', email: 'finance@mineops.demo' },
  { label: 'Site Staff (Site 1)', email: 'staff@mineops.demo' }
];

export default function LoginPage() {
  const [email, setEmail] = useState('superadmin@mineops.demo');
  const [password, setPassword] = useState('MineOps@1234');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate('/erp');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-bg">
      <div className="login-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 18 }}>
          <div className="brand-logo"><HardHat size={20} /></div>
          <div>
            <h1 style={{ margin: 0, fontSize: 21 }}>MINEOPS ERP</h1>
            <div style={{ fontSize: 12, color: '#64748b' }}>Enterprise Mining Operations &amp; Resource Management</div>
          </div>
        </div>

        {error && <div className="banner-toast banner-err">{error}</div>}

        <form onSubmit={handleSubmit} style={{ display: 'grid', gap: 12 }}>
          <label style={{ fontSize: 13, fontWeight: 600 }}>
            Corporate Email
            <div className="search-box" style={{ width: '100%', marginTop: 4 }}>
              <Mail size={15} color="#64748b" />
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
          </label>
          <label style={{ fontSize: 13, fontWeight: 600 }}>
            Password
            <div className="search-box" style={{ width: '100%', marginTop: 4 }}>
              <Lock size={15} color="#64748b" />
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
          </label>
          <button type="submit" className="btn btn-primary" style={{ justifyContent: 'center', padding: 11 }} disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In to MINEOPS'}
          </button>
        </form>

        <div style={{ marginTop: 18, paddingTop: 14, borderTop: '1px solid #e2e8f0' }}>
          <div style={{ fontSize: 11, fontWeight: 700, color: '#64748b', textTransform: 'uppercase' }}>
            Quick Role Switcher (Demo Password: MineOps@1234)
          </div>
          <div className="role-grid">
            {DEMO_ROLES.map((r) => (
              <button
                key={r.email}
                type="button"
                className="role-chip"
                onClick={() => { setEmail(r.email); setPassword('MineOps@1234'); }}
              >
                {r.label}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
