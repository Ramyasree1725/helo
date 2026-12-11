import React from 'react';
import {
  ResponsiveContainer, BarChart, Bar, LineChart, Line, PieChart, Pie, Cell,
  XAxis, YAxis, Tooltip, CartesianGrid
} from 'recharts';

const COLORS = ['#ea580c', '#18181b', '#0284c7', '#16a34a', '#d97706', '#6366f1'];

export default function DashboardView({ data }) {
  if (!data) return <div className="panel">Loading live operational telemetry...</div>;
  const k = data.kpis || {};

  const kpiCards = [
    { label: 'Mining Sites', value: `${k.activeMiningSites ?? 0} / ${k.totalMiningSites ?? 0}`, sub: 'Active / Total Sites' },
    { label: 'Workforce Headcount', value: k.totalEmployees ?? 0, sub: 'Registered Personnel' },
    { label: 'Fleet Availability', value: `${k.availableEquipment ?? 0} / ${k.totalEquipment ?? 0}`, sub: `${k.equipmentUnderMaintenance ?? 0} in Maintenance` },
    { label: 'Monthly Production', value: `${Number(k.monthlyProductionQty ?? 0).toLocaleString()} MT`, sub: `${k.productionAchievementPct ?? 0}% of Planned` },
    { label: 'Material Stock', value: Number(k.totalMaterialInventory ?? 0).toLocaleString(), sub: `${k.pendingPurchaseRequests ?? 0} Pending PRs` },
    { label: 'Operational Expenses', value: `$${Number(k.operationalExpenses ?? 0).toLocaleString()}`, sub: 'Ledger Validated' },
    { label: 'Open Maintenance', value: k.pendingMaintenanceRequests ?? 0, sub: 'Active Work Orders' },
    { label: 'Safety & Env Status', value: `${k.openSafetyObservations ?? 0} Open`, sub: `Env: ${k.environmentalStatus ?? 'COMPLIANT'}` }
  ];

  return (
    <div>
      <div className="kpi-grid">
        {kpiCards.map((c) => (
          <div className="kpi-card" key={c.label}>
            <div className="kpi-label">{c.label}</div>
            <div className="kpi-value">{c.value}</div>
            <div className="kpi-sub">{c.sub}</div>
          </div>
        ))}
      </div>

      <div className="charts-grid">
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Monthly Production Trend (MT)</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <LineChart data={data.monthlyProduction || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Line type="monotone" dataKey="actual" stroke="#ea580c" strokeWidth={2.5} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Site-Wise Production Output</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <BarChart data={data.siteProduction || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="site" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="quantity" fill="#18181b" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Equipment Utilization % by Category</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <BarChart data={data.equipmentUtilization || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="category" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="utilization" fill="#ea580c" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Operational Expenses &amp; Workforce Split</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <PieChart>
                <Pie data={data.expensesByCategory || []} dataKey="amount" nameKey="category" outerRadius={85} label>
                  {(data.expensesByCategory || []).map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Recent System Audit Activity</h3></div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Actor</th><th>Action</th><th>Entity</th><th>Updated Details</th></tr>
            </thead>
            <tbody>
              {(data.recentActivities || []).map((a) => (
                <tr key={a.id}>
                  <td>{a.actorUsername}</td>
                  <td><span className="badge badge-orange">{a.action}</span></td>
                  <td>{a.entityType} #{a.entityId}</td>
                  <td>{a.updatedValue}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
