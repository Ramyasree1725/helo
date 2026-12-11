import React, { useEffect, useState } from 'react';
import {
  Activity, AlertTriangle, BarChart3, Building2, ClipboardCheck, DollarSign, FileText,
  HardHat, Layers, Leaf, LogOut, Package, Search, Settings, ShieldCheck, ShoppingCart,
  Truck, Users, Wrench
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import DashboardView from '../components/DashboardView';
import { SitesAndMineralsView, ProductionAndFleetView } from '../components/CoreOpsViews';
import { InventoryProcurementView, WorkforceView } from '../components/SupplyWorkforceViews';
import { SafetyEnvironmentView, TransportFinanceAdminView } from '../components/ComplianceFinanceViews';

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Dashboard', icon: BarChart3 },
  { id: 'sites', label: 'Mining Sites', icon: Building2 },
  { id: 'minerals', label: 'Minerals', icon: Layers },
  { id: 'production', label: 'Production', icon: Activity },
  { id: 'equipment', label: 'Equipment', icon: Truck },
  { id: 'maintenance', label: 'Maintenance', icon: Wrench },
  { id: 'inventory', label: 'Inventory', icon: Package },
  { id: 'procurement', label: 'Procurement', icon: ShoppingCart },
  { id: 'suppliers', label: 'Suppliers', icon: ClipboardCheck },
  { id: 'workforce', label: 'Workforce', icon: Users },
  { id: 'safety', label: 'Safety & Compliance', icon: ShieldCheck },
  { id: 'environment', label: 'Environment', icon: Leaf },
  { id: 'transportation', label: 'Transportation', icon: Truck },
  { id: 'finance', label: 'Finance', icon: DollarSign, roles: ['SUPER_ADMIN', 'FINANCE_MANAGER', 'MINE_MANAGER', 'EQUIPMENT_MANAGER', 'INVENTORY_MANAGER'] },
  { id: 'documents', label: 'Documents', icon: FileText },
  { id: 'reports', label: 'Reports', icon: FileText },
  { id: 'audit', label: 'Audit Logs', icon: AlertTriangle, roles: ['SUPER_ADMIN', 'MINE_MANAGER', 'SAFETY_OFFICER', 'FINANCE_MANAGER'] },
  { id: 'users', label: 'Users', icon: Users, roles: ['SUPER_ADMIN'] },
  { id: 'settings', label: 'Settings', icon: Settings }
];

export default function MineOpsWorkspace() {
  const { user, logout } = useAuth();
  const [tab, setTab] = useState('dashboard');
  const [siteFilter, setSiteFilter] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [toast, setToast] = useState(null);

  const [dashboard, setDashboard] = useState(null);
  const [sites, setSites] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [minerals, setMinerals] = useState([]);
  const [resources, setResources] = useState([]);
  const [production, setProduction] = useState([]);
  const [equipment, setEquipment] = useState([]);
  const [eqCats, setEqCats] = useState([]);
  const [maintenance, setMaintenance] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [movements, setMovements] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [purchaseRequests, setPurchaseRequests] = useState([]);
  const [purchaseOrders, setPurchaseOrders] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [leaves, setLeaves] = useState([]);
  const [incidents, setIncidents] = useState([]);
  const [inspections, setInspections] = useState([]);
  const [correctiveActions, setCorrectiveActions] = useState([]);
  const [envRecords, setEnvRecords] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [dispatches, setDispatches] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [budgets, setBudgets] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [users, setUsers] = useState([]);

  const notify = (msg, isError = false) => {
    setToast({ msg, isError });
    setTimeout(() => setToast(null), 4000);
  };

  const roles = user?.roles || [];
  const hasAnyRole = (allowed) => !allowed || allowed.some((r) => roles.includes(r));

  const loadAll = async () => {
    const qs = siteFilter ? `?siteId=${siteFilter}` : '';
    const safeGet = async (url, fallback) => {
      try { const res = await api.get(url); return res.data.data; } catch { return fallback; }
    };

    const [
      dsh, st, dpt, min, rsc, prd, eq, ec, mnt, wh, inv, mvt, sup, pr, po, emp, lv, inc, ins, ca, env, veh, dsp, doc
    ] = await Promise.all([
      safeGet(`/reports/dashboard${qs}`, null),
      safeGet('/sites', []),
      safeGet(`/sites/departments${qs}`, []),
      safeGet('/minerals', []),
      safeGet(`/minerals/resources${qs}`, []),
      safeGet(`/production${qs ? qs + '&' : '?'}size=30`, { content: [] }),
      safeGet(`/equipment${qs}`, []),
      safeGet('/equipment/categories', []),
      safeGet(`/maintenance${qs}`, []),
      safeGet('/inventory/warehouses', []),
      safeGet(`/inventory${qs}`, []),
      safeGet('/inventory/movements', []),
      safeGet('/suppliers', []),
      safeGet(`/procurement/requests${qs}`, []),
      safeGet(`/procurement/orders${qs}`, []),
      safeGet(`/employees${qs ? qs + '&' : '?'}size=50`, { content: [] }),
      safeGet('/attendance/leaves', []),
      safeGet(`/safety/incidents${qs}`, []),
      safeGet(`/safety/inspections${qs}`, []),
      safeGet(`/safety/corrective-actions${qs}`, []),
      safeGet(`/environment${qs}`, []),
      safeGet('/transportation/vehicles', []),
      safeGet(`/transportation/dispatches${qs}`, []),
      safeGet('/documents', [])
    ]);

    setDashboard(dsh); setSites(st); setDepartments(dpt); setMinerals(min); setResources(rsc);
    setProduction(prd.content || []); setEquipment(eq); setEqCats(ec); setMaintenance(mnt);
    setWarehouses(wh); setInventory(inv); setMovements(mvt); setSuppliers(sup);
    setPurchaseRequests(pr); setPurchaseOrders(po); setEmployees(emp.content || []);
    setLeaves(lv); setIncidents(inc); setInspections(ins); setCorrectiveActions(ca);
    setEnvRecords(env); setVehicles(veh); setDispatches(dsp); setDocuments(doc);

    if (hasAnyRole(['SUPER_ADMIN', 'FINANCE_MANAGER', 'MINE_MANAGER', 'EQUIPMENT_MANAGER', 'INVENTORY_MANAGER'])) {
      setExpenses(await safeGet(`/finance/expenses${qs}`, []));
      setBudgets(await safeGet(`/finance/budgets${qs}`, []));
      setInvoices(await safeGet(`/finance/invoices${qs}`, []));
    }
    if (hasAnyRole(['SUPER_ADMIN', 'MINE_MANAGER', 'SAFETY_OFFICER', 'FINANCE_MANAGER'])) {
      setAuditLogs(await safeGet('/audit-logs', []));
    }
    if (hasAnyRole(['SUPER_ADMIN'])) {
      setUsers(await safeGet('/users', []));
    }
  };

  useEffect(() => {
    loadAll();
  }, [siteFilter]);

  const filterSearch = (list, keys) => {
    if (!searchQuery.trim()) return list;
    const q = searchQuery.toLowerCase();
    return list.filter((item) => keys.some((k) => String(item[k] || '').toLowerCase().includes(q)));
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand-box">
          <div className="brand-logo"><HardHat size={18} /></div>
          <div>
            <div style={{ fontWeight: 800, fontSize: 15 }}>MINEOPS ERP</div>
            <div style={{ fontSize: 11, color: '#a1a1aa' }}>Enterprise Mining Suite</div>
          </div>
        </div>
        <div className="nav-scroll">
          {NAV_ITEMS.filter((n) => hasAnyRole(n.roles)).map((item) => {
            const Icon = item.icon;
            return (
              <button key={item.id} className={`nav-item ${tab === item.id ? 'active' : ''}`} onClick={() => setTab(item.id)}>
                <Icon size={16} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>
      </aside>

      <div className="main-col">
        <header className="topbar">
          <div className="search-box">
            <Search size={15} color="#64748b" />
            <input placeholder="Filter active table records..." value={searchQuery} onChange={(e) => setSearchQuery(e.target.value)} />
          </div>
          <div className="topbar-right">
            <select className="site-select" value={siteFilter} onChange={(e) => setSiteFilter(e.target.value)}>
              <option value="">All Authorized Mining Sites</option>
              {sites.map((s) => <option key={s.id} value={s.id}>{s.siteCode} - {s.siteName}</option>)}
            </select>
            <span className="badge badge-orange">{roles[0] || 'USER'}</span>
            <span style={{ fontSize: 13, fontWeight: 600 }}>{user?.fullName}</span>
            <button className="btn btn-outline btn-sm" onClick={logout}><LogOut size={14} /> Logout</button>
          </div>
        </header>

        <main className="content-pad">
          {toast && <div className={`banner-toast ${toast.isError ? 'banner-err' : 'banner-ok'}`}>{toast.msg}</div>}

          {tab === 'dashboard' && <DashboardView data={dashboard} />}
          {(tab === 'sites' || tab === 'minerals') && (
            <SitesAndMineralsView tab={tab} sites={sites} departments={departments} minerals={minerals} resources={resources} onRefresh={loadAll} notify={notify} />
          )}
          {(tab === 'production' || tab === 'equipment' || tab === 'maintenance') && (
            <ProductionAndFleetView
              tab={tab} sites={sites} minerals={minerals}
              production={filterSearch(production, ['productionRef', 'siteName', 'mineralName'])}
              equipment={filterSearch(equipment, ['equipmentCode', 'equipmentName', 'siteName'])}
              eqCats={eqCats} maintenance={maintenance} onRefresh={loadAll} notify={notify}
            />
          )}
          {(tab === 'inventory' || tab === 'procurement' || tab === 'suppliers') && (
            <InventoryProcurementView
              tab={tab} sites={sites} warehouses={warehouses}
              inventory={filterSearch(inventory, ['sku', 'materialName', 'warehouseCode'])}
              movements={movements} suppliers={suppliers}
              purchaseRequests={purchaseRequests} purchaseOrders={purchaseOrders}
              onRefresh={loadAll} notify={notify}
            />
          )}
          {tab === 'workforce' && (
            <WorkforceView
              employees={filterSearch(employees, ['employeeCode', 'fullName', 'departmentName'])}
              departments={departments} sites={sites} leaves={leaves} onRefresh={loadAll} notify={notify}
            />
          )}
          {(tab === 'safety' || tab === 'environment') && (
            <SafetyEnvironmentView
              tab={tab} sites={sites} incidents={incidents} inspections={inspections}
              correctiveActions={correctiveActions} envRecords={envRecords} onRefresh={loadAll} notify={notify}
            />
          )}
          {['transportation', 'finance', 'documents', 'reports', 'audit', 'users', 'settings'].includes(tab) && (
            <TransportFinanceAdminView
              tab={tab} sites={sites} vehicles={vehicles} dispatches={dispatches}
              expenses={expenses} budgets={budgets} invoices={invoices}
              documents={documents} auditLogs={auditLogs} users={users}
              dashboard={dashboard} onRefresh={loadAll} notify={notify}
            />
          )}
        </main>
      </div>
    </div>
  );
}
