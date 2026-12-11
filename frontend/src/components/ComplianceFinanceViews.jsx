import React, { useState } from 'react';
import { Download } from 'lucide-react';
import api from '../services/api';

export function SafetyEnvironmentView({ tab, sites, incidents, inspections, correctiveActions, envRecords, onRefresh, notify }) {
  const [incForm, setIncForm] = useState({ miningSiteId: '', title: '', description: '', severity: 'MEDIUM', incidentDate: '2026-12-11' });
  const [envForm, setEnvForm] = useState({ miningSiteId: '', monitoringType: 'AIR_QUALITY', measuredValue: 55.0, measurementUnit: 'ug/m3', thresholdLimit: 100.0, monitoringDate: '2026-12-11', remarks: '' });

  const createIncident = async (e) => {
    e.preventDefault();
    try {
      await api.post('/safety/incidents', { ...incForm, miningSiteId: Number(incForm.miningSiteId || sites[0]?.id) });
      notify('Safety observation/incident logged');
      setIncForm({ miningSiteId: '', title: '', description: '', severity: 'MEDIUM', incidentDate: '2026-12-11' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const resolveIncident = async (id, nextStatus) => {
    try {
      await api.patch(`/safety/incidents/${id}`, { status: nextStatus, investigationNotes: 'Verified by Safety Officer' });
      notify(`Incident updated to ${nextStatus}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Blocked', true); }
  };

  const createEnv = async (e) => {
    e.preventDefault();
    try {
      await api.post('/environment', { ...envForm, miningSiteId: Number(envForm.miningSiteId || sites[0]?.id) });
      notify('Environmental monitoring measurement saved');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const approveEnv = async (id, status) => {
    try {
      await api.patch(`/environment/${id}/approve?status=${status}`);
      notify(`Environmental record ${status}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Permission denied', true); }
  };

  if (tab === 'environment') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Environmental Monitoring &amp; Compliance Records</h3></div>
        <form className="form-grid" onSubmit={createEnv}>
          <select className="input-ctrl" value={envForm.miningSiteId} onChange={(e) => setEnvForm({ ...envForm, miningSiteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <select className="input-ctrl" value={envForm.monitoringType} onChange={(e) => setEnvForm({ ...envForm, monitoringType: e.target.value })}>
            <option value="AIR_QUALITY">AIR_QUALITY</option>
            <option value="WATER_QUALITY">WATER_QUALITY</option>
            <option value="NOISE_LEVEL">NOISE_LEVEL</option>
            <option value="WASTE_MANAGEMENT">WASTE_MANAGEMENT</option>
          </select>
          <input className="input-ctrl" type="number" step="0.01" placeholder="Measured Value" value={envForm.measuredValue} onChange={(e) => setEnvForm({ ...envForm, measuredValue: e.target.value })} />
          <input className="input-ctrl" type="number" step="0.01" placeholder="Threshold Limit" value={envForm.thresholdLimit} onChange={(e) => setEnvForm({ ...envForm, thresholdLimit: e.target.value })} />
          <button className="btn btn-primary" type="submit">Log Measurement</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Site</th><th>Type</th><th>Value / Limit</th><th>Date</th><th>Status</th><th>Review</th></tr></thead>
            <tbody>{envRecords.map((r) => (
              <tr key={r.id}>
                <td><strong>{r.recordCode}</strong></td><td>{r.siteName}</td><td>{r.monitoringType}</td>
                <td>{r.measuredValue} / {r.thresholdLimit} {r.measurementUnit}</td><td>{r.monitoringDate}</td>
                <td><span className={`badge ${r.approvalStatus === 'COMPLIANT_APPROVED' ? 'badge-green' : 'badge-orange'}`}>{r.approvalStatus}</span></td>
                <td>{r.approvalStatus === 'PENDING_REVIEW' && <button className="btn btn-outline btn-sm" onClick={() => approveEnv(r.id, 'COMPLIANT_APPROVED')}>Approve</button>}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <>
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Administrative Safety Incidents &amp; Observations</h3></div>
        <form className="form-grid" onSubmit={createIncident}>
          <select className="input-ctrl" value={incForm.miningSiteId} onChange={(e) => setIncForm({ ...incForm, miningSiteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <input className="input-ctrl" placeholder="Observation Title" value={incForm.title} onChange={(e) => setIncForm({ ...incForm, title: e.target.value })} required />
          <input className="input-ctrl" placeholder="Administrative Description" value={incForm.description} onChange={(e) => setIncForm({ ...incForm, description: e.target.value })} required />
          <select className="input-ctrl" value={incForm.severity} onChange={(e) => setIncForm({ ...incForm, severity: e.target.value })}>
            <option value="LOW">LOW</option><option value="MEDIUM">MEDIUM</option><option value="HIGH">HIGH</option><option value="CRITICAL">CRITICAL</option>
          </select>
          <button className="btn btn-primary" type="submit">Log Incident</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Site</th><th>Title</th><th>Severity</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>{incidents.map((inc) => (
              <tr key={inc.id}>
                <td><strong>{inc.incidentCode}</strong></td><td>{inc.siteName}</td><td>{inc.title}</td>
                <td><span className="badge badge-orange">{inc.severity}</span></td>
                <td><span className={`badge ${inc.status === 'CLOSED' ? 'badge-green' : 'badge-gray'}`}>{inc.status}</span></td>
                <td>{inc.status !== 'CLOSED' && <button className="btn btn-outline btn-sm" onClick={() => resolveIncident(inc.id, 'CLOSED')}>Close</button>}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Safety Inspections &amp; Corrective Actions</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Site</th><th>Inspector</th><th>Score</th><th>Findings</th></tr></thead>
            <tbody>{inspections.map((i) => (
              <tr key={i.id}><td>{i.inspectionCode}</td><td>{i.siteName}</td><td>{i.inspectorName}</td><td>{i.complianceScore}/100</td><td>{i.findings}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    </>
  );
}

export function TransportFinanceAdminView({ tab, sites, vehicles, dispatches, expenses, budgets, invoices, documents, auditLogs, users, dashboard, onRefresh, notify }) {
  const [expForm, setExpForm] = useState({ miningSiteId: '', category: 'MAINTENANCE', amount: 2500, expenseDate: '2026-12-11', description: '' });
  const [dspForm, setDspForm] = useState({ miningSiteId: '', vehicleId: '', mineralName: 'Hematite Iron Ore', quantityTons: 32, destination: 'Port Terminal', dispatchDate: '2026-12-11', transportExpense: 1400 });
  const [docForm, setDocForm] = useState({ title: '', category: 'COMPLIANCE_REPORT', associatedEntityType: 'MINING_SITE', associatedEntityId: 1, fileName: 'compliance_report.pdf' });
  const [usrForm, setUsrForm] = useState({ fullName: '', email: '', password: 'User@1234', role: 'SITE_STAFF', assignedSiteId: '' });

  const submitExp = async (e) => {
    e.preventDefault();
    try {
      await api.post('/finance/expenses', { ...expForm, miningSiteId: Number(expForm.miningSiteId || sites[0]?.id) });
      notify('Expense recorded & site budget updated');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Permission denied', true); }
  };

  const submitDsp = async (e) => {
    e.preventDefault();
    try {
      await api.post('/transportation/dispatches', { ...dspForm, miningSiteId: Number(dspForm.miningSiteId || sites[0]?.id), vehicleId: Number(dspForm.vehicleId || vehicles[0]?.id) });
      notify('Dispatch scheduled & transport expense recorded');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  const submitDoc = async (e) => {
    e.preventDefault();
    try {
      await api.post('/documents', docForm);
      notify('Document metadata registered');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  const submitUser = async (e) => {
    e.preventDefault();
    try {
      await api.post('/users', { ...usrForm, assignedSiteId: usrForm.assignedSiteId ? Number(usrForm.assignedSiteId) : null });
      notify('User account created');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Admin access required', true); }
  };

  const downloadCsv = async () => {
    try {
      const res = await api.get('/reports/production/csv', { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'mineops-production-report.csv';
      a.click();
      notify('Production CSV exported');
    } catch (err) { notify('Export failed', true); }
  };

  if (tab === 'transportation') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Material Dispatch &amp; Haulage Logistics</h3></div>
        <form className="form-grid" onSubmit={submitDsp}>
          <select className="input-ctrl" value={dspForm.miningSiteId} onChange={(e) => setDspForm({ ...dspForm, miningSiteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <select className="input-ctrl" value={dspForm.vehicleId} onChange={(e) => setDspForm({ ...dspForm, vehicleId: e.target.value })}>
            {vehicles.map((v) => <option key={v.id} value={v.id}>{v.vehicleCode} ({v.capacityTons}T)</option>)}
          </select>
          <input className="input-ctrl" placeholder="Destination" value={dspForm.destination} onChange={(e) => setDspForm({ ...dspForm, destination: e.target.value })} required />
          <input className="input-ctrl" type="number" placeholder="Tons" value={dspForm.quantityTons} onChange={(e) => setDspForm({ ...dspForm, quantityTons: e.target.value })} />
          <button className="btn btn-primary" type="submit">Schedule Dispatch</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Dispatch #</th><th>Site</th><th>Vehicle</th><th>Mineral</th><th>Quantity</th><th>Destination</th><th>Expense</th><th>Status</th></tr></thead>
            <tbody>{dispatches.map((d) => (
              <tr key={d.id}><td><strong>{d.dispatchNumber}</strong></td><td>{d.siteName}</td><td>{d.vehicleCode}</td><td>{d.mineralName}</td><td>{d.quantityTons} T</td><td>{d.destination}</td><td>${d.transportExpense}</td><td><span className="badge badge-orange">{d.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'finance') {
    return (
      <>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Operational Expenses (BigDecimal Precision)</h3></div>
          <form className="form-grid" onSubmit={submitExp}>
            <select className="input-ctrl" value={expForm.miningSiteId} onChange={(e) => setExpForm({ ...expForm, miningSiteId: e.target.value })}>
              {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
            </select>
            <select className="input-ctrl" value={expForm.category} onChange={(e) => setExpForm({ ...expForm, category: e.target.value })}>
              <option value="MAINTENANCE">MAINTENANCE</option><option value="PROCUREMENT">PROCUREMENT</option><option value="WORKFORCE">WORKFORCE</option><option value="TRANSPORTATION">TRANSPORTATION</option><option value="UTILITIES">UTILITIES</option>
            </select>
            <input className="input-ctrl" type="number" step="0.01" placeholder="Amount" value={expForm.amount} onChange={(e) => setExpForm({ ...expForm, amount: e.target.value })} required />
            <input className="input-ctrl" placeholder="Description" value={expForm.description} onChange={(e) => setExpForm({ ...expForm, description: e.target.value })} required />
            <button className="btn btn-primary" type="submit">Record Expense</button>
          </form>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Code</th><th>Site</th><th>Category</th><th>Amount</th><th>Date</th><th>Description</th></tr></thead>
              <tbody>{expenses.map((ex) => (
                <tr key={ex.id}><td><strong>{ex.expenseCode}</strong></td><td>{ex.siteName}</td><td>{ex.category}</td><td>${ex.amount}</td><td>{ex.expenseDate}</td><td>{ex.description}</td></tr>
              ))}</tbody>
            </table>
          </div>
        </div>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Site Budgets &amp; Invoices</h3></div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Site</th><th>Period</th><th>Category</th><th>Allocated</th><th>Utilized</th></tr></thead>
              <tbody>{budgets.map((b) => (
                <tr key={b.id}><td>{b.siteName}</td><td>{b.fiscalPeriod}</td><td>{b.category}</td><td>${b.allocatedAmount}</td><td>${b.utilizedAmount}</td></tr>
              ))}</tbody>
            </table>
          </div>
        </div>
      </>
    );
  }

  if (tab === 'documents') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Compliance Permits &amp; Document Control</h3></div>
        <form className="form-grid" onSubmit={submitDoc}>
          <input className="input-ctrl" placeholder="Document Title" value={docForm.title} onChange={(e) => setDocForm({ ...docForm, title: e.target.value })} required />
          <input className="input-ctrl" placeholder="File Name (.pdf)" value={docForm.fileName} onChange={(e) => setDocForm({ ...docForm, fileName: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Register Document</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Title</th><th>Category</th><th>File</th><th>Version</th><th>Status</th></tr></thead>
            <tbody>{documents.map((d) => (
              <tr key={d.id}><td>{d.documentCode}</td><td>{d.title}</td><td>{d.category}</td><td>{d.fileName}</td><td>v{d.versionNumber}</td><td><span className="badge badge-green">{d.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'reports') {
    return (
      <div className="panel">
        <div className="panel-head">
          <h3 className="panel-title">Enterprise Operations &amp; Export Center</h3>
          <button className="btn btn-primary" onClick={downloadCsv}><Download size={15} /> Export Production CSV</button>
        </div>
        <p style={{ color: '#64748b', fontSize: 13 }}>
          All figures below are aggregated directly from the transactional MySQL/H2 database ledger ({dashboard?.kpis?.totalMiningSites ?? 0} sites, {dashboard?.kpis?.totalEquipment ?? 0} fleet assets).
        </p>
        <button className="btn btn-outline" onClick={() => window.print()}>Print / Save Executive Summary PDF</button>
      </div>
    );
  }

  if (tab === 'audit') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Immutable Security &amp; Operations Audit Trail</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Actor</th><th>Action</th><th>Entity</th><th>Previous</th><th>Updated</th><th>IP</th></tr></thead>
            <tbody>{auditLogs.map((a) => (
              <tr key={a.id}><td>{a.actorUsername}</td><td><span className="badge badge-orange">{a.action}</span></td><td>{a.entityType} #{a.entityId}</td><td>{a.previousValue || '-'}</td><td>{a.updatedValue}</td><td>{a.ipAddress}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'users') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">ERP User &amp; Role Administration</h3></div>
        <form className="form-grid" onSubmit={submitUser}>
          <input className="input-ctrl" placeholder="Full Name" value={usrForm.fullName} onChange={(e) => setUsrForm({ ...usrForm, fullName: e.target.value })} required />
          <input className="input-ctrl" type="email" placeholder="Email" value={usrForm.email} onChange={(e) => setUsrForm({ ...usrForm, email: e.target.value })} required />
          <select className="input-ctrl" value={usrForm.role} onChange={(e) => setUsrForm({ ...usrForm, role: e.target.value })}>
            <option value="SITE_STAFF">SITE_STAFF</option><option value="MINE_MANAGER">MINE_MANAGER</option><option value="PRODUCTION_MANAGER">PRODUCTION_MANAGER</option><option value="EQUIPMENT_MANAGER">EQUIPMENT_MANAGER</option><option value="INVENTORY_MANAGER">INVENTORY_MANAGER</option><option value="HR_MANAGER">HR_MANAGER</option><option value="SAFETY_OFFICER">SAFETY_OFFICER</option><option value="FINANCE_MANAGER">FINANCE_MANAGER</option>
          </select>
          <button className="btn btn-primary" type="submit">Provision User</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>Email</th><th>Roles</th><th>Scoped Site</th><th>Status</th></tr></thead>
            <tbody>{users.map((u) => (
              <tr key={u.id}><td>{u.fullName}</td><td>{u.email}</td><td>{u.roles?.join(', ')}</td><td>{u.assignedSiteId ? `Site #${u.assignedSiteId}` : 'All Sites'}</td><td><span className="badge badge-green">{u.active ? 'ACTIVE' : 'INACTIVE'}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <div className="panel">
      <div className="panel-head"><h3 className="panel-title">MINEOPS System Settings &amp; Operational Scope</h3></div>
      <p style={{ fontSize: 13, color: '#334155', lineHeight: 1.6 }}>
        MINEOPS operates as an administrative, workforce, equipment lifecycle, procurement, environmental monitoring, and financial ledger ERP platform. Safety and operational hazard decisions remain exclusively with qualified safety professionals.
      </p>
    </div>
  );
}
