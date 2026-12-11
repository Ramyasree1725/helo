# MINEOPS System Architecture

```mermaid
flowchart LR
    UI["React.js + Vite SPA (:5186)"] -->|/api/v1 HTTP + Bearer JWT| SEC["Spring Security + JWT Filter"]
    SEC --> CTRL["Versioned REST Controllers (/api/v1/*)"]
    CTRL --> VAL["Bean Validation + Role/Site Guards"]
    VAL --> SVC["@Transactional Business Services"]
    SVC --> MAP["DTO Mappers & Optimistic Locking (@Version)"]
    MAP --> REPO["Spring Data JPA Repositories"]
    REPO --> DB[("MySQL 8 / Dev H2 Engine")]
    SVC --> AUD["Immutable Audit Log Engine"]
```

## Security & Authorization Layers
1. **Stateless JWT Filter:** Validates HS512 bearer tokens on every protected route.
2. **Backend Method & Endpoint RBAC:** `@PreAuthorize` guards across all 9 enterprise roles (`SUPER_ADMIN` through `SITE_STAFF`).
3. **Site-Scoped Access & Immutable Records:** Closed production records, approved financial ledgers, resolved safety incidents, and audit logs cannot be mutated retroactively.
