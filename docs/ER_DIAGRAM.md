# MINEOPS Database ER Diagram

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : grants
    MINING_SITES ||--o{ DEPARTMENTS : contains
    MINING_SITES ||--o{ RESOURCE_RECORDS : tracks
    MINERALS ||--o{ RESOURCE_RECORDS : classifies
    MINING_SITES ||--o{ PRODUCTION_RECORDS : logs
    MINERALS ||--o{ PRODUCTION_RECORDS : yields
    MINING_SITES ||--o{ EQUIPMENT : houses
    EQUIPMENT_CATEGORIES ||--o{ EQUIPMENT : categorizes
    EQUIPMENT ||--o{ MAINTENANCE_REQUESTS : triggers
    MAINTENANCE_REQUESTS ||--o{ MAINTENANCE_RECORDS : completes
    WAREHOUSES ||--o{ INVENTORY : stores
    MATERIALS ||--o{ INVENTORY : tracks
    INVENTORY ||--o{ INVENTORY_MOVEMENTS : audits
    SUPPLIERS ||--o{ PURCHASE_ORDERS : fulfills
    PURCHASE_REQUESTS ||--o{ PURCHASE_ORDERS : generates
    PURCHASE_ORDERS ||--o{ GOODS_RECEIPTS : receives
    MINING_SITES ||--o{ EMPLOYEES : employs
    EMPLOYEES ||--o{ ATTENDANCE : logs
    EMPLOYEES ||--o{ LEAVE_REQUESTS : requests
    MINING_SITES ||--o{ SAFETY_INCIDENTS : monitors
    SAFETY_INCIDENTS ||--o{ CORRECTIVE_ACTIONS : enforces
    MINING_SITES ||--o{ ENVIRONMENTAL_RECORDS : samples
    MINING_SITES ||--o{ DISPATCH_RECORDS : dispatches
    MINING_SITES ||--o{ BUDGETS : allocates
    MINING_SITES ||--o{ EXPENSES : incurs
```
