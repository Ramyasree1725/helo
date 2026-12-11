import React, { useState } from 'react';
import api from '../services/api';

export function SitesAndMineralsView({ tab, sites, departments, minerals, resources, onRefresh, notify }) {
  const [siteForm, setSiteForm] = useState({ siteCode: '', siteName: '', siteAddress: '', miningCategory: 'IRON_ORE', siteManagerName: '' });
  const [deptForm, setDeptForm] = useState({ code: '', name: '', siteId: '', headName: '' });
  const [minForm, setMinForm] = useState({ resourceCode: '', mineralName: '', mineralCategory: 'Metallic', measurementUnit: 'MT', classification: 'METALLIC' });

  const submitSite = async (e) => {
    e.preventDefault();
    try {
      await api.post('/sites', siteForm);
      notify('Mining site created');
      setSiteForm({ siteCode: '', siteName: '', siteAddress: '', miningCategory: 'IRON_ORE', siteManagerName: '' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Action blocked', true); }
  };

  const toggleStatus = async (id, next) => {
    try {
      await api.patch(`/sites/${id}/status?status=${next}`);
      notify(`Site status set to ${next}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Permission denied', true); }
  };

  const submitDept = async (e) => {
    e.preventDefault();
    try {
      await api.post('/sites/departments', { ...deptForm, siteId: Number(deptForm.siteId || sites[0]?.id) });
      notify('Department created');
      setDeptForm({ code: '', name: '', siteId: '', headName: '' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  const submitMineral = async (e) => {
    e.preventDefault();
    try {
      await api.post('/minerals', minForm);
      notify('Mineral resource registered');
      setMinForm({ resourceCode: '', mineralName: '', mineralCategory: 'Metallic', measurementUnit: 'MT', classification: 'METALLIC' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  if (tab === 'minerals') {
    return (
      <>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Register Mineral Resource</h3></div>
          <form className="form-grid" onSubmit={submitMineral}>
            <input className="input-ctrl" placeholder="Code (MIN-COP)" value={minForm.resourceCode} onChange={(e) => setMinForm({ ...minForm, resourceCode: e.target.value })} required />
            <input className="input-ctrl" placeholder="Mineral Name" value={minForm.mineralName} onChange={(e) => setMinForm({ ...minForm, mineralName: e.target.value })} required />
            <input className="input-ctrl" placeholder="Category" value={minForm.mineralCategory} onChange={(e) => setMinForm({ ...minForm, mineralCategory: e.target.value })} required />
            <select className="input-ctrl" value={minForm.classification} onChange={(e) => setMinForm({ ...minForm, classification: e.target.value })}>
              <option value="METALLIC">METALLIC</option>
              <option value="NON_METALLIC">NON_METALLIC</option>
              <option value="ENERGY">ENERGY</option>
              <option value="INDUSTRIAL">INDUSTRIAL</option>
            </select>
            <button className="btn btn-primary" type="submit">Add Mineral</button>
          </form>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Code</th><th>Mineral</th><th>Category</th><th>Unit</th><th>Class</th></tr></thead>
              <tbody>{minerals.map((m) => (
                <tr key={m.id}><td>{m.resourceCode}</td><td>{m.mineralName}</td><td>{m.mineralCategory}</td><td>{m.measurementUnit}</td><td><span className="badge badge-orange">{m.classification}</span></td></tr>
              ))}</tbody>
            </table>
          </div>
        </div>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Site Resource Reserve Ledgers</h3></div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Site</th><th>Mineral</th><th>Estimated Qty</th><th>Recorded Production</th><th>Status</th></tr></thead>
              <tbody>{resources.map((r) => (
                <tr key={r.id}><td>{r.siteName}</td><td>{r.mineralName}</td><td>{r.estimatedQuantity}</td><td>{r.recordedProductionQty}</td><td><span className="badge badge-green">{r.recordStatus}</span></td></tr>
              ))}</tbody>
            </table>
          </div>
        </div>
      </>
    );
  }

  return (
    <>
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Mining Sites Registry</h3></div>
        <form className="form-grid" onSubmit={submitSite}>
          <input className="input-ctrl" placeholder="Site Code (SITE-04)" value={siteForm.siteCode} onChange={(e) => setSiteForm({ ...siteForm, siteCode: e.target.value })} required />
          <input className="input-ctrl" placeholder="Site Name" value={siteForm.siteName} onChange={(e) => setSiteForm({ ...siteForm, siteName: e.target.value })} required />
          <input className="input-ctrl" placeholder="Site Address" value={siteForm.siteAddress} onChange={(e) => setSiteForm({ ...siteForm, siteAddress: e.target.value })} required />
          <input className="input-ctrl" placeholder="Manager Name" value={siteForm.siteManagerName} onChange={(e) => setSiteForm({ ...siteForm, siteManagerName: e.target.value })} />
          <button className="btn btn-primary" type="submit">Create Site</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Name</th><th>Category</th><th>Manager</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>{sites.map((s) => (
              <tr key={s.id}>
                <td><strong>{s.siteCode}</strong></td><td>{s.siteName}</td><td>{s.miningCategory}</td><td>{s.siteManagerName}</td>
                <td><span className={`badge ${s.operationalStatus === 'ACTIVE' ? 'badge-green' : 'badge-gray'}`}>{s.operationalStatus}</span></td>
                <td>
                  <button className="btn btn-outline btn-sm" onClick={() => toggleStatus(s.id, s.operationalStatus === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE')}>
                    Toggle Status
                  </button>
                </td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Site Operational Departments</h3></div>
        <form className="form-grid" onSubmit={submitDept}>
          <input className="input-ctrl" placeholder="Dept Code" value={deptForm.code} onChange={(e) => setDeptForm({ ...deptForm, code: e.target.value })} required />
          <input className="input-ctrl" placeholder="Department Name" value={deptForm.name} onChange={(e) => setDeptForm({ ...deptForm, name: e.target.value })} required />
          <select className="input-ctrl" value={deptForm.siteId} onChange={(e) => setDeptForm({ ...deptForm, siteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <input className="input-ctrl" placeholder="Head Name" value={deptForm.headName} onChange={(e) => setDeptForm({ ...deptForm, headName: e.target.value })} />
          <button className="btn btn-primary" type="submit">Add Department</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Department</th><th>Site</th><th>Department Head</th></tr></thead>
            <tbody>{departments.map((d) => (
              <tr key={d.id}><td>{d.code}</td><td>{d.name}</td><td>{d.siteName}</td><td>{d.headName}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    </>
  );
}

export function ProductionAndFleetView({ tab, sites, minerals, production, equipment, eqCats, maintenance, onRefresh, notify }) {
  const [prodForm, setProdForm] = useState({ miningSiteId: '', mineralId: '', productionDate: '2026-12-11', shiftName: 'MORNING', plannedQuantity: 1000, actualQuantity: 1025, remarks: '' });
  const [eqForm, setEqForm] = useState({ equipmentCode: '', equipmentName: '', categoryId: '', manufacturer: 'Caterpillar', model: 'CAT-797', serialNumber: '', purchaseDate: '2026-01-15', purchaseValue: 250000, assignedSiteId: '' });
  const [maintForm, setMaintForm] = useState({ equipmentId: '', description: '', priority: 'MEDIUM', technicianName: '', estimatedCost: 1500 });

  const submitProd = async (e) => {
    e.preventDefault();
    try {
      await api.post('/production', { ...prodForm, miningSiteId: Number(prodForm.miningSiteId || sites[0]?.id), mineralId: Number(prodForm.mineralId || minerals[0]?.id) });
      notify('Production log submitted');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const approveProd = async (id, status) => {
    try {
      await api.patch(`/production/${id}/status?status=${status}`);
      notify(`Production record ${status}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Blocked', true); }
  };

  const submitEq = async (e) => {
    e.preventDefault();
    try {
      await api.post('/equipment', { ...eqForm, categoryId: Number(eqForm.categoryId || eqCats[0]?.id), assignedSiteId: Number(eqForm.assignedSiteId || sites[0]?.id) });
      notify('Equipment asset registered');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Duplicate or denied', true); }
  };

  const submitMaint = async (e) => {
    e.preventDefault();
    try {
      await api.post('/maintenance', { ...maintForm, equipmentId: Number(maintForm.equipmentId || equipment[0]?.id) });
      notify('Maintenance work order created');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const advanceMaint = async (id, status) => {
    try {
      await api.patch(`/maintenance/${id}`, { status, serviceSummary: 'Completed via MineOps UI' });
      notify(`Maintenance updated to ${status}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  if (tab === 'production') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Daily &amp; Shift Production Records</h3></div>
        <form className="form-grid" onSubmit={submitProd}>
          <select className="input-ctrl" value={prodForm.miningSiteId} onChange={(e) => setProdForm({ ...prodForm, miningSiteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <select className="input-ctrl" value={prodForm.mineralId} onChange={(e) => setProdForm({ ...prodForm, mineralId: e.target.value })}>
            {minerals.map((m) => <option key={m.id} value={m.id}>{m.mineralName}</option>)}
          </select>
          <input className="input-ctrl" type="date" value={prodForm.productionDate} onChange={(e) => setProdForm({ ...prodForm, productionDate: e.target.value })} />
          <input className="input-ctrl" type="number" placeholder="Planned" value={prodForm.plannedQuantity} onChange={(e) => setProdForm({ ...prodForm, plannedQuantity: e.target.value })} />
          <input className="input-ctrl" type="number" placeholder="Actual" value={prodForm.actualQuantity} onChange={(e) => setProdForm({ ...prodForm, actualQuantity: e.target.value })} />
          <button className="btn btn-primary" type="submit">Log Production</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Ref</th><th>Site</th><th>Mineral</th><th>Date / Shift</th><th>Planned / Actual</th><th>Variance</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>{production.map((p) => (
              <tr key={p.id}>
                <td><strong>{p.productionRef}</strong></td><td>{p.siteName}</td><td>{p.mineralName}</td>
                <td>{p.productionDate} ({p.shiftName})</td>
                <td>{p.plannedQuantity} / {p.actualQuantity} {p.measurementUnit}</td>
                <td>{p.varianceQuantity}</td>
                <td><span className={`badge ${p.status === 'APPROVED' ? 'badge-green' : 'badge-orange'}`}>{p.status}</span></td>
                <td>
                  {p.status === 'SUBMITTED' && (
                    <button className="btn btn-outline btn-sm" onClick={() => approveProd(p.id, 'APPROVED')}>Approve</button>
                  )}
                </td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'maintenance') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Maintenance Work Orders &amp; Workflows</h3></div>
        <form className="form-grid" onSubmit={submitMaint}>
          <select className="input-ctrl" value={maintForm.equipmentId} onChange={(e) => setMaintForm({ ...maintForm, equipmentId: e.target.value })}>
            {equipment.map((eq) => <option key={eq.id} value={eq.id}>{eq.equipmentCode} - {eq.equipmentName}</option>)}
          </select>
          <input className="input-ctrl" placeholder="Issue Description" value={maintForm.description} onChange={(e) => setMaintForm({ ...maintForm, description: e.target.value })} required />
          <select className="input-ctrl" value={maintForm.priority} onChange={(e) => setMaintForm({ ...maintForm, priority: e.target.value })}>
            <option value="LOW">LOW</option><option value="MEDIUM">MEDIUM</option><option value="HIGH">HIGH</option><option value="CRITICAL">CRITICAL</option>
          </select>
          <input className="input-ctrl" type="number" placeholder="Est Cost" value={maintForm.estimatedCost} onChange={(e) => setMaintForm({ ...maintForm, estimatedCost: e.target.value })} />
          <button className="btn btn-primary" type="submit">Create Request</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Request #</th><th>Equipment</th><th>Priority</th><th>Description</th><th>Est Cost</th><th>Status</th><th>Workflow</th></tr></thead>
            <tbody>{maintenance.map((m) => (
              <tr key={m.id}>
                <td><strong>{m.requestNumber}</strong></td><td>{m.equipmentCode}</td><td><span className="badge badge-orange">{m.priority}</span></td>
                <td>{m.description}</td><td>${m.estimatedCost}</td>
                <td><span className={`badge ${m.status === 'COMPLETED' ? 'badge-green' : 'badge-gray'}`}>{m.status}</span></td>
                <td>
                  {m.status !== 'COMPLETED' && m.status !== 'REJECTED' && (
                    <button className="btn btn-outline btn-sm" onClick={() => advanceMaint(m.id, m.status === 'REQUESTED' ? 'IN_PROGRESS' : 'COMPLETED')}>
                      {m.status === 'REQUESTED' ? 'Start Repair' : 'Mark Completed'}
                    </button>
                  )}
                </td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <div className="panel">
      <div className="panel-head"><h3 className="panel-title">Heavy Mining Fleet &amp; Assets</h3></div>
      <form className="form-grid" onSubmit={submitEq}>
        <input className="input-ctrl" placeholder="Code (EQ-099)" value={eqForm.equipmentCode} onChange={(e) => setEqForm({ ...eqForm, equipmentCode: e.target.value })} required />
        <input className="input-ctrl" placeholder="Name" value={eqForm.equipmentName} onChange={(e) => setEqForm({ ...eqForm, equipmentName: e.target.value })} required />
        <select className="input-ctrl" value={eqForm.categoryId} onChange={(e) => setEqForm({ ...eqForm, categoryId: e.target.value })}>
          {eqCats.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input className="input-ctrl" placeholder="Serial Number" value={eqForm.serialNumber} onChange={(e) => setEqForm({ ...eqForm, serialNumber: e.target.value })} required />
        <select className="input-ctrl" value={eqForm.assignedSiteId} onChange={(e) => setEqForm({ ...eqForm, assignedSiteId: e.target.value })}>
          {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
        </select>
        <button className="btn btn-primary" type="submit">Register Asset</button>
      </form>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Code</th><th>Asset Name</th><th>Category</th><th>Site</th><th>Manufacturer / Model</th><th>Status</th><th>Util %</th></tr></thead>
          <tbody>{equipment.map((eq) => (
            <tr key={eq.id}>
              <td><strong>{eq.equipmentCode}</strong></td><td>{eq.equipmentName}</td><td>{eq.categoryName}</td><td>{eq.siteName}</td>
              <td>{eq.manufacturer} {eq.model}</td>
              <td><span className={`badge ${eq.currentStatus === 'UNDER_MAINTENANCE' ? 'badge-red' : 'badge-green'}`}>{eq.currentStatus}</span></td>
              <td>{eq.utilizationPercent}%</td>
            </tr>
          ))}</tbody>
        </table>
      </div>
    </div>
  );
}
