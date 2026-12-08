package pkg03464;

/**
 * فئة فرعية تمثل سيارة الدفع الرباعي للإنقاذ والدعم ترث من EmergencyVehicle.
 */
public class Rescue4x4 extends EmergencyVehicle {
    private int winchCapacity;
    private boolean hasFloodLights;

    public Rescue4x4(String vehicleId, Location currentLocation, int winchCapacity, boolean hasFloodLights) {
        super(vehicleId, currentLocation);
        this.winchCapacity = winchCapacity;
        this.hasFloodLights = hasFloodLights;
    }

    public int getWinchCapacity() { return winchCapacity; }
    public boolean isHasFloodLights() { return hasFloodLights; }

    public String engageOffRoadMode() {
        return "تفعيل وضع الطرق الوعرة والسيول للمركبة " + vehicleId;
    }

    @Override
    public void respondToCase(EmergencyCase emergencyCase) {
        this.isAvailable = false;
        emergencyCase.setStatus(Status.DISPATCHED);
        emergencyCase.setAssignedVehicleId(this.vehicleId);
        System.out.println("-> توجيه سيارة الدعم والإنقاذ (" + vehicleId + ") من "
                + emergencyCase.getNearestOffice() + " للبلاغ #" + emergencyCase.getCaseId());
    }
}