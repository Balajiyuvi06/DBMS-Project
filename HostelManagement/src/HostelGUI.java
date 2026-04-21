package hostelmanagement;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

public class HostelGUI extends JFrame {

    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL      = "jdbc:mysql://localhost:3306/hostel1";
    static final String USER        = "root";
    static final String PASS        = "dbms";

    static final Color SIDEBAR_DARK   = new Color(26, 39, 68);
    static final Color SIDEBAR_MID    = new Color(30, 48, 86);
    static final Color SIDEBAR_ACTIVE = new Color(45, 74, 128);
    static final Color ACCENT         = new Color(52, 152, 219);
    static final Color CONTENT_BG     = new Color(245, 247, 250);
    static final Color WHITE          = Color.WHITE;
    static final Color TEXT_MUTED     = new Color(136, 153, 187);
    static final Color SUCCESS        = new Color(39, 174, 96);
    static final Color WARNING        = new Color(230, 126, 34);
    static final Color DANGER         = new Color(231, 76, 60);
    static final Color PURPLE         = new Color(142, 68, 173);

    Connection conn;
    JPanel contentPanel;
    CardLayout cardLayout;
    JLabel pageTitleLabel;
    JButton btnStudents, btnRooms, btnFees, btnComplaints, btnSummary;

    public HostelGUI() {
        connectDB();
        buildUI();
    }

    void connectDB() {
        try {
            Class.forName(JDBC_DRIVER);
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "DB Connection Failed!\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void buildUI() {
        setTitle("Hostel Management System — Interactive");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
        showPage("STUDENTS");
        setActiveSidebarBtn(btnStudents);
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════
    // SIDEBAR
    // ══════════════════════════════════════════════════════
    JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_DARK);
        sidebar.setPreferredSize(new Dimension(200, 700));

        JPanel logoPanel = new JPanel(new GridLayout(2, 1));
        logoPanel.setBackground(new Color(15, 25, 50));
        logoPanel.setMaximumSize(new Dimension(200, 80));
        JLabel logo    = new JLabel("  HMS", SwingConstants.LEFT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(WHITE);
        JLabel logoSub = new JLabel("  Hostel Management", SwingConstants.LEFT);
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoSub.setForeground(TEXT_MUTED);
        logoPanel.add(logo); logoPanel.add(logoSub);
        sidebar.add(logoPanel);
        sidebar.add(makeDivider());

        JLabel menuLabel = new JLabel("  MAIN MENU");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setForeground(TEXT_MUTED);
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);
        menuLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));
        sidebar.add(menuLabel);

        btnStudents   = makeSidebarBtn("  Students");
        btnRooms      = makeSidebarBtn("  Rooms");
        btnFees       = makeSidebarBtn("  Fee Payment");
        btnComplaints = makeSidebarBtn("  Complaints");
        btnSummary    = makeSidebarBtn("  Summary");

        btnStudents.addActionListener(e   -> { showPage("STUDENTS");    setActiveSidebarBtn(btnStudents); });
        btnRooms.addActionListener(e      -> { showPage("ROOMS");       setActiveSidebarBtn(btnRooms); });
        btnFees.addActionListener(e       -> { showPage("FEES");        setActiveSidebarBtn(btnFees); });
        btnComplaints.addActionListener(e -> { showPage("COMPLAINTS");  setActiveSidebarBtn(btnComplaints); });
        btnSummary.addActionListener(e    -> { showPage("SUMMARY");     setActiveSidebarBtn(btnSummary); });

        sidebar.add(btnStudents); sidebar.add(btnRooms);
        sidebar.add(btnFees);     sidebar.add(btnComplaints);
        sidebar.add(btnSummary);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeDivider());

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(SIDEBAR_DARK);
        userPanel.setMaximumSize(new Dimension(200, 60));
        userPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel avatar = new JLabel("BY", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setForeground(WHITE); avatar.setOpaque(true);
        avatar.setBackground(ACCENT);
        avatar.setPreferredSize(new Dimension(36, 36));
        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setBackground(SIDEBAR_DARK);
        JLabel uName = new JLabel("  Balaji Y");
        uName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uName.setForeground(WHITE);
        JLabel uRole = new JLabel("  Admin");
        uRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        uRole.setForeground(TEXT_MUTED);
        userInfo.add(uName); userInfo.add(uRole);
        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(userInfo, BorderLayout.CENTER);
        sidebar.add(userPanel);
        return sidebar;
    }

    // ══════════════════════════════════════════════════════
    // MAIN AREA
    // ══════════════════════════════════════════════════════
    JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(CONTENT_BG);

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(WHITE);
        topbar.setPreferredSize(new Dimension(950, 55));
        topbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 235)));
        pageTitleLabel = new JLabel("  Students");
        pageTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pageTitleLabel.setForeground(SIDEBAR_DARK);
        JLabel college = new JLabel("Dr. MCET — IT Dept  ");
        college.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        college.setForeground(TEXT_MUTED);
        topbar.add(pageTitleLabel, BorderLayout.WEST);
        topbar.add(college, BorderLayout.EAST);
        main.add(topbar, BorderLayout.NORTH);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(buildStudentPage(),   "STUDENTS");
        contentPanel.add(buildRoomPage(),      "ROOMS");
        contentPanel.add(buildFeePage(),       "FEES");
        contentPanel.add(buildComplaintPage(), "COMPLAINTS");
        contentPanel.add(buildSummaryPage(),   "SUMMARY");
        main.add(contentPanel, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(235, 238, 245));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 215, 225)));
        JLabel status = new JLabel("  Connected: hostel1  |  MySQL 8.0  |  JDBC Ready  |  Insert / Update / Delete Enabled");
        status.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        status.setForeground(new Color(100, 120, 150));
        statusBar.add(status);
        main.add(statusBar, BorderLayout.SOUTH);
        return main;
    }

    // ══════════════════════════════════════════════════════
    // PAGE 1 — STUDENTS (Insert / Update / Delete)
    // ══════════════════════════════════════════════════════
    DefaultTableModel studentModel;
    JTable studentTable;

    JPanel buildStudentPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(CONTENT_BG);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(CONTENT_BG);
        stats.add(makeStatCard("Total Students", getCount("SELECT COUNT(*) FROM student"), ACCENT));
        stats.add(makeStatCard("Male",   getCount("SELECT COUNT(*) FROM student WHERE gender='Male'"),   SUCCESS));
        stats.add(makeStatCard("Female", getCount("SELECT COUNT(*) FROM student WHERE gender='Female'"), PURPLE));
        page.add(stats, BorderLayout.NORTH);

        // Table
        String[] cols = {"Student ID","Name","Age","Gender","Department","Phone","Email"};
        studentModel = new DefaultTableModel(cols, 0);
        loadStudents();
        studentTable = new JTable(studentModel);
        styleTable(studentTable, ACCENT);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));

        // Card header with buttons
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(WHITE);
        cardHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel titleLbl = new JLabel("Student Records");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(SIDEBAR_DARK);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(WHITE);
        JButton btnInsert = makeActionBtn("+ Insert", SUCCESS);
        JButton btnUpdate = makeActionBtn("✎ Update", WARNING);
        JButton btnDelete = makeActionBtn("✕ Delete", DANGER);

        btnInsert.addActionListener(e -> insertStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());

        btnRow.add(btnInsert); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        cardHeader.add(titleLbl, BorderLayout.WEST);
        cardHeader.add(btnRow, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);
        card.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    void loadStudents() {
        studentModel.setRowCount(0);
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM student");
            while (rs.next())
                studentModel.addRow(new Object[]{
                    rs.getString("student_id"), rs.getString("name"),
                    rs.getInt("age"),           rs.getString("gender"),
                    rs.getString("department"), rs.getString("phone"),
                    rs.getString("email")});
        } catch (Exception e) { e.printStackTrace(); }
    }

    void insertStudent() {
        JTextField fId    = new JTextField();
        JTextField fName  = new JTextField();
        JTextField fAge   = new JTextField();
        String[]   genders = {"Male","Female"};
        JComboBox<String> fGender = new JComboBox<>(genders);
        JTextField fDept  = new JTextField();
        JTextField fPhone = new JTextField();
        JTextField fEmail = new JTextField();
        JTextField fGname = new JTextField();
        JTextField fGphone= new JTextField();

        Object[] fields = {
            "Student ID:", fId,   "Name:", fName,
            "Age:", fAge,          "Gender:", fGender,
            "Department:", fDept,  "Phone:", fPhone,
            "Email:", fEmail,      "Guardian Name:", fGname,
            "Guardian Phone:", fGphone
        };

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Insert New Student", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                String sql = "INSERT INTO student VALUES (?,?,?,?,?,?,?,?,?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, fId.getText());
                ps.setString(2, fName.getText());
                ps.setInt(3, Integer.parseInt(fAge.getText()));
                ps.setString(4, fGender.getSelectedItem().toString());
                ps.setString(5, fDept.getText());
                ps.setString(6, fPhone.getText());
                ps.setString(7, fEmail.getText());
                ps.setString(8, fGname.getText());
                ps.setString(9, fGphone.getText());
                ps.executeUpdate();
                loadStudents();
                showSuccess("Student inserted successfully!");
            } catch (Exception ex) {
                showError("Insert failed: " + ex.getMessage());
            }
        }
    }

    void updateStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) { showError("Please select a student row to update!"); return; }

        String sid = studentModel.getValueAt(row, 0).toString();

        JTextField fName  = new JTextField(studentModel.getValueAt(row, 1).toString());
        JTextField fAge   = new JTextField(studentModel.getValueAt(row, 2).toString());
        JTextField fPhone = new JTextField(studentModel.getValueAt(row, 5).toString());
        JTextField fEmail = new JTextField(studentModel.getValueAt(row, 6).toString());
        String[]   genders = {"Male","Female"};
        JComboBox<String> fGender = new JComboBox<>(genders);
        fGender.setSelectedItem(studentModel.getValueAt(row, 3).toString());
        JTextField fDept  = new JTextField(studentModel.getValueAt(row, 4).toString());

        Object[] fields = {
            "Name:",  fName,   "Age:",    fAge,
            "Gender:",fGender, "Dept:",   fDept,
            "Phone:", fPhone,  "Email:",  fEmail
        };

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Update Student: " + sid, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                String sql = "UPDATE student SET name=?, age=?, gender=?, department=?, phone=?, email=? WHERE student_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, fName.getText());
                ps.setInt(2, Integer.parseInt(fAge.getText()));
                ps.setString(3, fGender.getSelectedItem().toString());
                ps.setString(4, fDept.getText());
                ps.setString(5, fPhone.getText());
                ps.setString(6, fEmail.getText());
                ps.setString(7, sid);
                ps.executeUpdate();
                loadStudents();
                showSuccess("Student updated successfully!");
            } catch (Exception ex) {
                showError("Update failed: " + ex.getMessage());
            }
        }
    }

    void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) { showError("Please select a student row to delete!"); return; }
        String sid  = studentModel.getValueAt(row, 0).toString();
        String name = studentModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete:\n" + name + " (" + sid + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                conn.createStatement().executeUpdate(
                    "DELETE FROM student WHERE student_id='" + sid + "'");
                loadStudents();
                showSuccess("Student deleted successfully!");
            } catch (Exception ex) {
                showError("Delete failed! (Check for related records)\n" + ex.getMessage());
            }
        }
    }

    // ══════════════════════════════════════════════════════
    // PAGE 2 — ROOMS (Insert / Update / Delete)
    // ══════════════════════════════════════════════════════
    DefaultTableModel roomModel;
    JTable roomTable;

    JPanel buildRoomPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(CONTENT_BG);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(CONTENT_BG);
        stats.add(makeStatCard("Total Rooms",  getCount("SELECT COUNT(*) FROM room"), ACCENT));
        stats.add(makeStatCard("Occupied",     getCount("SELECT COUNT(*) FROM room WHERE status='Occupied'"), DANGER));
        stats.add(makeStatCard("Available",    getCount("SELECT COUNT(*) FROM room WHERE status='Available'"), SUCCESS));
        page.add(stats, BorderLayout.NORTH);

        String[] cols = {"Room ID","Room No","Floor","Type","Capacity","AC","Status"};
        roomModel = new DefaultTableModel(cols, 0);
        loadRooms();
        roomTable = new JTable(roomModel);
        styleTable(roomTable, SUCCESS);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));

        JPanel cardHeader = makeCardHeader("Room Records", SUCCESS);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(WHITE);
        JButton btnInsert = makeActionBtn("+ Insert", SUCCESS);
        JButton btnUpdate = makeActionBtn("✎ Update", WARNING);
        JButton btnDelete = makeActionBtn("✕ Delete", DANGER);
        btnInsert.addActionListener(e -> insertRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnRow.add(btnInsert); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        cardHeader.add(btnRow, BorderLayout.EAST);

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(new JScrollPane(roomTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    void loadRooms() {
        roomModel.setRowCount(0);
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM room");
            while (rs.next())
                roomModel.addRow(new Object[]{
                    rs.getString("room_id"),      rs.getInt("room_number"),
                    rs.getInt("floor"),            rs.getString("room_type"),
                    rs.getInt("capacity"),         rs.getString("ac_available"),
                    rs.getString("status")});
        } catch (Exception e) { e.printStackTrace(); }
    }

    void insertRoom() {
        JTextField fId  = new JTextField();
        JTextField fNum = new JTextField();
        JTextField fFloor = new JTextField();
        JComboBox<String> fType = new JComboBox<>(new String[]{"Single","Double","Triple"});
        JTextField fCap = new JTextField();
        JComboBox<String> fAC  = new JComboBox<>(new String[]{"YES","NO"});
        JComboBox<String> fStat= new JComboBox<>(new String[]{"Available","Occupied","Maintenance"});

        Object[] fields = {
            "Room ID:", fId,    "Room Number:", fNum,
            "Floor:", fFloor,   "Type:", fType,
            "Capacity:", fCap,  "AC:", fAC,
            "Status:", fStat
        };

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Insert New Room", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO room VALUES (?,?,?,?,?,?,?)");
                ps.setString(1, fId.getText());
                ps.setInt(2, Integer.parseInt(fNum.getText()));
                ps.setInt(3, Integer.parseInt(fFloor.getText()));
                ps.setString(4, fType.getSelectedItem().toString());
                ps.setInt(5, Integer.parseInt(fCap.getText()));
                ps.setString(6, fAC.getSelectedItem().toString());
                ps.setString(7, fStat.getSelectedItem().toString());
                ps.executeUpdate();
                loadRooms();
                showSuccess("Room inserted successfully!");
            } catch (Exception ex) { showError("Insert failed: " + ex.getMessage()); }
        }
    }

    void updateRoom() {
        int row = roomTable.getSelectedRow();
        if (row == -1) { showError("Please select a room row to update!"); return; }
        String rid = roomModel.getValueAt(row, 0).toString();

        JComboBox<String> fType = new JComboBox<>(new String[]{"Single","Double","Triple"});
        fType.setSelectedItem(roomModel.getValueAt(row, 3).toString());
        JComboBox<String> fAC   = new JComboBox<>(new String[]{"YES","NO"});
        fAC.setSelectedItem(roomModel.getValueAt(row, 5).toString());
        JComboBox<String> fStat = new JComboBox<>(new String[]{"Available","Occupied","Maintenance"});
        fStat.setSelectedItem(roomModel.getValueAt(row, 6).toString());
        JTextField fCap = new JTextField(roomModel.getValueAt(row, 4).toString());

        Object[] fields = {"Type:", fType, "Capacity:", fCap, "AC:", fAC, "Status:", fStat};

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Update Room: " + rid, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE room SET room_type=?, capacity=?, ac_available=?, status=? WHERE room_id=?");
                ps.setString(1, fType.getSelectedItem().toString());
                ps.setInt(2, Integer.parseInt(fCap.getText()));
                ps.setString(3, fAC.getSelectedItem().toString());
                ps.setString(4, fStat.getSelectedItem().toString());
                ps.setString(5, rid);
                ps.executeUpdate();
                loadRooms();
                showSuccess("Room updated successfully!");
            } catch (Exception ex) { showError("Update failed: " + ex.getMessage()); }
        }
    }

    void deleteRoom() {
        int row = roomTable.getSelectedRow();
        if (row == -1) { showError("Please select a room to delete!"); return; }
        String rid = roomModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete Room " + rid + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                conn.createStatement().executeUpdate(
                    "DELETE FROM room WHERE room_id='" + rid + "'");
                loadRooms();
                showSuccess("Room deleted successfully!");
            } catch (Exception ex) { showError("Delete failed!\n" + ex.getMessage()); }
        }
    }

    // ══════════════════════════════════════════════════════
    // PAGE 3 — FEE PAYMENT (Insert / Update / Delete)
    // ══════════════════════════════════════════════════════
    DefaultTableModel feeModel;
    JTable feeTable;

    JPanel buildFeePage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(CONTENT_BG);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(CONTENT_BG);
        stats.add(makeStatCard("Total Collected",
            "Rs." + getSum("SELECT SUM(amount) FROM fee_payment WHERE status='Paid'"), SUCCESS));
        stats.add(makeStatCard("Pending",
            getCount("SELECT COUNT(*) FROM fee_payment WHERE status='Pending'"), DANGER));
        stats.add(makeStatCard("Partial",
            getCount("SELECT COUNT(*) FROM fee_payment WHERE status='Partial'"), WARNING));
        page.add(stats, BorderLayout.NORTH);

        String[] cols = {"Payment ID","Student Name","Amount","Date","Mode","Status"};
        feeModel = new DefaultTableModel(cols, 0);
        loadFees();
        feeTable = new JTable(feeModel);
        styleTable(feeTable, WARNING);
        feeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) {
                    String s = t.getValueAt(row, 5).toString();
                    setBackground("Paid".equals(s) ? new Color(212,250,212) :
                                  "Pending".equals(s) ? new Color(255,220,220) :
                                  new Color(255,243,200));
                    setForeground(SIDEBAR_DARK);
                }
                return this;
            }
        });

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));
        JPanel cardHeader = makeCardHeader("Fee Payment Records", WARNING);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(WHITE);
        JButton btnInsert = makeActionBtn("+ Insert", SUCCESS);
        JButton btnUpdate = makeActionBtn("✎ Update", WARNING);
        JButton btnDelete = makeActionBtn("✕ Delete", DANGER);
        btnInsert.addActionListener(e -> insertFee());
        btnUpdate.addActionListener(e -> updateFee());
        btnDelete.addActionListener(e -> deleteFee());
        btnRow.add(btnInsert); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        cardHeader.add(btnRow, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);
        card.add(new JScrollPane(feeTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    void loadFees() {
        feeModel.setRowCount(0);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT f.payment_id, s.name, f.amount, f.payment_date, f.payment_mode, f.status " +
                "FROM fee_payment f JOIN student s ON f.student_id = s.student_id");
            while (rs.next())
                feeModel.addRow(new Object[]{
                    rs.getString("payment_id"), rs.getString("name"),
                    rs.getDouble("amount"),     rs.getString("payment_date"),
                    rs.getString("payment_mode"),rs.getString("status")});
        } catch (Exception e) { e.printStackTrace(); }
    }

    void insertFee() {
        JTextField fPid  = new JTextField();
        JTextField fSid  = new JTextField();
        JTextField fAmt  = new JTextField();
        JTextField fDate = new JTextField("2024-01-01");
        JComboBox<String> fMode = new JComboBox<>(new String[]{"UPI","Cash","Card"});
        JComboBox<String> fStat = new JComboBox<>(new String[]{"Paid","Pending","Partial"});

        Object[] fields = {
            "Payment ID:", fPid,  "Student ID:", fSid,
            "Amount:", fAmt,       "Date (YYYY-MM-DD):", fDate,
            "Payment Mode:", fMode,"Status:", fStat
        };

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Insert Fee Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO fee_payment VALUES (?,?,?,?,?,?)");
                ps.setString(1, fPid.getText());
                ps.setString(2, fSid.getText());
                ps.setDouble(3, Double.parseDouble(fAmt.getText()));
                ps.setDate(4, java.sql.Date.valueOf(fDate.getText()));
                ps.setString(5, fMode.getSelectedItem().toString());
                ps.setString(6, fStat.getSelectedItem().toString());
                ps.executeUpdate();
                loadFees();
                showSuccess("Fee payment inserted!");
            } catch (Exception ex) { showError("Insert failed: " + ex.getMessage()); }
        }
    }

    void updateFee() {
        int row = feeTable.getSelectedRow();
        if (row == -1) { showError("Please select a fee row to update!"); return; }
        String pid = feeModel.getValueAt(row, 0).toString();

        JTextField fAmt = new JTextField(feeModel.getValueAt(row, 2).toString());
        JComboBox<String> fMode = new JComboBox<>(new String[]{"UPI","Cash","Card"});
        fMode.setSelectedItem(feeModel.getValueAt(row, 4).toString());
        JComboBox<String> fStat = new JComboBox<>(new String[]{"Paid","Pending","Partial"});
        fStat.setSelectedItem(feeModel.getValueAt(row, 5).toString());

        Object[] fields = {"Amount:", fAmt, "Mode:", fMode, "Status:", fStat};

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Update Payment: " + pid, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE fee_payment SET amount=?, payment_mode=?, status=? WHERE payment_id=?");
                ps.setDouble(1, Double.parseDouble(fAmt.getText()));
                ps.setString(2, fMode.getSelectedItem().toString());
                ps.setString(3, fStat.getSelectedItem().toString());
                ps.setString(4, pid);
                ps.executeUpdate();
                loadFees();
                showSuccess("Fee updated successfully!");
            } catch (Exception ex) { showError("Update failed: " + ex.getMessage()); }
        }
    }

    void deleteFee() {
        int row = feeTable.getSelectedRow();
        if (row == -1) { showError("Please select a fee row to delete!"); return; }
        String pid = feeModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete payment " + pid + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                conn.createStatement().executeUpdate(
                    "DELETE FROM fee_payment WHERE payment_id='" + pid + "'");
                loadFees();
                showSuccess("Payment deleted!");
            } catch (Exception ex) { showError("Delete failed!\n" + ex.getMessage()); }
        }
    }

    // ══════════════════════════════════════════════════════
    // PAGE 4 — COMPLAINTS (Insert / Update / Delete)
    // ══════════════════════════════════════════════════════
    DefaultTableModel complaintModel;
    JTable complaintTable;

    JPanel buildComplaintPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(CONTENT_BG);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(CONTENT_BG);
        stats.add(makeStatCard("Open",
            getCount("SELECT COUNT(*) FROM complaints WHERE status='Open'"), DANGER));
        stats.add(makeStatCard("In Progress",
            getCount("SELECT COUNT(*) FROM complaints WHERE status='In Progress'"), WARNING));
        stats.add(makeStatCard("Resolved",
            getCount("SELECT COUNT(*) FROM complaints WHERE status='Resolved'"), SUCCESS));
        page.add(stats, BorderLayout.NORTH);

        String[] cols = {"Complaint ID","Student Name","Date","Description","Status"};
        complaintModel = new DefaultTableModel(cols, 0);
        loadComplaints();
        complaintTable = new JTable(complaintModel);
        styleTable(complaintTable, PURPLE);
        complaintTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) {
                    String s = t.getValueAt(row, 4).toString();
                    setBackground("Resolved".equals(s) ? new Color(212,250,212) :
                                  "Open".equals(s)     ? new Color(255,220,220) :
                                  new Color(255,243,200));
                    setForeground(SIDEBAR_DARK);
                }
                return this;
            }
        });

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));
        JPanel cardHeader = makeCardHeader("Complaint Records", PURPLE);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(WHITE);
        JButton btnInsert = makeActionBtn("+ Insert", SUCCESS);
        JButton btnUpdate = makeActionBtn("✎ Update", WARNING);
        JButton btnDelete = makeActionBtn("✕ Delete", DANGER);
        btnInsert.addActionListener(e -> insertComplaint());
        btnUpdate.addActionListener(e -> updateComplaint());
        btnDelete.addActionListener(e -> deleteComplaint());
        btnRow.add(btnInsert); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        cardHeader.add(btnRow, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);
        card.add(new JScrollPane(complaintTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    void loadComplaints() {
        complaintModel.setRowCount(0);
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT c.complaint_id, s.name, c.complaint_date, c.description, c.status " +
                "FROM complaints c JOIN student s ON c.student_id = s.student_id");
            while (rs.next())
                complaintModel.addRow(new Object[]{
                    rs.getString("complaint_id"), rs.getString("name"),
                    rs.getString("complaint_date"),rs.getString("description"),
                    rs.getString("status")});
        } catch (Exception e) { e.printStackTrace(); }
    }

    void insertComplaint() {
        JTextField fCid  = new JTextField();
        JTextField fSid  = new JTextField();
        JTextField fDate = new JTextField("2024-01-01");
        JTextField fDesc = new JTextField();
        JComboBox<String> fStat = new JComboBox<>(new String[]{"Open","In Progress","Resolved"});

        Object[] fields = {
            "Complaint ID:", fCid, "Student ID:", fSid,
            "Date (YYYY-MM-DD):", fDate,
            "Description:", fDesc, "Status:", fStat
        };

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Insert Complaint", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO complaints VALUES (?,?,?,?,?)");
                ps.setString(1, fCid.getText());
                ps.setString(2, fSid.getText());
                ps.setDate(3, java.sql.Date.valueOf(fDate.getText()));
                ps.setString(4, fDesc.getText());
                ps.setString(5, fStat.getSelectedItem().toString());
                ps.executeUpdate();
                loadComplaints();
                showSuccess("Complaint inserted successfully!");
            } catch (Exception ex) { showError("Insert failed: " + ex.getMessage()); }
        }
    }

    void updateComplaint() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) { showError("Please select a complaint to update!"); return; }
        String cid = complaintModel.getValueAt(row, 0).toString();

        JTextField fDesc = new JTextField(complaintModel.getValueAt(row, 3).toString());
        JComboBox<String> fStat = new JComboBox<>(new String[]{"Open","In Progress","Resolved"});
        fStat.setSelectedItem(complaintModel.getValueAt(row, 4).toString());

        Object[] fields = {"Description:", fDesc, "Status:", fStat};

        int r = JOptionPane.showConfirmDialog(this, fields,
            "Update Complaint: " + cid, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (r == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE complaints SET description=?, status=? WHERE complaint_id=?");
                ps.setString(1, fDesc.getText());
                ps.setString(2, fStat.getSelectedItem().toString());
                ps.setString(3, cid);
                ps.executeUpdate();
                loadComplaints();
                showSuccess("Complaint updated!");
            } catch (Exception ex) { showError("Update failed: " + ex.getMessage()); }
        }
    }

    void deleteComplaint() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) { showError("Please select a complaint to delete!"); return; }
        String cid = complaintModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete complaint " + cid + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                conn.createStatement().executeUpdate(
                    "DELETE FROM complaints WHERE complaint_id='" + cid + "'");
                loadComplaints();
                showSuccess("Complaint deleted!");
            } catch (Exception ex) { showError("Delete failed!\n" + ex.getMessage()); }
        }
    }

    // ══════════════════════════════════════════════════════
    // PAGE 5 — SUMMARY
    // ══════════════════════════════════════════════════════
    JPanel buildSummaryPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(CONTENT_BG);
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel bigCards = new JPanel(new GridLayout(2, 2, 16, 16));
        bigCards.setBackground(CONTENT_BG);
        bigCards.add(makeBigCard("Total Students",
            getCount("SELECT COUNT(*) FROM student"), "Enrolled this year", ACCENT));
        bigCards.add(makeBigCard("Rooms Occupied",
            getCount("SELECT COUNT(*) FROM room WHERE status='Occupied'"), "Out of 8 rooms", SUCCESS));
        bigCards.add(makeBigCard("Fee Collected",
            "Rs." + getSum("SELECT SUM(amount) FROM fee_payment WHERE status='Paid'"),
            "Paid successfully", WARNING));
        bigCards.add(makeBigCard("Open Complaints",
            getCount("SELECT COUNT(*) FROM complaints WHERE status!='Resolved'"),
            "Needs attention", DANGER));
        page.add(bigCards, BorderLayout.CENTER);

        JLabel note = new JLabel(
            "Hostel Management System  |  Dr. MCET  |  DBMS Mini Project 2026  |  Balaji Y",
            SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(TEXT_MUTED);
        page.add(note, BorderLayout.SOUTH);
        return page;
    }

    // ══════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════
    JPanel makeCardHeader(String title, Color accent) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(WHITE);
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(SIDEBAR_DARK);
        h.add(lbl, BorderLayout.WEST);
        return h;
    }

    JPanel makeStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, color),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(120, 130, 150));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 24));
        val.setForeground(SIDEBAR_DARK);
        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    JPanel makeBigCard(String title, String value, String subtitle, Color color) {
        JPanel card = new JPanel(new GridLayout(3, 1));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(new Color(255, 255, 255, 180));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 36));
        v.setForeground(WHITE);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        s.setForeground(new Color(255, 255, 255, 160));
        card.add(t); card.add(v); card.add(s);
        return card;
    }

    JButton makeActionBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 30));
        return btn;
    }

    JButton makeSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_MUTED);
        btn.setBackground(SIDEBAR_MID);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(200, 44));
        btn.setPreferredSize(new Dimension(200, 44));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        return btn;
    }

    void setActiveSidebarBtn(JButton btn) {
        for (JButton b : new JButton[]{btnStudents,btnRooms,btnFees,btnComplaints,btnSummary}) {
            b.setBackground(SIDEBAR_MID); b.setForeground(TEXT_MUTED);
        }
        btn.setBackground(SIDEBAR_ACTIVE); btn.setForeground(WHITE);
    }

    void styleTable(JTable table, Color headerColor) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(WHITE);
        table.setSelectionBackground(new Color(230, 240, 255));
        table.setFillsViewportHeight(true);
        table.setDefaultEditor(Object.class, null);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(SIDEBAR_DARK);
        header.setForeground(WHITE);
        header.setPreferredSize(new Dimension(0, 36));
    }

    Component makeDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(40, 60, 100));
        sep.setMaximumSize(new Dimension(200, 1));
        return sep;
    }

    void showPage(String name) {
        cardLayout.show(contentPanel, name);
        String[] names  = {"STUDENTS","ROOMS","FEES","COMPLAINTS","SUMMARY"};
        String[] labels = {"Students","Room Management","Fee Payment","Complaints","Summary Dashboard"};
        for (int i = 0; i < names.length; i++)
            if (names[i].equals(name)) pageTitleLabel.setText("  " + labels[i]);
    }

    void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    String getCount(String sql) {
        try { ResultSet rs = conn.createStatement().executeQuery(sql);
              if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (Exception e) { e.printStackTrace(); }
        return "0";
    }

    String getSum(String sql) {
        try { ResultSet rs = conn.createStatement().executeQuery(sql);
              if (rs.next()) return String.format("%.0f", rs.getDouble(1));
        } catch (Exception e) { e.printStackTrace(); }
        return "0";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HostelGUI());
    }
}