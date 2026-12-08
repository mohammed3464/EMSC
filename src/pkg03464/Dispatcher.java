package pkg03464;

/**
 * فئة تمثل موظف الاستقبال في غرفة العمليات (1412).
 */
public class Dispatcher {
    private String empId;
    private String name;
    private String shift;

    public Dispatcher(String empId, String name, String shift) {
        this.empId = empId;
        this.name = name;
        this.shift = shift;
    }

    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String receiveCall() {
        return "الموظف " + name + " (" + empId + ") استقبل المكالمة في المناوبة: " + shift;
    }

    public String requestBackup(String vehicleId) {
        return "طلب دعم إضافي للمركبة: " + vehicleId + " بواسطة الموظف " + name;
    }
}