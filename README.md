# MINEOPS — Enterprise Mining Operations ERP

Production-oriented full-stack **Mining Operations Enterprise Resource Planning (ERP)** platform built with **Java 17+ / Spring Boot 3.4**, **Spring Security + JWT**, **MySQL 8 / H2**, and **React.js / Vite / Recharts**.

> **Operational Scope & Safety Notice:** MINEOPS is an administrative, operational, inventory, workforce, environmental, and financial management ERP platform. It intentionally omits any physical excavation, blasting, or hazardous operational procedures; operational safety decisions remain with qualified safety professionals.

## Port & Environment Defaults
- **Frontend UI (Vite Dev Server):** `http://localhost:5186`
- **Backend REST API:** `http://localhost:8098/api/v1`
- **Swagger / OpenAPI Docs:** `http://localhost:8098/swagger-ui.html`
- **Database:** Embedded MySQL-compatible H2 in default dev mode; MySQL `8.0` via `docker-compose.yml` or `--spring.profiles.active=mysql`.

## 9 Demo Role Accounts (Password: `MineOps@1234`)
| Role | Email | Key Responsibilities |
| :--- | :--- | :--- |
| `SUPER_ADMIN` | `superadmin@mineops.demo` | Full platform access, users, sites, configs, global analytics |
| `MINE_MANAGER` | `minemanager@mineops.demo` | Mining sites, production approvals, operational oversight |
| `PRODUCTION_MANAGER` | `production@mineops.demo` | Daily/shift production targets, variance & reporting |
| `EQUIPMENT_MANAGER` | `equipment@mineops.demo` | Fleet registry, availability, maintenance scheduling |
| `INVENTORY_MANAGER` | `inventory@mineops.demo` | Warehouses, stock ledger, suppliers, procurement PR/PO/GRN |
| `HR_MANAGER` | `hr@mineops.demo` | Employees, departments, attendance, leaves, shifts |
| `SAFETY_OFFICER` | `safety@mineops.demo` | Safety inspections, incidents, corrective actions, env oversight |
| `FINANCE_MANAGER` | `finance@mineops.demo` | `BigDecimal` expenses, site budgets, invoices, financial reports |
| `SITE_STAFF` | `staff@mineops.demo` | Assigned site records, production entry, maintenance requests |

## Quick Start (Local Development)

### Backend
```bash
cd backend
mvn test
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm test
npm run dev
```

### Docker Compose (MySQL 8 + Spring Boot + React)
```bash
docker compose up --build
```
