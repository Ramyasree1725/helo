import React, { useState } from 'react';
import api from '../services/api';

export function InventoryProcurementView({ tab, sites, warehouses, inventory, movements, suppliers, purchaseRequests, purchaseOrders, onRefresh, notify }) {
  const [adjForm, setAdjForm] = useState({ warehouseId: '', materialId: '', movementType: 'GOODS_RECEIPT', quantityDelta: 10, notes: '' });
  const [supForm, setSupForm] = useState({ supplierCode: '', supplierName: '', companyName: '', contactPerson: '', email: '', phone: '', gstin: '' });
  const [prForm, setPrForm] = useState({ miningSiteId: '', justification: '', materialId: '', quantity: 10 });

  const adjustStock = async (e) => {
    e.preventDefault();
    try {
      await api.post('/inventory/adjust', {
        warehouseId: Number(adjForm.warehouseId || warehouses[0]?.id),
        materialId: Number(adjForm.materialId || inventory[0]?.materialId),
        movementType: adjForm.movementType,
        quantityDelta: Number(adjForm.quantityDelta),
        notes: adjForm.notes
      });
      notify('Inventory ledger updated atomically');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Stock rule violation', true); }
  };

  const addSupplier = async (e) => {
    e.preventDefault();
    try {
      await api.post('/suppliers', supForm);
      notify('Supplier registered');
      setSupForm({ supplierCode: '', supplierName: '', companyName: '', contactPerson: '', email: '', phone: '', gstin: '' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  const addPr = async (e) => {
    e.preventDefault();
    try {
      await api.post('/procurement/requests', {
        miningSiteId: Number(prForm.miningSiteId || sites[0]?.id),
        justification: prForm.justification,
        items: [{ materialId: Number(prForm.materialId || inventory[0]?.materialId), quantity: Number(prForm.quantity) }]
      });
      notify('Purchase request created');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Failed', true); }
  };

  const approvePr = async (id) => {
    try {
      await api.patch(`/procurement/requests/${id}/status?status=APPROVED`);
      notify('Purchase request approved');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Denied', true); }
  };

  const receivePo = async (po) => {
    const firstOpen = po.items?.find((i) => i.orderedQty > i.receivedQty);
    if (!firstOpen) return;
    try {
      await api.post(`/procurement/orders/${po.id}/receive`, {
        items: [{ materialId: firstOpen.materialId, receivedQty: firstOpen.orderedQty - firstOpen.receivedQty }],
        notes: 'Received via UI'
      });
      notify(`GRN posted for ${po.poNumber}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Receive failed', true); }
  };

  if (tab === 'suppliers') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Approved Suppliers Directory</h3></div>
        <form className="form-grid" onSubmit={addSupplier}>
          <input className="input-ctrl" placeholder="Code (SUP-099)" value={supForm.supplierCode} onChange={(e) => setSupForm({ ...supForm, supplierCode: e.target.value })} required />
          <input className="input-ctrl" placeholder="Company Name" value={supForm.companyName} onChange={(e) => setSupForm({ ...supForm, companyName: e.target.value })} required />
          <input className="input-ctrl" placeholder="Contact Person" value={supForm.contactPerson} onChange={(e) => setSupForm({ ...supForm, contactPerson: e.target.value })} required />
          <input className="input-ctrl" type="email" placeholder="Email" value={supForm.email} onChange={(e) => setSupForm({ ...supForm, email: e.target.value })} required />
          <input className="input-ctrl" placeholder="Phone" value={supForm.phone} onChange={(e) => setSupForm({ ...supForm, phone: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Add Supplier</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Company</th><th>Contact</th><th>Email</th><th>GSTIN</th><th>Status</th></tr></thead>
            <tbody>{suppliers.map((s) => (
              <tr key={s.id}><td>{s.supplierCode}</td><td>{s.companyName}</td><td>{s.contactPerson}</td><td>{s.email}</td><td>{s.gstin}</td><td><span className="badge badge-green">{s.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'procurement') {
    return (
      <>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Purchase Requests (PR)</h3></div>
          <form className="form-grid" onSubmit={addPr}>
            <select className="input-ctrl" value={prForm.miningSiteId} onChange={(e) => setPrForm({ ...prForm, miningSiteId: e.target.value })}>
              {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
            </select>
            <input className="input-ctrl" placeholder="Justification" value={prForm.justification} onChange={(e) => setPrForm({ ...prForm, justification: e.target.value })} required />
            <input className="input-ctrl" type="number" min="1" value={prForm.quantity} onChange={(e) => setPrForm({ ...prForm, quantity: e.target.value })} />
            <button className="btn btn-primary" type="submit">Submit PR</button>
          </form>
          <div className="table-wrap">
            <table>
              <thead><tr><th>PR #</th><th>Site</th><th>Requested By</th><th>Justification</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>{purchaseRequests.map((pr) => (
                <tr key={pr.id}>
                  <td><strong>{pr.prNumber}</strong></td><td>{pr.siteName}</td><td>{pr.requestedBy}</td><td>{pr.justification}</td>
                  <td><span className={`badge ${pr.status === 'APPROVED' ? 'badge-green' : 'badge-orange'}`}>{pr.status}</span></td>
                  <td>{pr.status === 'SUBMITTED' && <button className="btn btn-outline btn-sm" onClick={() => approvePr(pr.id)}>Approve</button>}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </div>
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Purchase Orders &amp; Goods Receipt (GRN)</h3></div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>PO #</th><th>Supplier</th><th>Warehouse</th><th>Total</th><th>Status</th><th>Receive</th></tr></thead>
              <tbody>{purchaseOrders.map((po) => (
                <tr key={po.id}>
                  <td><strong>{po.poNumber}</strong></td><td>{po.supplierName}</td><td>{po.warehouseCode}</td><td>${po.totalAmount}</td>
                  <td><span className={`badge ${po.status === 'RECEIVED' ? 'badge-green' : 'badge-orange'}`}>{po.status}</span></td>
                  <td>
                    {(po.status === 'APPROVED' || po.status === 'ORDERED' || po.status === 'PARTIALLY_RECEIVED') && (
                      <button className="btn btn-outline btn-sm" onClick={() => receivePo(po)}>Receive GRN</button>
                    )}
                  </td>
                </tr>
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
        <div className="panel-head"><h3 className="panel-title">Material Inventory &amp; Atomic Stock Adjustments</h3></div>
        <form className="form-grid" onSubmit={adjustStock}>
          <select className="input-ctrl" value={adjForm.warehouseId} onChange={(e) => setAdjForm({ ...adjForm, warehouseId: e.target.value })}>
            {warehouses.map((w) => <option key={w.id} value={w.id}>{w.code} - {w.name}</option>)}
          </select>
          <select className="input-ctrl" value={adjForm.materialId} onChange={(e) => setAdjForm({ ...adjForm, materialId: e.target.value })}>
            {inventory.map((i) => <option key={i.id} value={i.materialId}>{i.sku} - {i.materialName}</option>)}
          </select>
          <select className="input-ctrl" value={adjForm.movementType} onChange={(e) => setAdjForm({ ...adjForm, movementType: e.target.value })}>
            <option value="GOODS_RECEIPT">GOODS_RECEIPT (+)</option>
            <option value="ISSUE">ISSUE (-)</option>
            <option value="RETURN">RETURN (+)</option>
            <option value="ADJUSTMENT">ADJUSTMENT</option>
          </select>
          <input className="input-ctrl" type="number" value={adjForm.quantityDelta} onChange={(e) => setAdjForm({ ...adjForm, quantityDelta: e.target.value })} required />
          <input className="input-ctrl" placeholder="Notes" value={adjForm.notes} onChange={(e) => setAdjForm({ ...adjForm, notes: e.target.value })} />
          <button className="btn btn-primary" type="submit">Post Movement</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>SKU</th><th>Material</th><th>Warehouse</th><th>On Hand</th><th>Reorder</th><th>Value</th><th>Alert</th></tr></thead>
            <tbody>{inventory.slice(0, 25).map((inv) => (
              <tr key={inv.id}>
                <td><strong>{inv.sku}</strong></td><td>{inv.materialName}</td><td>{inv.warehouseCode}</td>
                <td>{inv.quantityOnHand} {inv.unitOfMeasure}</td><td>{inv.reorderLevel}</td><td>${inv.totalValue}</td>
                <td>{inv.lowStock ? <span className="badge badge-red">LOW STOCK</span> : <span className="badge badge-green">OK</span>}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Recent Stock Movement Ledger</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>SKU</th><th>Warehouse</th><th>Type</th><th>Delta</th><th>Balance</th><th>Actor</th></tr></thead>
            <tbody>{movements.slice(0, 12).map((mv) => (
              <tr key={mv.id}><td>{mv.sku}</td><td>{mv.warehouseCode}</td><td>{mv.movementType}</td><td>{mv.quantityChange}</td><td>{mv.balanceAfter}</td><td>{mv.performedBy}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    </>
  );
}

export function WorkforceView({ employees, departments, sites, leaves, onRefresh, notify }) {
  const [empForm, setEmpForm] = useState({ employeeCode: '', fullName: '', email: '', departmentId: '', designation: 'Technician', assignedSiteId: '', joiningDate: '2026-12-01', monthlySalary: 3800 });

  const createEmp = async (e) => {
    e.preventDefault();
    try {
      await api.post('/employees', {
        ...empForm,
        departmentId: Number(empForm.departmentId || departments[0]?.id),
        assignedSiteId: Number(empForm.assignedSiteId || sites[0]?.id)
      });
      notify('Employee onboarded');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const approveLeave = async (id, status) => {
    try {
      await api.patch(`/attendance/leaves/${id}/status?status=${status}`);
      notify(`Leave ${status}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Permission denied', true); }
  };

  return (
    <>
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Mining Workforce Directory ({employees.length} shown)</h3></div>
        <form className="form-grid" onSubmit={createEmp}>
          <input className="input-ctrl" placeholder="Code (EMP-0099)" value={empForm.employeeCode} onChange={(e) => setEmpForm({ ...empForm, employeeCode: e.target.value })} required />
          <input className="input-ctrl" placeholder="Full Name" value={empForm.fullName} onChange={(e) => setEmpForm({ ...empForm, fullName: e.target.value })} required />
          <input className="input-ctrl" type="email" placeholder="Email" value={empForm.email} onChange={(e) => setEmpForm({ ...empForm, email: e.target.value })} required />
          <select className="input-ctrl" value={empForm.departmentId} onChange={(e) => setEmpForm({ ...empForm, departmentId: e.target.value })}>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
          <select className="input-ctrl" value={empForm.assignedSiteId} onChange={(e) => setEmpForm({ ...empForm, assignedSiteId: e.target.value })}>
            {sites.map((s) => <option key={s.id} value={s.id}>{s.siteName}</option>)}
          </select>
          <button className="btn btn-primary" type="submit">Add Employee</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Emp ID</th><th>Name</th><th>Department</th><th>Designation</th><th>Site</th><th>Salary</th><th>Status</th></tr></thead>
            <tbody>{employees.map((em) => (
              <tr key={em.id}>
                <td><strong>{em.employeeCode}</strong></td><td>{em.fullName}</td><td>{em.departmentName}</td>
                <td>{em.designation}</td><td>{em.siteName}</td><td>${em.monthlySalary}</td>
                <td><span className="badge badge-green">{em.employmentStatus}</span></td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Leave Approvals</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Employee</th><th>Type</th><th>Dates</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>{leaves.map((l) => (
              <tr key={l.id}>
                <td>{l.employeeName}</td><td>{l.leaveType}</td><td>{l.startDate} to {l.endDate}</td>
                <td><span className="badge badge-orange">{l.status}</span></td>
                <td>{l.status === 'PENDING' && <button className="btn btn-outline btn-sm" onClick={() => approveLeave(l.id, 'APPROVED')}>Approve</button>}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    </>
  );
}
