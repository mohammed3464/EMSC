package pkg03464;

import javax.swing.SwingUtilities;

/**
 * نقطة الانطلاق الرئيسية لتشغيل نظام إدارة مركز طب الطوارئ والدعم (1412).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new EmergencyGUI().setVisible(true);
        });
    }
}