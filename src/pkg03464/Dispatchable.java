package pkg03464;

/**
 * واجهة برمجية تحدد عقد الاستجابة الفورية للبلاغات وتقديم تقارير الجاهزية.
 */
public interface Dispatchable {

    /**
     * التحرك الفوري للاستجابة لبلاغ طوارئ محدد.
     * @param emergencyCase كائن حالة الطوارئ المراد الاستجابة لها
     */
    void respondToCase(EmergencyCase emergencyCase);

    /**
     * إرجاع تقرير نصي عن حالة جاهزية الوحدة.
     * @return وصف حالة المركبة
     */
    String getStatusReport();
}