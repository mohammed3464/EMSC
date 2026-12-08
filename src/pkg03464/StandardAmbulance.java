package pkg03464;

/**
 * فئة فرعية تمثل سيارة الإسعاف العادية ترث من EmergencyVehicle.
 */
public class StandardAmbulance extends EmergencyVehicle {
    private boolean hasDefibrillator;
    private int bedCapacity;

    public StandardAmbulance(String vehicleId, Location currentLocation, boolean hasDefibrillator, int bedCapacity) {
        super(vehicleId, currentLocation);
        this.hasDefibrillator = hasDefibrillator;
        this.bedCapacity = bedCapacity;
    }

    public boolean isHasDefibrillator() { return hasDefibrillator; }
    public int getBedCapacity() { return bedCapacity; }

    public String activateSiren() {
        return "تشغيل صافرة الإنذار لسيارة الإسعاف " + vehicleId;
    }

    @Override
    public void respondToCase(EmergencyCase emergencyCase) {
        this.isAvailable = false;
        emergencyCase.setStatus(Status.DISPATCHED);
        emergencyCase.setAssignedVehicleId(this.vehicleId);
        System.out.println("-> توجيه سيارة الإسعاف (" + vehicleId + ") من "
                + emergencyCase.getNearestOffice() + " للبلاغ #" + emergencyCase.getCaseId());
    }
}