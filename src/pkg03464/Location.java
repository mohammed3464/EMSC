package pkg03464;

/**
 * فئة تمثل الموقع الجغرافي للبلاغ أو المركبة وتطبق مبدأ التغليف (Encapsulation).
 */
public class Location {
    private double latitude;
    private double longitude;
    private String address;

    public Location(double latitude, double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    /**
     * حساب المسافة التقريبية بين موقعين جغرافيين.
     * @param other الموقع الآخر
     * @return المسافة بالكيلومتر
     */
    public double getDistance(Location other) {
        double dx = this.latitude - other.latitude;
        double dy = this.longitude - other.longitude;
        return Math.sqrt(dx * dx + dy * dy) * 111.0;
    }

    /**
     * تنسيق العنوان للعرض في النظام.
     * @return العنوان المنسق مع الإحداثيات
     */
    public String formatAddress() {
        return address + " (" + latitude + ", " + longitude + ")";
    }
}