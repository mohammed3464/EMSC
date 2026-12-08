package pkg03464;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * الفئة الرئيسية لإدارة مركز طب الطوارئ والدعم (1412) وربط العمليات بقاعدة البيانات.
 */
public class EmergencyCenter {
    public static final String EMERGENCY_HOTLINE = "1412";
    public static final boolean IS_TOLL_FREE = true;
    public static final String WORKING_HOURS = "24/7 على مدار 24 ساعة";

    private List<EmergencyVehicle> fleet;
    private List<EmergencyCase> activeCases;
    private List<Dispatcher> dispatchers;

    public EmergencyCenter() {
        this.fleet = new ArrayList<>();
        this.activeCases = new ArrayList<>();
        this.dispatchers = new ArrayList<>();
        loadVehiclesFromDatabase();
    }

    /**
     * تحميل المركبات المسجلة من قاعدة البيانات عند تشغيل النظام.
     */
    public void loadVehiclesFromDatabase() {
        fleet.clear();
        String sql = "SELECT * FROM vehicles";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("vehicle_id");
                String type = rs.getString("vehicle_type");
                boolean avail = rs.getBoolean("is_available");
                String office = rs.getString("current_office");
                Location loc = new Location(32.76, 21.74, office);

                EmergencyVehicle v;
                if ("Rescue4x4".equalsIgnoreCase(type)) {
                    v = new Rescue4x4(id, loc, 5000, true);
                } else {
                    v = new StandardAmbulance(id, loc, true, 2);
                }
                v.setAvailable(avail);
                fleet.add(v);
            }
        } catch (SQLException e) {
            System.out.println("خطأ في تحميل المركبات: " + e.getMessage());
        }
    }

    /**
     * تحديد أقرب نقطة أو مكتب طوارئ بناءً على العنوان.
     * @param address عنوان البلاغ
     * @return اسم أقرب مكتب طوارئ
     */
    public String findNearestOffice(String address) {
        if (address.contains("البياضة")) {
            return "مكتب طوارئ ودعم البياضة";
        } else if (address.contains("الشارع الرئيسي")) {
            return "نقطة تمركز وسط المدينة";
        }
        return "المكتب الميداني المركزي";
    }

    /**
     * استقبال مكالمة الطوارئ على الرقم 1412 وتسجيلها في قاعدة البيانات وتوجيه أقرب مركبة.
     */
    public EmergencyCase receiveEmergencyCall(String callerName, String contactNumber, String dialedNumber,
                                              String desc, String address, Severity severity)
            throws InvalidEmergencyException, SQLException {

        if (!EMERGENCY_HOTLINE.equals(dialedNumber)) {
            throw new InvalidEmergencyException("الرقم المطلوب غير صحيح! يرجى الاتصال بالرقم المجاني " + EMERGENCY_HOTLINE);
        }
        if (callerName == null || callerName.trim().isEmpty() || address == null || address.trim().isEmpty()) {
            throw new InvalidEmergencyException("اسم المبلغ وعنوان الحادث حقول إلزامية!");
        }

        String nearestOffice = findNearestOffice(address);
        Location location = new Location(32.76, 21.74, address);
        EmergencyCase newCase = new EmergencyCase(0, callerName, contactNumber, desc, location, nearestOffice, severity);

        // حفظ البلاغ في قاعدة البيانات MySQL
        String insertSql = "INSERT INTO emergency_cases (caller_name, contact_number, description, location_address, nearest_office, severity, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, callerName);
            pstmt.setString(2, contactNumber);
            pstmt.setString(3, desc);
            pstmt.setString(4, address);
            pstmt.setString(5, nearestOffice);
            pstmt.setString(6, severity.name());
            pstmt.setString(7, Status.PENDING.name());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    newCase.setCaseId(keys.getInt(1));
                }
            }
        }

        activeCases.add(newCase);
        dispatchVehicleImmediately(newCase);
        return newCase;
    }

    /**
     * توجيه أقرب مركبة متاحة وتحديث حالتها في قاعدة البيانات.
     */
    private void dispatchVehicleImmediately(EmergencyCase emergencyCase) throws SQLException {
        EmergencyVehicle selected = null;
        for (EmergencyVehicle v : fleet) {
            if (v.isAvailable()) {
                if (emergencyCase.getSeverity() == Severity.CRITICAL && v instanceof Rescue4x4) {
                    selected = v;
                    break;
                } else if (emergencyCase.getSeverity() != Severity.CRITICAL && v instanceof StandardAmbulance) {
                    selected = v;
                    break;
                }
            }
        }
        // في حال عدم توفر النوع المفضل، يتم توجيه أي مركبة متاحة
        if (selected == null) {
            for (EmergencyVehicle v : fleet) {
                if (v.isAvailable()) {
                    selected = v;
                    break;
                }
            }
        }

        if (selected != null) {
            selected.respondToCase(emergencyCase);
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement psCase = conn.prepareStatement(
                        "UPDATE emergency_cases SET status = ?, assigned_vehicle_id = ? WHERE case_id = ?");
                psCase.setString(1, Status.DISPATCHED.name());
                psCase.setString(2, selected.getVehicleId());
                psCase.setInt(3, emergencyCase.getCaseId());
                psCase.executeUpdate();

                PreparedStatement psVeh = conn.prepareStatement(
                        "UPDATE vehicles SET is_available = FALSE WHERE vehicle_id = ?");
                psVeh.setString(1, selected.getVehicleId());
                psVeh.executeUpdate();
            }
        }
    }

    /**
     * مراسلة غرفة العمليات 1412 لتأكيد صحة البلاغ (RESOLVED) أو تسجيله كبلاغ كاذب (FALSE_ALARM).
     */
    public void verifyReportWith1412(int caseId, boolean isValidReport) throws SQLException {
        Status finalStatus = isValidReport ? Status.RESOLVED : Status.FALSE_ALARM;
        String vehicleId = null;

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement findStmt = conn.prepareStatement(
                    "SELECT assigned_vehicle_id FROM emergency_cases WHERE case_id = ?");
            findStmt.setInt(1, caseId);
            ResultSet rs = findStmt.executeQuery();
            if (rs.next()) {
                vehicleId = rs.getString("assigned_vehicle_id");
            }

            PreparedStatement updateCase = conn.prepareStatement(
                    "UPDATE emergency_cases SET status = ? WHERE case_id = ?");
            updateCase.setString(1, finalStatus.name());
            updateCase.setInt(2, caseId);
            updateCase.executeUpdate();

            if (vehicleId != null) {
                PreparedStatement releaseVeh = conn.prepareStatement(
                        "UPDATE vehicles SET is_available = TRUE WHERE vehicle_id = ?");
                releaseVeh.setString(1, vehicleId);
                releaseVeh.executeUpdate();
            }
        }
        loadVehiclesFromDatabase();
    }

    /**
     * استرجاع جميع البلاغات من قاعدة البيانات لعرضها في الواجهة الرسومية.
     */
    public List<String[]> getAllCasesFromDB() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT * FROM emergency_cases ORDER BY case_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("case_id")),
                    rs.getString("caller_name"),
                    rs.getString("description"),
                    rs.getString("location_address"),
                    rs.getString("nearest_office"),
                    rs.getString("severity"),
                    rs.getString("status"),
                    rs.getString("assigned_vehicle_id")
                });
            }
        }
        return rows;
    }

    public List<EmergencyVehicle> getFleet() {
        return fleet;
    }
}