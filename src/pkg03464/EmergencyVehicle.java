package pkg03464;

/**
 * فئة مجردة (Abstract Class) تمثل مركبات الطوارئ وتنفذ واجهة Dispatchable.
 */
public abstract class EmergencyVehicle implements Dispatchable {
    protected String vehicleId;
    protected boolean isAvailable;
    protected Location currentLocation;

    public EmergencyVehicle(String vehicleId, Location currentLocation) {
        this.vehicleId = vehicleId;
        this.currentLocation = currentLocation;
        this.isAvailable = true;
    }

    public String getVehicleId() { return vehicleId; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    public Location getCurrentLocation() { return currentLocation; }
    public void updateLocation(Location newLocation) {
        this.currentLocation = newLocation;
    }

    @Override
    public String getStatusReport() {
        return "المركبة " + vehicleId + " | الحالة: " + (isAvailable ? "متاحة" : "في مهمة");
    }

    @Override
    public abstract void respondToCase(EmergencyCase emergencyCase);
}