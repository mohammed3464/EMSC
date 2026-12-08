package pkg03464;

/**
 * فئة تمثل بلاغ الطوارئ وتطبق مبدأ التغليف (Encapsulation) لحماية بيانات البلاغ.
 */
public class EmergencyCase {
    private int caseId;
    private String callerName;
    private String contactNumber;
    private String description;
    private Location incidentLocation;
    private String nearestOffice;
    private Severity severity;
    private Status status;
    private String assignedVehicleId;

    public EmergencyCase(int caseId, String callerName, String contactNumber, String description,
                         Location incidentLocation, String nearestOffice, Severity severity) {
        this.caseId = caseId;
        this.callerName = callerName;
        this.contactNumber = contactNumber;
        this.description = description;
        this.incidentLocation = incidentLocation;
        this.nearestOffice = nearestOffice;
        this.severity = severity;
        this.status = Status.PENDING;
    }

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

    public String getCallerName() { return callerName; }
    public void setCallerName(String callerName) { this.callerName = callerName; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Location getIncidentLocation() { return incidentLocation; }
    public void setIncidentLocation(Location incidentLocation) { this.incidentLocation = incidentLocation; }

    public String getNearestOffice() { return nearestOffice; }
    public void setNearestOffice(String nearestOffice) { this.nearestOffice = nearestOffice; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getAssignedVehicleId() { return assignedVehicleId; }
    public void setAssignedVehicleId(String assignedVehicleId) { this.assignedVehicleId = assignedVehicleId; }

    /**
     * حساب أولوية البلاغ رقمياً بناءً على درجة الخطورة.
     * @return رقم الأولوية من 1 إلى 4
     */
    public int calculatePriority() {
        switch (severity) {
            case CRITICAL: return 4;
            case HIGH: return 3;
            case MEDIUM: return 2;
            default: return 1;
        }
    }

    public String displayCaseInfo() {
        return "Case #" + caseId + " [" + severity + "] " + description
                + " | الموقع: " + incidentLocation.getAddress()
                + " | أقرب مكتب: " + nearestOffice
                + " | الحالة: " + status;
    }
}