package pkg03464;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * الواجهة الرسومية الرئيسية لنظام إدارة مركز طب الطوارئ والدعم (1412).
 */
public class EmergencyGUI extends JFrame {

    private final EmergencyCenter center;
    private JTextField txtCallerName, txtContact, txtDialed, txtDesc, txtAddress;
    private JComboBox<Severity> cmbSeverity;
    private JTable tblCases;
    private DefaultTableModel tableModel;
    private JTextArea txtFleetStatus;

    public EmergencyGUI() {
        center = new EmergencyCenter();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setTitle("نظام إدارة مركز طب الطوارئ والدعم - الرقم المجاني 1412 (24/7)");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // الشريط العلوي
        JLabel lblHeader = new JLabel("غرفة عمليات مركز طب الطوارئ والدعم (1412) - نظام الاستجابة الفورية", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(180, 30, 30));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        // لوحة إدخال بلاغ جديد (يمين)
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("تسجيل بلاغ طوارئ جديد (1412)"));
        formPanel.setPreferredSize(new Dimension(340, 0));

        txtCallerName = new JTextField();
        txtContact = new JTextField("0910000000");
        txtDialed = new JTextField("1412");
        txtDesc = new JTextField();
        txtAddress = new JTextField("الشارع الرئيسي");
        cmbSeverity = new JComboBox<>(Severity.values());

        formPanel.add(new JLabel("اسم المُبلّغ:"));
        formPanel.add(txtCallerName);
        formPanel.add(new JLabel("رقم الهاتف:"));
        formPanel.add(txtContact);
        formPanel.add(new JLabel("الرقم المطلوب:"));
        formPanel.add(txtDialed);
        formPanel.add(new JLabel("وصف الحالة:"));
        formPanel.add(txtDesc);
        formPanel.add(new JLabel("عنوان الموقع:"));
        formPanel.add(txtAddress);
        formPanel.add(new JLabel("درجة الخطورة:"));
        formPanel.add(cmbSeverity);

        JButton btnDispatch = new JButton("استقبال وتوجيه إسعاف فوري");
        btnDispatch.setBackground(new Color(0, 120, 60));
        btnDispatch.setForeground(Color.WHITE);
        btnDispatch.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnDispatch.addActionListener(e -> handleNewCall());

        JButton btnRefresh = new JButton("تحديث البيانات");
        btnRefresh.addActionListener(e -> refreshData());

        formPanel.add(btnDispatch);
        formPanel.add(btnRefresh);
        add(formPanel, BorderLayout.EAST);

        // لوحة الجدول وحالة الأسطول (وسط)
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        String[] columns = {"رقم البلاغ", "المبلغ", "الوصف", "الموقع", "أقرب مكتب", "الخطورة", "الحالة", "المركبة"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCases = new JTable(tableModel);
        tblCases.setRowHeight(24);
        JScrollPane scrollTable = new JScrollPane(tblCases);
        scrollTable.setBorder(BorderFactory.createTitledBorder("سجل البلاغات النشطة والمؤرشفة"));
        centerPanel.add(scrollTable, BorderLayout.CENTER);

        txtFleetStatus = new JTextArea(4, 30);
        txtFleetStatus.setEditable(false);
        txtFleetStatus.setFont(new Font("Tahoma", Font.PLAIN, 12));
        JScrollPane scrollFleet = new JScrollPane(txtFleetStatus);
        scrollFleet.setBorder(BorderFactory.createTitledBorder("حالة أسطول المركبات المتاحة"));
        centerPanel.add(scrollFleet, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // شريط أزرار مراسلة 1412 والتحقق (أسفل)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnVerifyValid = new JButton("مراسلة 1412: تأكيد صحة البلاغ (RESOLVED)");
        btnVerifyValid.setBackground(new Color(30, 100, 180));
        btnVerifyValid.setForeground(Color.WHITE);
        btnVerifyValid.addActionListener(e -> verifySelectedCase(true));

        JButton btnVerifyFalse = new JButton("مراسلة 1412: إبلاغ عن بلاغ كاذب (FALSE_ALARM)");
        btnVerifyFalse.setBackground(new Color(200, 100, 0));
        btnVerifyFalse.setForeground(Color.WHITE);
        btnVerifyFalse.addActionListener(e -> verifySelectedCase(false));

        bottomPanel.add(btnVerifyValid);
        bottomPanel.add(btnVerifyFalse);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void handleNewCall() {
        try {
            String caller = txtCallerName.getText().trim();
            String contact = txtContact.getText().trim();
            String dialed = txtDialed.getText().trim();
            String desc = txtDesc.getText().trim();
            String address = txtAddress.getText().trim();
            Severity severity = (Severity) cmbSeverity.getSelectedItem();

            EmergencyCase created = center.receiveEmergencyCall(caller, contact, dialed, desc, address, severity);
            JOptionPane.showMessageDialog(this,
                    "تم تسجيل البلاغ رقم #" + created.getCaseId()
                    + "\nأقرب مكتب: " + created.getNearestOffice()
                    + "\nالمركبة الموجهة: " + (created.getAssignedVehicleId() != null ? created.getAssignedVehicleId() : "لا توجد مركبة متاحة حالياً"),
                    "تم التوجيه بنجاح", JOptionPane.INFORMATION_MESSAGE);

            txtCallerName.setText("");
            txtDesc.setText("");
            refreshData();
        } catch (InvalidEmergencyException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "خطأ في بيانات البلاغ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "خطأ في قاعدة البيانات: " + ex.getMessage(), "خطأ SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verifySelectedCase(boolean isValid) {
        int selectedRow = tblCases.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "يرجى اختيار بلاغ من الجدول أولاً.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int caseId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        try {
            center.verifyReportWith1412(caseId, isValid);
            String msg = isValid ? "تم تأكيد صحة البلاغ وإتمام المهمة بنجاح." : "تم تسجيل البلاغ كبلاغ كاذب (FALSE_ALARM) وإعادة المركبة للخدمة.";
            JOptionPane.showMessageDialog(this, msg, "تحديث حالة البلاغ", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "خطأ أثناء التحديث: " + ex.getMessage(), "خطأ SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshData() {
        try {
            tableModel.setRowCount(0);
            List<String[]> cases = center.getAllCasesFromDB();
            for (String[] row : cases) {
                tableModel.addRow(row);
            }

            center.loadVehiclesFromDatabase();
            StringBuilder sb = new StringBuilder();
            for (EmergencyVehicle v : center.getFleet()) {
                sb.append("• ").append(v.getStatusReport()).append("\n");
            }
            txtFleetStatus.setText(sb.toString());
        } catch (SQLException ex) {
            txtFleetStatus.setText("تعذر الاتصال بقاعدة البيانات: " + ex.getMessage());
        }
    }
}