package com.mineops.config;

import com.mineops.entity.*;
import com.mineops.enums.*;
import com.mineops.repository.FinanceAuditRepositories.*;
import com.mineops.repository.IdentityRepositories.*;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.repository.SupplyChainRepositories.*;
import com.mineops.repository.WorkforceComplianceRepositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class MineOpsDataSeeder implements CommandLineRunner {
    private final RoleRepo roleRepo;
    private final UserRepo userRepo;
    private final MiningSiteRepo siteRepo;
    private final DepartmentRepo departmentRepo;
    private final MineralRepo mineralRepo;
    private final ResourceRecordRepo resourceRepo;
    private final ProductionTargetRepo targetRepo;
    private final ProductionRecordRepo productionRepo;
    private final EquipmentCategoryRepo eqCatRepo;
    private final EquipmentRepo equipmentRepo;
    private final MaintenanceRequestRepo maintReqRepo;
    private final WarehouseRepo warehouseRepo;
    private final MaterialCategoryRepo matCatRepo;
    private final MaterialRepo materialRepo;
    private final InventoryRepo inventoryRepo;
    private final InventoryMovementRepo movementRepo;
    private final SupplierRepo supplierRepo;
    private final PurchaseRequestRepo prRepo;
    private final PurchaseOrderRepo poRepo;
    private final GoodsReceiptRepo grnRepo;
    private final EmployeeRepo employeeRepo;
    private final AttendanceRepo attendanceRepo;
    private final LeaveRequestRepo leaveRepo;
    private final ShiftRecordRepo shiftRepo;
    private final SafetyIncidentRepo incidentRepo;
    private final SafetyInspectionRepo inspectionRepo;
    private final CorrectiveActionRepo actionRepo;
    private final EnvironmentalRecordRepo envRepo;
    private final TransportVehicleRepo vehicleRepo;
    private final DispatchRecordRepo dispatchRepo;
    private final BudgetRepo budgetRepo;
    private final ExpenseRepo expenseRepo;
    private final InvoiceRepo invoiceRepo;
    private final DocumentRepo documentRepo;
    private final AuditLogRepo auditLogRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepo.count() > 0) return;

        // 1. Roles & 3 Sites
        Map<RoleType, RoleEntity> roles = new EnumMap<>(RoleType.class);
        for (RoleType rt : RoleType.values()) {
            roles.put(rt, roleRepo.save(RoleEntity.builder().name(rt).description("MineOps Role " + rt.name()).build()));
        }

        List<MiningSiteEntity> sites = List.of(
            siteRepo.save(MiningSiteEntity.builder().siteCode("SITE-IR-01").siteName("IronRidge Open Pit").siteAddress("Bellary Mineral Belt, Sector 4").miningCategory("IRON_ORE").siteManagerName("Vikram Singh").registrationDetails("REG-MIN-2018-01").operationalStatus(SiteStatus.ACTIVE).establishmentDate(LocalDate.of(2018, 4, 15)).contactInfo("+91-80-4100-1001").build()),
            siteRepo.save(MiningSiteEntity.builder().siteCode("SITE-CU-02").siteName("CopperCreek Basin").siteAddress("Khetri Copper Zone, North Block").miningCategory("COPPER_ORE").siteManagerName("Ananya Rao").registrationDetails("REG-MIN-2020-07").operationalStatus(SiteStatus.ACTIVE).establishmentDate(LocalDate.of(2020, 9, 10)).contactInfo("+91-141-290-2002").build()),
            siteRepo.save(MiningSiteEntity.builder().siteCode("SITE-CO-03").siteName("CoalValley Block B").siteAddress("Talcher Basin, East Quarry").miningCategory("THERMAL_COAL").siteManagerName("Rohan Verma").registrationDetails("REG-MIN-2022-11").operationalStatus(SiteStatus.ACTIVE).establishmentDate(LocalDate.of(2022, 1, 20)).contactInfo("+91-674-330-3003").build())
        );

        String hash = passwordEncoder.encode("MineOps@1234");
        createUser("Super Admin", "superadmin@mineops.demo", hash, roles.get(RoleType.SUPER_ADMIN), null);
        createUser("Mine Manager", "minemanager@mineops.demo", hash, roles.get(RoleType.MINE_MANAGER), null);
        createUser("Production Manager", "production@mineops.demo", hash, roles.get(RoleType.PRODUCTION_MANAGER), null);
        createUser("Equipment Manager", "equipment@mineops.demo", hash, roles.get(RoleType.EQUIPMENT_MANAGER), null);
        createUser("Inventory Manager", "inventory@mineops.demo", hash, roles.get(RoleType.INVENTORY_MANAGER), null);
        createUser("HR Manager", "hr@mineops.demo", hash, roles.get(RoleType.HR_MANAGER), null);
        createUser("Safety Officer", "safety@mineops.demo", hash, roles.get(RoleType.SAFETY_OFFICER), null);
        createUser("Finance Manager", "finance@mineops.demo", hash, roles.get(RoleType.FINANCE_MANAGER), null);
        createUser("Site Staff (IronRidge)", "staff@mineops.demo", hash, roles.get(RoleType.SITE_STAFF), sites.get(0).getId());

        // 2. 5 Departments
        List<DepartmentEntity> depts = List.of(
            departmentRepo.save(DepartmentEntity.builder().code("DEPT-PROD").name("Mining & Extraction Ops").site(sites.get(0)).headName("K. Menon").build()),
            departmentRepo.save(DepartmentEntity.builder().code("DEPT-FLEET").name("Heavy Fleet Engineering").site(sites.get(0)).headName("S. Nair").build()),
            departmentRepo.save(DepartmentEntity.builder().code("DEPT-SCM").name("Stores & Procurement").site(sites.get(1)).headName("P. Kulkarni").build()),
            departmentRepo.save(DepartmentEntity.builder().code("DEPT-EHS").name("Safety & Environment").site(sites.get(1)).headName("D. Chatterjee").build()),
            departmentRepo.save(DepartmentEntity.builder().code("DEPT-FIN").name("Workforce & Finance").site(sites.get(2)).headName("R. Iyer").build())
        );

        // 3. 10 Mineral Records & Resource Allocations
        String[][] minData = {
            {"MIN-HEM", "Hematite Iron Ore", "Ferrous Metallic", "MT", "METALLIC"},
            {"MIN-MAG", "Magnetite Iron Ore", "Ferrous Metallic", "MT", "METALLIC"},
            {"MIN-CHAL", "Chalcopyrite Copper", "Base Metallic", "MT", "METALLIC"},
            {"MIN-BIT", "Bituminous Thermal Coal", "Energy Mineral", "MT", "ENERGY"},
            {"MIN-BAX", "Metallurgical Bauxite", "Light Metal Ore", "MT", "METALLIC"},
            {"MIN-LIM", "Industrial Limestone", "Flux Stone", "MT", "INDUSTRIAL"},
            {"MIN-MAN", "Pyrolusite Manganese", "Alloy Ore", "MT", "METALLIC"},
            {"MIN-CHR", "Chromite Concentrate", "Alloy Ore", "MT", "METALLIC"},
            {"MIN-DOL", "Refractory Dolomite", "Flux Mineral", "MT", "NON_METALLIC"},
            {"MIN-SIL", "High-Purity Silica", "Industrial Sand", "MT", "INDUSTRIAL"}
        };
        List<MineralEntity> minerals = new ArrayList<>();
        for (int i = 0; i < minData.length; i++) {
            String[] m = minData[i];
            MineralEntity min = mineralRepo.save(MineralEntity.builder()
                .resourceCode(m[0]).mineralName(m[1]).mineralCategory(m[2]).measurementUnit(m[3])
                .classification(MineralClassification.valueOf(m[4])).build());
            minerals.add(min);
            resourceRepo.save(ResourceRecordEntity.builder()
                .miningSite(sites.get(i % 3)).mineral(min)
                .estimatedQuantity(BigDecimal.valueOf(450000 + i * 25000L))
                .recordedProductionQty(BigDecimal.valueOf(12500 + i * 1100L))
                .recordStatus("ACTIVE_RESERVE").build());
        }

        // 4. Equipment Categories & 30 Equipment Records
        String[] eqCats = {"Excavators", "Haul trucks", "Loaders", "Drilling equipment", "Crushing equipment", "Conveyors", "Support vehicles"};
        List<EquipmentCategoryEntity> catEntities = Arrays.stream(eqCats)
            .map(n -> eqCatRepo.save(EquipmentCategoryEntity.builder().name(n).description("Mining fleet: " + n).build()))
            .toList();
        List<EquipmentEntity> equipmentList = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            EquipmentStatus st = i % 7 == 0 ? EquipmentStatus.UNDER_MAINTENANCE : (i % 3 == 0 ? EquipmentStatus.IN_OPERATION : EquipmentStatus.AVAILABLE);
            equipmentList.add(equipmentRepo.save(EquipmentEntity.builder()
                .equipmentCode(String.format("EQ-%03d", i))
                .equipmentName(eqCats[(i - 1) % eqCats.length] + " Unit " + i)
                .category(catEntities.get((i - 1) % catEntities.size()))
                .manufacturer(i % 2 == 0 ? "Caterpillar" : "Komatsu")
                .model("M-" + (400 + i * 5))
                .serialNumber(String.format("SN-MINE-%05d", 10000 + i))
                .purchaseDate(LocalDate.now().minusMonths(6 + i))
                .purchaseValue(BigDecimal.valueOf(185000 + (long) i * 12000))
                .assignedSite(sites.get((i - 1) % 3))
                .currentStatus(st)
                .warrantyExpiry(LocalDate.now().plusMonths(18))
                .utilizationPercent(BigDecimal.valueOf(68 + (i % 27)))
                .build()));
        }

        // 5. 15 Maintenance Records & Requests
        for (int i = 1; i <= 15; i++) {
            MaintenanceStatus ms = i <= 6 ? MaintenanceStatus.COMPLETED : (i <= 10 ? MaintenanceStatus.IN_PROGRESS : MaintenanceStatus.REQUESTED);
            maintReqRepo.save(MaintenanceRequestEntity.builder()
                .requestNumber(String.format("MNT-2026-%03d", i))
                .equipment(equipmentList.get(i - 1))
                .description("Scheduled hydraulic & powertrain inspection package #" + i)
                .priority(i % 4 == 0 ? MaintenancePriority.HIGH : MaintenancePriority.MEDIUM)
                .technicianName("Tech Lead " + ((i % 4) + 1))
                .scheduledDate(LocalDate.now().plusDays(i - 5))
                .estimatedCost(BigDecimal.valueOf(1200 + i * 180L))
                .status(ms)
                .requestedBy("equipment@mineops.demo")
                .approvedBy(ms == MaintenanceStatus.COMPLETED ? "minemanager@mineops.demo" : null)
                .build());
        }

        // 6. 3 Warehouses, 5 Material Categories, 50 Materials & Opening Inventory
        List<WarehouseEntity> warehouses = List.of(
            warehouseRepo.save(WarehouseEntity.builder().code("WH-IR-01").name("IronRidge Central Store").miningSite(sites.get(0)).location("Sector 4 Yard").build()),
            warehouseRepo.save(WarehouseEntity.builder().code("WH-CU-02").name("CopperCreek Spare Hub").miningSite(sites.get(1)).location("North Depot").build()),
            warehouseRepo.save(WarehouseEntity.builder().code("WH-CO-03").name("CoalValley Depot").miningSite(sites.get(2)).location("East Gate").build())
        );
        String[] matCats = {"Spare parts", "Safety equipment", "General supplies", "Maintenance materials", "Office supplies"};
        List<MaterialCategoryEntity> mCats = Arrays.stream(matCats)
            .map(n -> matCatRepo.save(MaterialCategoryEntity.builder().name(n).description("Mining consumable: " + n).build()))
            .toList();
        List<MaterialEntity> materials = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            MaterialEntity mat = materialRepo.save(MaterialEntity.builder()
                .sku(String.format("MAT-%04d", i))
                .name(matCats[(i - 1) % matCats.length] + " Item #" + i)
                .category(mCats.get((i - 1) % mCats.size()))
                .unitOfMeasure(i % 3 == 0 ? "Liters" : (i % 2 == 0 ? "Sets" : "Units"))
                .unitCost(BigDecimal.valueOf(45 + i * 9L))
                .reorderLevel(15)
                .build());
            materials.add(mat);
            int qty = i % 10 == 0 ? 10 : (35 + i * 2);
            InventoryEntity inv = inventoryRepo.save(InventoryEntity.builder()
                .warehouse(warehouses.get((i - 1) % 3))
                .material(mat)
                .quantityOnHand(qty)
                .build());
            movementRepo.save(InventoryMovementEntity.builder()
                .inventory(inv).movementType(StockMovementType.GOODS_RECEIPT)
                .quantityChange(qty).balanceAfter(qty).referenceCode("OPENING-BAL")
                .performedBy("inventory@mineops.demo").notes("Opening seeded stock").build());
        }

        // 7. 20 Suppliers & 10 Purchase Orders + PRs
        List<SupplierEntity> suppliers = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            suppliers.add(supplierRepo.save(SupplierEntity.builder()
                .supplierCode(String.format("SUP-%03d", i))
                .supplierName("Vendor Rep " + i)
                .companyName("Apex Mining Industrial Supplies " + i + " Pvt Ltd")
                .contactPerson("Contact Person " + i)
                .email("vendor" + i + "@mineops-partner.demo")
                .phone(String.format("+91-98100-%05d", 10000 + i))
                .address("Industrial Estate Phase " + ((i % 4) + 1))
                .gstin(String.format("29ABCDE%04dF1Z%d", 1000 + i, i % 9))
                .status("ACTIVE")
                .build()));
        }
        for (int i = 1; i <= 10; i++) {
            PurchaseRequestEntity pr = prRepo.save(PurchaseRequestEntity.builder()
                .prNumber(String.format("PR-2026-%03d", i))
                .miningSite(sites.get((i - 1) % 3))
                .requestedBy("inventory@mineops.demo")
                .approvedBy(i <= 7 ? "minemanager@mineops.demo" : null)
                .status(i <= 7 ? PurchaseRequestStatus.APPROVED : PurchaseRequestStatus.SUBMITTED)
                .justification("Quarterly stock replenishment batch " + i)
                .build());

            MaterialEntity m = materials.get(i - 1);
            int qty = 20 + i * 2;
            PurchaseOrderStatus poStatus = i <= 4 ? PurchaseOrderStatus.RECEIVED : (i <= 7 ? PurchaseOrderStatus.ORDERED : PurchaseOrderStatus.SUBMITTED);
            PurchaseOrderEntity po = PurchaseOrderEntity.builder()
                .poNumber(String.format("PO-2026-%03d", i))
                .purchaseRequest(pr)
                .supplier(suppliers.get(i - 1))
                .warehouse(warehouses.get((i - 1) % 3))
                .status(poStatus)
                .totalAmount(m.getUnitCost().multiply(BigDecimal.valueOf(qty)))
                .approvedBy(poStatus == PurchaseOrderStatus.SUBMITTED ? null : "finance@mineops.demo")
                .build();
            po.getItems().add(PurchaseOrderItemEntity.builder()
                .purchaseOrder(po).material(m).orderedQty(qty)
                .receivedQty(poStatus == PurchaseOrderStatus.RECEIVED ? qty : 0)
                .unitPrice(m.getUnitCost()).build());
            PurchaseOrderEntity savedPo = poRepo.save(po);
            if (poStatus == PurchaseOrderStatus.RECEIVED) {
                grnRepo.save(GoodsReceiptEntity.builder()
                    .grnNumber(String.format("GRN-2026-%03d", i))
                    .purchaseOrder(savedPo).receivedBy("inventory@mineops.demo")
                    .receivedQtyTotal(qty).notes("Verified seeded receipt").build());
            }
        }

        // 8. 50 Employees + Attendance + Leaves + Shifts
        List<EmployeeEntity> employees = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            EmployeeEntity emp = employeeRepo.save(EmployeeEntity.builder()
                .employeeCode(String.format("EMP-%04d", i))
                .fullName("MineOps Staff Member " + i)
                .email("emp" + i + "@mineops.demo")
                .phone(String.format("+91-99001-%05d", 20000 + i))
                .department(depts.get((i - 1) % depts.size()))
                .designation(i % 5 == 0 ? "Shift Supervisor" : (i % 3 == 0 ? "Fleet Technician" : "Operations Specialist"))
                .assignedSite(sites.get((i - 1) % 3))
                .joiningDate(LocalDate.now().minusDays(90 + i * 5L))
                .employmentStatus(EmploymentStatus.ACTIVE)
                .monthlySalary(BigDecimal.valueOf(3200 + (i % 6) * 550L))
                .build());
            employees.add(emp);
            if (i <= 10) {
                attendanceRepo.save(AttendanceEntity.builder().employee(emp).attendanceDate(LocalDate.now()).status("PRESENT").hoursWorked(BigDecimal.valueOf(8.0)).remarks("On shift").build());
                shiftRepo.save(ShiftRecordEntity.builder().employee(emp).miningSite(emp.getAssignedSite()).shiftDate(LocalDate.now()).shiftName(i % 2 == 0 ? "DAY_SHIFT" : "NIGHT_SHIFT").supervisorName("Shift Supervisor 1").build());
            }
        }
        leaveRepo.save(LeaveRequestEntity.builder().employee(employees.get(0)).startDate(LocalDate.now().plusDays(3)).endDate(LocalDate.now().plusDays(5)).leaveType("ANNUAL").reason("Family travel").status(LeaveStatus.PENDING).build());

        // 9. 30 Production Records & Targets
        for (int sIdx = 0; sIdx < 3; sIdx++) {
            targetRepo.save(ProductionTargetEntity.builder()
                .miningSite(sites.get(sIdx)).mineral(minerals.get(sIdx))
                .targetMonth("2026-12").targetQuantity(BigDecimal.valueOf(45000)).measurementUnit("MT").build());
        }
        for (int i = 1; i <= 30; i++) {
            BigDecimal planned = BigDecimal.valueOf(1200 + (i % 5) * 150L);
            BigDecimal actual = BigDecimal.valueOf(1150 + (i % 6) * 160L);
            productionRepo.save(ProductionRecordEntity.builder()
                .productionRef(String.format("PROD-2026-%03d", i))
                .miningSite(sites.get((i - 1) % 3))
                .mineral(minerals.get((i - 1) % 3))
                .productionDate(LocalDate.now().minusDays(30 - i))
                .shiftName(i % 2 == 0 ? "MORNING" : "EVENING")
                .plannedQuantity(planned)
                .actualQuantity(actual)
                .varianceQuantity(actual.subtract(planned))
                .measurementUnit("MT")
                .recordedBy("production@mineops.demo")
                .approvedBy(i <= 24 ? "minemanager@mineops.demo" : null)
                .remarks("Shift tonnage dispatch verified")
                .status(i <= 24 ? ProductionStatus.APPROVED : ProductionStatus.SUBMITTED)
                .build());
        }

        // 10. Safety Incidents, Inspections, Corrective Actions & Environmental Monitoring
        SafetyIncidentEntity inc1 = incidentRepo.save(SafetyIncidentEntity.builder()
            .incidentCode("INC-2026-001").miningSite(sites.get(0))
            .title("Haul Road Visibility Dust Notice")
            .description("Elevated dry haul road dust observed near Weighbridge Gate B; water sprinkler sweep initiated.")
            .severity(IncidentSeverity.MEDIUM).status(IncidentStatus.UNDER_REVIEW)
            .reportedBy("safety@mineops.demo").incidentDate(LocalDate.now().minusDays(2))
            .investigationNotes("Assigned additional water bowser schedule").build());
        SafetyIncidentEntity inc2 = incidentRepo.save(SafetyIncidentEntity.builder()
            .incidentCode("INC-2026-002").miningSite(sites.get(1))
            .title("Workshop PPE Checklist Audit Observation")
            .description("Routine compliance check identified missing reflective vests in bay 3 storage locker.")
            .severity(IncidentSeverity.LOW).status(IncidentStatus.RESOLVED)
            .reportedBy("safety@mineops.demo").incidentDate(LocalDate.now().minusDays(6))
            .investigationNotes("Restocked PPE locker and logged sign-off").build());

        inspectionRepo.save(SafetyInspectionEntity.builder().inspectionCode("INSP-2026-001").miningSite(sites.get(0)).inspectorName("D. Chatterjee").inspectionDate(LocalDate.now().minusDays(1)).complianceScore(94).findings("All fire suppression tags and signage verified").status("PASSED").build());
        inspectionRepo.save(SafetyInspectionEntity.builder().inspectionCode("INSP-2026-002").miningSite(sites.get(1)).inspectorName("D. Chatterjee").inspectionDate(LocalDate.now().minusDays(4)).complianceScore(91).findings("Perimeter fencing integrity verified").status("PASSED").build());
        actionRepo.save(CorrectiveActionEntity.builder().safetyIncident(inc1).miningSite(sites.get(0)).actionTitle("Schedule hourly haul-road dust suppression misting").assignedTo("Site Supervisor 1").dueDate(LocalDate.now().plusDays(2)).status("OPEN").build());
        actionRepo.save(CorrectiveActionEntity.builder().safetyIncident(inc2).miningSite(sites.get(1)).actionTitle("Replenish Bay 3 safety vest cabinet").assignedTo("Stores Lead").dueDate(LocalDate.now().minusDays(2)).status("COMPLETED").completionNotes("25 vests issued").build());

        envRepo.save(EnvironmentalRecordEntity.builder().recordCode("ENV-2026-001").miningSite(sites.get(0)).monitoringType(EnvMonitoringType.AIR_QUALITY).measuredValue(BigDecimal.valueOf(62.4)).measurementUnit("ug/m3").thresholdLimit(BigDecimal.valueOf(100.0)).monitoringDate(LocalDate.now().minusDays(1)).recordedBy("safety@mineops.demo").approvedBy("safety@mineops.demo").approvalStatus(EnvApprovalStatus.COMPLIANT_APPROVED).remarks("PM10 within regulatory threshold").build());
        envRepo.save(EnvironmentalRecordEntity.builder().recordCode("ENV-2026-002").miningSite(sites.get(1)).monitoringType(EnvMonitoringType.WATER_QUALITY).measuredValue(BigDecimal.valueOf(7.15)).measurementUnit("pH").thresholdLimit(BigDecimal.valueOf(8.5)).monitoringDate(LocalDate.now().minusDays(1)).recordedBy("safety@mineops.demo").approvedBy("safety@mineops.demo").approvalStatus(EnvApprovalStatus.COMPLIANT_APPROVED).remarks("Settling pond effluent nominal").build());
        envRepo.save(EnvironmentalRecordEntity.builder().recordCode("ENV-2026-003").miningSite(sites.get(2)).monitoringType(EnvMonitoringType.NOISE_LEVEL).measuredValue(BigDecimal.valueOf(68.0)).measurementUnit("dBA").thresholdLimit(BigDecimal.valueOf(75.0)).monitoringDate(LocalDate.now()).recordedBy("safety@mineops.demo").approvalStatus(EnvApprovalStatus.PENDING_REVIEW).remarks("Perimeter acoustic reading").build());

        // 11. Transport, Dispatches, Budgets, Expenses, Invoices, Documents & Audit Logs
        TransportVehicleEntity v1 = vehicleRepo.save(TransportVehicleEntity.builder().vehicleCode("TRK-501").registrationNumber("KA-34-MN-5011").vehicleType("35T Ore Dumper").capacityTons(BigDecimal.valueOf(35.0)).assignedSite(sites.get(0)).status("IN_TRANSIT").build());
        TransportVehicleEntity v2 = vehicleRepo.save(TransportVehicleEntity.builder().vehicleCode("TRK-502").registrationNumber("RJ-18-CU-8820").vehicleType("40T Bulk Carrier").capacityTons(BigDecimal.valueOf(40.0)).assignedSite(sites.get(1)).status("AVAILABLE").build());
        dispatchRepo.save(DispatchRecordEntity.builder().dispatchNumber("DSP-2026-001").miningSite(sites.get(0)).vehicle(v1).mineralName("Hematite Iron Ore").quantityTons(BigDecimal.valueOf(34.5)).destination("JSW Steel Rail Siding").dispatchDate(LocalDate.now()).transportExpense(BigDecimal.valueOf(1850.00)).status(DispatchStatus.IN_TRANSIT).build());
        dispatchRepo.save(DispatchRecordEntity.builder().dispatchNumber("DSP-2026-002").miningSite(sites.get(1)).vehicle(v2).mineralName("Chalcopyrite Copper").quantityTons(BigDecimal.valueOf(38.0)).destination("Smelter Complex East").dispatchDate(LocalDate.now().minusDays(1)).transportExpense(BigDecimal.valueOf(2150.00)).status(DispatchStatus.DELIVERED).build());

        for (MiningSiteEntity site : sites) {
            budgetRepo.save(BudgetEntity.builder().miningSite(site).fiscalPeriod("FY2026-Q4").category(ExpenseCategory.MAINTENANCE).allocatedAmount(BigDecimal.valueOf(125000)).utilizedAmount(BigDecimal.valueOf(34500)).build());
            budgetRepo.save(BudgetEntity.builder().miningSite(site).fiscalPeriod("FY2026-Q4").category(ExpenseCategory.PROCUREMENT).allocatedAmount(BigDecimal.valueOf(240000)).utilizedAmount(BigDecimal.valueOf(89000)).build());
            budgetRepo.save(BudgetEntity.builder().miningSite(site).fiscalPeriod("FY2026-Q4").category(ExpenseCategory.WORKFORCE).allocatedAmount(BigDecimal.valueOf(310000)).utilizedAmount(BigDecimal.valueOf(175000)).build());
        }
        expenseRepo.save(ExpenseEntity.builder().expenseCode("EXP-2026-001").miningSite(sites.get(0)).category(ExpenseCategory.MAINTENANCE).amount(BigDecimal.valueOf(14250.00)).expenseDate(LocalDate.now().minusDays(2)).description("Quarterly hydraulic pump overhaul fleet block").recordedBy("finance@mineops.demo").build());
        expenseRepo.save(ExpenseEntity.builder().expenseCode("EXP-2026-002").miningSite(sites.get(1)).category(ExpenseCategory.PROCUREMENT).amount(BigDecimal.valueOf(28900.00)).expenseDate(LocalDate.now().minusDays(3)).description("Bulk PPE & conveyor idlers purchase").recordedBy("finance@mineops.demo").build());
        expenseRepo.save(ExpenseEntity.builder().expenseCode("EXP-2026-003").miningSite(sites.get(2)).category(ExpenseCategory.TRANSPORTATION).amount(BigDecimal.valueOf(9600.00)).expenseDate(LocalDate.now().minusDays(1)).description("Railhead mineral haulage contractor batch").recordedBy("finance@mineops.demo").build());

        invoiceRepo.save(InvoiceEntity.builder().invoiceNumber("INV-2026-101").vendorOrParty("Apex Mining Industrial Supplies 1 Pvt Ltd").miningSite(sites.get(0)).amount(BigDecimal.valueOf(28900.00)).invoiceDate(LocalDate.now().minusDays(5)).dueDate(LocalDate.now().plusDays(25)).status(InvoiceStatus.APPROVED).build());
        invoiceRepo.save(InvoiceEntity.builder().invoiceNumber("INV-2026-102").vendorOrParty("Heavy Fleet Maintenance Services").miningSite(sites.get(1)).amount(BigDecimal.valueOf(14250.00)).invoiceDate(LocalDate.now().minusDays(8)).dueDate(LocalDate.now().plusDays(20)).status(InvoiceStatus.PAID).build());

        documentRepo.save(DocumentEntity.builder().documentCode("DOC-2026-01").title("IronRidge Environmental Clearance Permit").category(DocumentCategory.SITE_PERMIT).associatedEntityType("MINING_SITE").associatedEntityId(sites.get(0).getId()).fileName("ironridge_env_permit_v2.pdf").versionNumber(2).expiryDate(LocalDate.now().plusMonths(11)).status(DocumentStatus.APPROVED).uploadedBy("safety@mineops.demo").approvedBy("superadmin@mineops.demo").build());
        documentRepo.save(DocumentEntity.builder().documentCode("DOC-2026-02").title("CAT Excavator Fleet Warranty Dossier").category(DocumentCategory.EQUIPMENT_WARRANTY).associatedEntityType("EQUIPMENT").associatedEntityId(equipmentList.get(0).getId()).fileName("cat_fleet_warranty.pdf").versionNumber(1).expiryDate(LocalDate.now().plusMonths(18)).status(DocumentStatus.APPROVED).uploadedBy("equipment@mineops.demo").approvedBy("minemanager@mineops.demo").build());

        auditLogRepo.save(AuditLogEntity.builder().actorUsername("system@mineops.demo").action("INITIAL_SEED").entityType("SYSTEM").entityId("MINEOPS").updatedValue("Seeded 3 sites, 9 roles, 50 employees, 50 materials, 30 equipment, 30 production records").ipAddress("127.0.0.1").build());
        System.out.println("[MINEOPS Seed] Seeded 9 role accounts, 3 sites, 5 depts, 10 minerals, 30 equipment, 50 employees, 20 suppliers, 50 materials, 30 production records, 15 maintenance, 10 POs.");
    }

    private void createUser(String fullName, String email, String hash, RoleEntity role, Long siteId) {
        userRepo.save(UserEntity.builder()
            .fullName(fullName).email(email).passwordHash(hash).active(true)
            .assignedSiteId(siteId).roles(Set.of(role)).build());
    }
}
