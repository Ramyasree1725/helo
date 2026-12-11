package com.mineops.repository;

import com.mineops.entity.*;
import com.mineops.enums.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public class FinanceAuditRepositories {
    public interface TransportVehicleRepo extends JpaRepository<TransportVehicleEntity, Long> {
        boolean existsByVehicleCode(String vehicleCode);
    }

    public interface DispatchRecordRepo extends JpaRepository<DispatchRecordEntity, Long> {
        List<DispatchRecordEntity> findByMiningSiteId(Long siteId);
    }

    public interface BudgetRepo extends JpaRepository<BudgetEntity, Long> {
        Optional<BudgetEntity> findFirstByMiningSiteIdAndCategoryOrderByIdDesc(Long siteId, ExpenseCategory category);
        List<BudgetEntity> findByMiningSiteId(Long siteId);
    }

    public interface ExpenseRepo extends JpaRepository<ExpenseEntity, Long> {
        List<ExpenseEntity> findByMiningSiteId(Long siteId);
    }

    public interface InvoiceRepo extends JpaRepository<InvoiceEntity, Long> {
        List<InvoiceEntity> findByMiningSiteId(Long siteId);
    }

    public interface DocumentRepo extends JpaRepository<DocumentEntity, Long> {
        boolean existsByDocumentCode(String documentCode);
    }

    public interface AuditLogRepo extends JpaRepository<AuditLogEntity, Long> {
        List<AuditLogEntity> findTop150ByOrderByCreatedAtDesc();
    }
}
