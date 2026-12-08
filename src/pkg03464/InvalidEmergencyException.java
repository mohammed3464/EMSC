package pkg03464;

/**
 * استثناء مخصص لمعالجة أخطاء استقبال البلاغات مثل الاتصال برقم غير 1412 أو نقص البيانات.
 */
public class InvalidEmergencyException extends Exception {

    /**
     * منشئ الاستثناء مع رسالة توضيحية للخطأ.
     * @param message نص رسالة الخطأ
     */
    public InvalidEmergencyException(String message) {
        super(message);
    }
}