-- MINEOPS Enterprise Mining Operations ERP - MySQL 8 Relational Schema

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    assigned_site_id BIGINT NULL,
    reset_token VARCHAR(120),
    reset_token_expiry DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_users_email (email)
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE mining_sites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    site_code VARCHAR(30) NOT NULL UNIQUE,
    site_name VARCHAR(150) NOT NULL,
    site_address VARCHAR(255) NOT NULL,
    mining_category VARCHAR(80) NOT NULL,
    site_manager_name VARCHAR(120),
    registration_details VARCHAR(180),
    operational_status VARCHAR(30) NOT NULL,
    establishment_date DATE,
    contact_info VARCHAR(120),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_site_code (site_code)
);

CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    site_id BIGINT NOT NULL,
    head_name VARCHAR(120),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (site_id) REFERENCES mining_sites(id)
);

CREATE TABLE minerals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resource_code VARCHAR(40) NOT NULL UNIQUE,
    mineral_name VARCHAR(120) NOT NULL,
    mineral_category VARCHAR(80) NOT NULL,
    measurement_unit VARCHAR(30) NOT NULL,
    classification VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE resource_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mining_site_id BIGINT NOT NULL,
    mineral_id BIGINT NOT NULL,
    estimated_quantity DECIMAL(19,2) NOT NULL,
    recorded_production_qty DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    record_status VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id),
    FOREIGN KEY (mineral_id) REFERENCES minerals(id)
);

CREATE TABLE production_targets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mining_site_id BIGINT NOT NULL,
    mineral_id BIGINT NOT NULL,
    target_month VARCHAR(20) NOT NULL,
    target_quantity DECIMAL(19,2) NOT NULL,
    measurement_unit VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id),
    FOREIGN KEY (mineral_id) REFERENCES minerals(id)
);

CREATE TABLE production_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    production_ref VARCHAR(50) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    mineral_id BIGINT NOT NULL,
    production_date DATE NOT NULL,
    shift_name VARCHAR(20) NOT NULL,
    planned_quantity DECIMAL(19,2) NOT NULL,
    actual_quantity DECIMAL(19,2) NOT NULL,
    variance_quantity DECIMAL(19,2) NOT NULL,
    measurement_unit VARCHAR(30) NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    remarks VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id),
    FOREIGN KEY (mineral_id) REFERENCES minerals(id),
    INDEX idx_prod_date (production_date),
    INDEX idx_prod_site (mining_site_id)
);

CREATE TABLE equipment_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    equipment_code VARCHAR(40) NOT NULL UNIQUE,
    equipment_name VARCHAR(150) NOT NULL,
    category_id BIGINT NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100) NOT NULL UNIQUE,
    purchase_date DATE NOT NULL,
    purchase_value DECIMAL(19,2) NOT NULL,
    assigned_site_id BIGINT NOT NULL,
    current_status VARCHAR(40) NOT NULL,
    warranty_expiry DATE,
    utilization_percent DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (category_id) REFERENCES equipment_categories(id),
    FOREIGN KEY (assigned_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE maintenance_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_number VARCHAR(40) NOT NULL UNIQUE,
    equipment_id BIGINT NOT NULL,
    description VARCHAR(500) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    technician_name VARCHAR(120),
    scheduled_date DATE,
    estimated_cost DECIMAL(19,2),
    status VARCHAR(30) NOT NULL,
    requested_by VARCHAR(120),
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE maintenance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    maintenance_request_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    service_summary VARCHAR(500) NOT NULL,
    technician_name VARCHAR(120) NOT NULL,
    actual_cost DECIMAL(19,2) NOT NULL,
    completed_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (maintenance_request_id) REFERENCES maintenance_requests(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    mining_site_id BIGINT NOT NULL,
    location VARCHAR(200),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE material_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    category_id BIGINT NOT NULL,
    unit_of_measure VARCHAR(30) NOT NULL,
    unit_cost DECIMAL(19,2) NOT NULL,
    reorder_level INT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (category_id) REFERENCES material_categories(id)
);

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    warehouse_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity_on_hand INT NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_wh_mat (warehouse_id, material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE inventory_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    quantity_change INT NOT NULL,
    balance_after INT NOT NULL,
    reference_code VARCHAR(80),
    performed_by VARCHAR(120),
    notes VARCHAR(300),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (inventory_id) REFERENCES inventory(id)
);

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(30) NOT NULL UNIQUE,
    supplier_name VARCHAR(150) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(255),
    gstin VARCHAR(30) UNIQUE,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE purchase_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pr_number VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    requested_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    status VARCHAR(30) NOT NULL,
    justification VARCHAR(400),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE purchase_request_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_request_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    requested_qty INT NOT NULL,
    FOREIGN KEY (purchase_request_id) REFERENCES purchase_requests(id),
    FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    po_number VARCHAR(40) NOT NULL UNIQUE,
    purchase_request_id BIGINT NULL,
    supplier_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (purchase_request_id) REFERENCES purchase_requests(id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id)
);

CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    ordered_qty INT NOT NULL,
    received_qty INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(19,2) NOT NULL,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE goods_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_number VARCHAR(40) NOT NULL UNIQUE,
    purchase_order_id BIGINT NOT NULL,
    received_by VARCHAR(120) NOT NULL,
    received_qty_total INT NOT NULL,
    notes VARCHAR(400),
    received_at DATETIME NOT NULL,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id)
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(40) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30),
    department_id BIGINT NOT NULL,
    designation VARCHAR(100) NOT NULL,
    assigned_site_id BIGINT NOT NULL,
    joining_date DATE NOT NULL,
    employment_status VARCHAR(30) NOT NULL,
    monthly_salary DECIMAL(19,2) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (assigned_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    hours_worked DECIMAL(5,2),
    remarks VARCHAR(255),
    UNIQUE KEY uk_emp_date (employee_id, attendance_date),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    leave_type VARCHAR(40) NOT NULL,
    reason VARCHAR(300),
    status VARCHAR(30) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE shift_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    mining_site_id BIGINT NOT NULL,
    shift_date DATE NOT NULL,
    shift_name VARCHAR(20) NOT NULL,
    supervisor_name VARCHAR(120),
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE safety_incidents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    incident_code VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(800) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    status VARCHAR(40) NOT NULL,
    reported_by VARCHAR(120) NOT NULL,
    incident_date DATE NOT NULL,
    investigation_notes VARCHAR(800),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE safety_inspections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_code VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    inspector_name VARCHAR(120) NOT NULL,
    inspection_date DATE NOT NULL,
    compliance_score INT NOT NULL,
    findings VARCHAR(600),
    status VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE corrective_actions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    safety_incident_id BIGINT NULL,
    mining_site_id BIGINT NOT NULL,
    action_title VARCHAR(200) NOT NULL,
    assigned_to VARCHAR(120) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(40) NOT NULL,
    completion_notes VARCHAR(500),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (safety_incident_id) REFERENCES safety_incidents(id),
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE environmental_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_code VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    monitoring_type VARCHAR(40) NOT NULL,
    measured_value DECIMAL(12,4) NOT NULL,
    measurement_unit VARCHAR(30) NOT NULL,
    threshold_limit DECIMAL(12,4) NOT NULL,
    monitoring_date DATE NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    approval_status VARCHAR(30) NOT NULL,
    remarks VARCHAR(400),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE transport_vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_code VARCHAR(40) NOT NULL UNIQUE,
    registration_number VARCHAR(50) NOT NULL UNIQUE,
    vehicle_type VARCHAR(80) NOT NULL,
    capacity_tons DECIMAL(10,2) NOT NULL,
    assigned_site_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (assigned_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE dispatch_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dispatch_number VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    mineral_name VARCHAR(100) NOT NULL,
    quantity_tons DECIMAL(12,2) NOT NULL,
    destination VARCHAR(200) NOT NULL,
    dispatch_date DATE NOT NULL,
    transport_expense DECIMAL(19,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id),
    FOREIGN KEY (vehicle_id) REFERENCES transport_vehicles(id)
);

CREATE TABLE budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    mining_site_id BIGINT NOT NULL,
    fiscal_period VARCHAR(20) NOT NULL,
    category VARCHAR(40) NOT NULL,
    allocated_amount DECIMAL(19,2) NOT NULL,
    utilized_amount DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_code VARCHAR(40) NOT NULL UNIQUE,
    mining_site_id BIGINT NOT NULL,
    category VARCHAR(40) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(300) NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(40) NOT NULL UNIQUE,
    vendor_or_party VARCHAR(150) NOT NULL,
    mining_site_id BIGINT NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    invoice_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (mining_site_id) REFERENCES mining_sites(id)
);

CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_code VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    associated_entity_type VARCHAR(50) NOT NULL,
    associated_entity_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    version_number INT NOT NULL DEFAULT 1,
    expiry_date DATE,
    status VARCHAR(30) NOT NULL,
    uploaded_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT,
    actor_username VARCHAR(150) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80),
    previous_value VARCHAR(500),
    updated_value VARCHAR(500),
    ip_address VARCHAR(64),
    created_at DATETIME NOT NULL,
    INDEX idx_audit_entity (entity_type, created_at)
);
