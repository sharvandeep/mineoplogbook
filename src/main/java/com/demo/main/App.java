package com.demo.main;

import java.util.List;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.demo.entity.*;

import com.demo.util.HibernateUtil;

//2400032427

public class App {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\n===== MineOps Lite : Full Menu (22 options) =====");

            // CRUD + helpers
            System.out.println("1. Register Mine Site");
            System.out.println("2. View All Mine Sites");
            System.out.println("3. Update Mine Status");

            System.out.println("4. Register Equipment");
            System.out.println("5. Transfer Equipment Between Mines");
            System.out.println("6. View Equipment by MineId");

            System.out.println("7. Register Worker");
            System.out.println("8. View Workers by MineId");

            System.out.println("9. Create Shift Log");
            System.out.println("10. View Shift Logs by MineId");

            System.out.println("11. Record Daily Production");
            System.out.println("12. View Production by MineId");

            System.out.println("13. Record Equipment Usage");
            System.out.println("14. View Equipment Usage by MineId");

            System.out.println("15. Report Safety Incident");
            System.out.println("16. Close Safety Incident");
            System.out.println("17. View Safety Incidents by MineId");

            // HQL reports
            System.out.println("18. Monthly Production Ranking (RPT-01)");
            System.out.println("19. Production with Mine Names (RPT-02)");
            System.out.println("20. Safety Severity Heatmap (RPT-05)");
            System.out.println("21. Equipment Breakdown Leaderboard (RPT-08)");
            System.out.println("22. Bulk Maintenance Update (RPT-12)");

            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: registerMineSite(sc); break;
                case 2: viewMineSites(); break;
                case 3: updateMineStatus(sc); break;

                case 4: insertEquipment(sc); break;
                case 5: transferEquipment(sc); break;
                case 6: viewEquipmentByMine(sc); break;

                case 7: insertWorker(sc); break;
                case 8: viewWorkersByMine(sc); break;

                case 9: insertShiftLog(sc); break;
                case 10: viewShiftLogsByMine(sc); break;

                case 11: insertProductionLog(sc); break;
                case 12: viewProductionByMine(sc); break;

                case 13: insertEquipmentUsage(sc); break;
                case 14: viewEquipmentUsageByMine(sc); break;

                case 15: insertSafetyIncident(sc); break;
                case 16: closeIncident(sc); break;
                case 17: viewSafetyIncidentsByMine(sc); break;

                case 18: monthlyProductionRanking(sc); break;
                case 19: productionWithMineNames(sc); break;
                case 20: safetySeverityHeatmap(sc); break;
                case 21: equipmentBreakdownLeaderboard(sc); break;
                case 22: bulkMaintenanceUpdate(sc); break;

                case 0: System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice");
            }

        } while (choice != 0);

        sc.close();
    }

    // ================= MineSite =================
    static void registerMineSite(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter Mine ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (s.get(MineSite.class, id) != null) {
            System.out.println("ERROR: Mine ID already exists");
            s.close();
            return;
        }

        MineSite m = new MineSite();
        m.setMineId(id);

        System.out.print("Enter Name: ");
        m.setName(sc.nextLine());
        System.out.print("Enter Location: ");
        m.setLocation(sc.nextLine());
        System.out.print("Enter Status (ACTIVE/INACTIVE): ");
        m.setStatus(sc.nextLine());

        s.save(m);
        tx.commit();
        s.close();

        System.out.println("Mine Site registered successfully");
    }

    static void viewMineSites() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<MineSite> list = s.createQuery("from MineSite", MineSite.class).list();
        System.out.println("--- MineSites ---");
        list.forEach(m -> System.out.println(
                m.getMineId() + " | " + m.getName() + " | " + m.getLocation() + " | " + m.getStatus()));
        s.close();
    }

    static void updateMineStatus(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        System.out.print("Enter MineId: ");
        int id = sc.nextInt();
        sc.nextLine();
        MineSite m = s.get(MineSite.class, id);
        if (m == null) {
            System.out.println("ERROR: Mine not found");
            s.close();
            return;
        }
        System.out.print("Enter new status (ACTIVE/INACTIVE): ");
        m.setStatus(sc.nextLine());
        s.update(m);
        tx.commit();
        s.close();
        System.out.println("Mine status updated successfully");
    }

    // ================= Equipment =================
    static void insertEquipment(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        if (s.get(MineSite.class, mid) == null) {
            System.out.println("ERROR: Invalid MineId. Create mine first.");
            s.close();
            return;
        }

        Equipment e = new Equipment();
        e.setMineId(mid);

        System.out.print("Enter Name: "); e.setName(sc.nextLine());
        System.out.print("Enter Type: "); e.setType(sc.nextLine());
        System.out.print("Enter Status (WORKING/BROKEN/MAINTENANCE): "); e.setStatus(sc.nextLine());

        s.save(e);
        tx.commit();
        s.close();

        System.out.println("Equipment registered successfully");
    }

    static void transferEquipment(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter EquipmentId: ");
        int eid = sc.nextInt();
        System.out.print("Enter New MineId: ");
        int newMid = sc.nextInt();
        sc.nextLine();

        Equipment e = s.get(Equipment.class, eid);
        if (e == null) {
            System.out.println("ERROR: Equipment not found");
            s.close();
            return;
        }
        if (s.get(MineSite.class, newMid) == null) {
            System.out.println("ERROR: Target MineId does not exist");
            s.close();
            return;
        }

        e.setMineId(newMid);
        s.update(e);
        tx.commit();
        s.close();

        System.out.println("Equipment transferred successfully");
    }

    static void viewEquipmentByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Equipment> list = s.createQuery("from Equipment where mineId=:m", Equipment.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Equipment ---");
        list.forEach(e -> System.out.println(e.getEquipmentId() + " | " + e.getName() + " | " + e.getType() + " | " + e.getStatus()));
        s.close();
    }

    // ================= Worker =================
    static void insertWorker(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        if (s.get(MineSite.class, mid) == null) {
            System.out.println("ERROR: Invalid MineId");
            s.close();
            return;
        }

        Worker w = new Worker();
        w.setMineId(mid);

        System.out.print("Enter Name: "); w.setName(sc.nextLine());
        System.out.print("Enter Role: "); w.setRole(sc.nextLine());
        System.out.print("Enter Phone: "); w.setPhone(sc.nextLine());

        s.save(w);
        tx.commit();
        s.close();

        System.out.println("Worker registered successfully");
    }

    static void viewWorkersByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Worker> list = s.createQuery("from Worker where mineId=:m", Worker.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Workers ---");
        list.forEach(w -> System.out.println(w.getWorkerId() + " | " + w.getName() + " | " + w.getRole() + " | " + w.getPhone()));
        s.close();
    }

    // ================= ShiftLog =================
    static void insertShiftLog(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        if (s.get(MineSite.class, mid) == null) {
            System.out.println("ERROR: Invalid MineId");
            s.close();
            return;
        }

        System.out.print("Enter SupervisorId: ");
        int supId = sc.nextInt();
        sc.nextLine();
        if (s.get(Worker.class, supId) == null) {
            System.out.println("ERROR: Invalid SupervisorId");
            s.close();
            return;
        }

        ShiftLog sh = new ShiftLog();
        sh.setMineId(mid);
        sh.setSupervisorId(supId);

        System.out.print("Enter ShiftType (DAY/NIGHT): ");
        sh.setShiftType(sc.nextLine());

        s.save(sh);
        tx.commit();
        s.close();

        System.out.println("Shift log created successfully");
    }

    static void viewShiftLogsByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<ShiftLog> list = s.createQuery("from ShiftLog where mineId=:m", ShiftLog.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- ShiftLogs ---");
        list.forEach(sh -> System.out.println(sh.getShiftId() + " | " + sh.getShiftType() + " | supervisor:" + sh.getSupervisorId()));
        s.close();
    }

    // ================= ProductionLog =================
    static void insertProductionLog(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();

        System.out.print("Enter Tonnes: ");
        double tonnes = sc.nextDouble();

        System.out.print("Enter Grade (0-100): ");
        double grade = sc.nextDouble();
        sc.nextLine();

        if (tonnes <= 0 || grade < 0 || grade > 100) {
            System.out.println("ERROR: Invalid production values");
            s.close();
            return;
        }

        ProductionLog p = new ProductionLog();
        p.setMineId(mid);
        p.setTonnes(tonnes);
        p.setGrade(grade);

        s.save(p);
        tx.commit();
        s.close();

        System.out.println("Production recorded successfully");
    }

    static void viewProductionByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<ProductionLog> list = s.createQuery("from ProductionLog where mineId=:m", ProductionLog.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Production Logs ---");
        list.forEach(p -> System.out.println(p.getProdId() + " | " + p.getLogDate() + " | " + p.getTonnes() + " t | grade:" + p.getGrade()));
        s.close();
    }

    // ================= EquipmentUsage =================
    static void insertEquipmentUsage(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();

        System.out.print("Enter EquipmentId: ");
        int eid = sc.nextInt();
        sc.nextLine();

        Equipment e = s.get(Equipment.class, eid);
        if (e == null || e.getMineId() != mid) {
            System.out.println("ERROR: Equipment does not belong to this mine");
            s.close();
            return;
        }

        EquipmentUsage u = new EquipmentUsage();
        u.setMineId(mid);
        u.setEquipmentId(eid);

        System.out.print("Enter Running Hours (optional, 0 if none): ");
        double hours = sc.nextDouble();
        sc.nextLine();
        u.setRunningHours(hours);

        System.out.print("Breakdown? (Y/N): ");
        String bd = sc.nextLine();
        u.setBreakdown(bd != null && bd.equalsIgnoreCase("Y") ? "Y" : "N");

        if (u.getBreakdown().equals("Y")) {
            System.out.print("Downtime hours: ");
            u.setDowntimeHours(sc.nextDouble());
            sc.nextLine();
        }

        s.save(u);
        tx.commit();
        s.close();

        System.out.println("Equipment usage recorded successfully");
    }

    static void viewEquipmentUsageByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<EquipmentUsage> list = s.createQuery("from EquipmentUsage where mineId=:m", EquipmentUsage.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Equipment Usage ---");
        list.forEach(u -> System.out.println(u.getUsageId() + " | eq:" + u.getEquipmentId() + " | hrs:" + u.getRunningHours() + " | bd:" + u.getBreakdown()));
        s.close();
    }

    // ================= SafetyIncident =================
    static void insertSafetyIncident(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        SafetyIncident si = new SafetyIncident();

        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();

        System.out.print("Enter Severity (1-5): ");
        int sev = sc.nextInt();
        sc.nextLine();

        if (sev < 1 || sev > 5) {
            System.out.println("ERROR: Invalid severity");
            s.close();
            return;
        }

        si.setMineId(mid);
        si.setSeverity(sev);
        si.setStatus("OPEN");

        System.out.print("Enter cost (optional, 0 if none): ");
        double cost = sc.nextDouble();
        sc.nextLine();
        si.setCost(cost);

        s.save(si);
        tx.commit();
        s.close();

        System.out.println("Safety incident recorded successfully");
    }

    static void closeIncident(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        System.out.print("Enter IncidentId: ");
        int id = sc.nextInt();

        SafetyIncident si = s.get(SafetyIncident.class, id);
        if (si == null) {
            System.out.println("ERROR: Incident not found");
            s.close();
            return;
        }

        if ("CLOSED".equalsIgnoreCase(si.getStatus())) {
            System.out.println("Incident already closed");
            s.close();
            return;
        }

        si.setStatus("CLOSED");
        s.update(si);
        tx.commit();
        s.close();

        System.out.println("Incident closed successfully");
    }

    static void viewSafetyIncidentsByMine(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<SafetyIncident> list = s.createQuery("from SafetyIncident where mineId=:m", SafetyIncident.class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Safety Incidents ---");
        list.forEach(si -> System.out.println(si.getIncidentId() + " | sev:" + si.getSeverity() + " | status:" + si.getStatus() + " | cost:" + si.getCost()));
        s.close();
    }

    // ================= HQL REPORTS =================

    // RPT-01 Monthly Production Ranking
    static void monthlyProductionRanking(Scanner sc) {
        System.out.print("Enter month (1-12): ");
        int month = sc.nextInt();
        System.out.print("Enter year (YYYY): ");
        int year = sc.nextInt();
        sc.nextLine();

        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select p.mineId, sum(p.tonnes) from ProductionLog p where month(p.logDate)=:m and year(p.logDate)=:y group by p.mineId order by sum(p.tonnes) desc";
        List<Object[]> rows = s.createQuery(hql, Object[].class)
                .setParameter("m", month)
                .setParameter("y", year)
                .list();

        System.out.println("--- Monthly Production Ranking ---");
        for (Object[] r : rows) {
            System.out.println("MineId: " + r[0] + " | Total Tonnes: " + r[1]);
        }
        s.close();
    }

    // RPT-02 Production with Mine Names
    static void productionWithMineNames(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select m.name, sum(p.tonnes) from MineSite m, ProductionLog p where m.mineId = p.mineId group by m.name order by sum(p.tonnes) desc";
        List<Object[]> rows = s.createQuery(hql, Object[].class).list();
        System.out.println("--- Production by Mine (name) ---");
        for (Object[] r : rows) {
            System.out.println("Mine: " + r[0] + " | Total Tonnes: " + r[1]);
        }
        s.close();
    }

    // RPT-05 Safety Severity Heatmap
    static void safetySeverityHeatmap(Scanner sc) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select s.mineId, s.severity, count(s.incidentId) from SafetyIncident s group by s.mineId, s.severity order by s.mineId, s.severity";
        List<Object[]> rows = s.createQuery(hql, Object[].class).list();
        System.out.println("--- Safety Severity Heatmap ---");
        for (Object[] r : rows) {
            System.out.println("MineId: " + r[0] + " | Severity: " + r[1] + " | Count: " + r[2]);
        }
        s.close();
    }

    // RPT-08 Equipment Breakdown Leaderboard
    static void equipmentBreakdownLeaderboard(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();

        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select u.equipmentId, count(u.usageId) from EquipmentUsage u where u.mineId = :m and u.breakdown = 'Y' group by u.equipmentId order by count(u.usageId) desc";
        List<Object[]> rows = s.createQuery(hql, Object[].class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Equipment Breakdown Leaderboard ---");
        for (Object[] r : rows) {
            System.out.println("EquipmentId: " + r[0] + " | Breakdowns: " + r[1]);
        }
        s.close();
    }

    // RPT-09 Equipment Utilization Summary
    static void equipmentUtilizationSummary(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select u.equipmentId, count(u.usageId) from EquipmentUsage u where u.mineId = :m group by u.equipmentId order by count(u.usageId) desc";
        List<Object[]> rows = s.createQuery(hql, Object[].class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Equipment Utilization Summary ---");
        for (Object[] r : rows) {
            System.out.println("EquipmentId: " + r[0] + " | UsageCount: " + r[1]);
        }
        s.close();
    }

    // RPT-10 Worker Role Distribution per Mine
    static void workerRoleDistribution(Scanner sc) {
        System.out.print("Enter MineId: ");
        int mid = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        String hql = "select w.role, count(w.workerId) from Worker w where w.mineId = :m group by w.role";
        List<Object[]> rows = s.createQuery(hql, Object[].class)
                .setParameter("m", mid)
                .list();
        System.out.println("--- Worker Role Distribution ---");
        for (Object[] r : rows) {
            System.out.println("Role: " + r[0] + " | Count: " + r[1]);
        }
        s.close();
    }

    // RPT-11 Recently Added Mines (last N days)
    static void recentlyAddedMines(Scanner sc) {
        System.out.print("Enter days (N): ");
        int days = sc.nextInt();
        sc.nextLine();
        Session s = HibernateUtil.getSessionFactory().openSession();
        // assume MineSite has a date column 'createdDate' (if not present, this query will return empty)
        String hql = "select m.mineId, m.name from MineSite m where m.createdDate >= current_date() - :d";
        List<Object[]> rows = s.createQuery(hql, Object[].class).setParameter("d", days).list();
        System.out.println("--- Recently Added Mines ---");
        for (Object[] r : rows) {
            System.out.println("MineId: " + r[0] + " | Name: " + r[1]);
        }
        s.close();
    }

    // RPT-12 Bulk Maintenance Update
    static void bulkMaintenanceUpdate(Scanner sc) {
        System.out.print("Enter MineId to update BROKEN -> MAINTENANCE: ");
        int mid = sc.nextInt();
        sc.nextLine();

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        // Hibernate 6: createMutationQuery, else createQuery(...).executeUpdate()
        int updated = s.createMutationQuery("update Equipment e set e.status = 'MAINTENANCE' where e.mineId = :m and e.status = 'BROKEN'")
                .setParameter("m", mid)
                .executeUpdate();

        tx.commit();
        s.close();

        System.out.println("Bulk update completed. Rows updated: " + updated);
    }

    // Convenience: map menu choices to extra report helper methods names
    // To keep the menu numbers consistent we call some of the specific report methods above.
    // Note: the menu maps 18->monthlyProductionRanking, 19->productionWithMineNames,
    // 20->safetySeverityHeatmap, 21->equipmentBreakdownLeaderboard, 22->bulkMaintenanceUpdate.
    // For RPTs 03,04,06,07 not included in the top-5 reports, you can add similar methods if needed.

    // If you want any specific RPT code added to the menu (e.g., RPT-09, RPT-10 or RPT-11),
    // tell me which RPT numbers to wire to menu choices and I'll add them — currently the menu calls
    // the main 5 reports + bulk update as required.
}
