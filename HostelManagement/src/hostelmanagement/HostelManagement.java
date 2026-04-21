package hostelmanagement;

import java.sql.*;

public class HostelManagement {

    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL      = "jdbc:mysql://localhost:3306/hostel1";
    static final String USER        = "root";
    static final String PASS        = "dbms"; // ← type your MySQL password here

    public static void main(String[] args) {

        Connection conn = null;
        Statement  stmt = null;

        try {
            Class.forName(JDBC_DRIVER);
            System.out.println("✔ Driver loaded.");

            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("✔ Connected to hostel_management!\n");

            stmt = conn.createStatement();

            // ── QUERY 1: All Students ──────────────────────
            System.out.println("========== ALL STUDENTS ==========");
            ResultSet rs1 = stmt.executeQuery("SELECT * FROM student");
            while (rs1.next()) {
                System.out.println("ID: "   + rs1.getString("student_id") +
                                   " | Name: " + rs1.getString("name") +
                                   " | Dept: " + rs1.getString("department") +
                                   " | Phone: "+ rs1.getString("phone"));
            }
            rs1.close();

            // ── QUERY 2: Room Allotment (JOIN) ─────────────
            System.out.println("\n====== STUDENT ROOM ALLOTMENT ======");
            String sql2 = "SELECT s.name, s.department, r.room_number, r.room_type " +
                          "FROM student s " +
                          "JOIN room_allotment a ON s.student_id = a.student_id " +
                          "JOIN room r ON a.room_id = r.room_id";
            ResultSet rs2 = stmt.executeQuery(sql2);
            while (rs2.next()) {
                System.out.println("Name: "  + rs2.getString("name") +
                                   " | Dept: "    + rs2.getString("department") +
                                   " | Room No: " + rs2.getInt("room_number") +
                                   " | Type: "    + rs2.getString("room_type"));
            }
            rs2.close();

            // ── QUERY 3: Pending Fee ───────────────────────
            System.out.println("\n====== PENDING / PARTIAL FEE ======");
            String sql3 = "SELECT s.name, s.phone, f.amount, f.status " +
                          "FROM student s " +
                          "JOIN fee_payment f ON s.student_id = f.student_id " +
                          "WHERE f.status IN ('Pending','Partial')";
            ResultSet rs3 = stmt.executeQuery(sql3);
            while (rs3.next()) {
                System.out.println("Name: "    + rs3.getString("name") +
                                   " | Phone: "  + rs3.getString("phone") +
                                   " | Amount: " + rs3.getDouble("amount") +
                                   " | Status: " + rs3.getString("status"));
            }
            rs3.close();

            // ── QUERY 4: Open Complaints ───────────────────
            System.out.println("\n====== OPEN COMPLAINTS ======");
            String sql4 = "SELECT s.name, c.description, c.status " +
                          "FROM complaints c " +
                          "JOIN student s ON c.student_id = s.student_id " +
                          "WHERE c.status != 'Resolved'";
            ResultSet rs4 = stmt.executeQuery(sql4);
            while (rs4.next()) {
                System.out.println("Student: " + rs4.getString("name") +
                                   " | Issue: "  + rs4.getString("description") +
                                   " | Status: " + rs4.getString("status"));
            }
            rs4.close();

            // ── QUERY 5: Total Fee Collected ───────────────
            System.out.println("\n====== TOTAL FEE COLLECTED ======");
            ResultSet rs5 = stmt.executeQuery(
                "SELECT SUM(amount) AS total FROM fee_payment WHERE status='Paid'");
            if (rs5.next()) {
                System.out.println("Total Collected: Rs." + rs5.getDouble("total"));
            }
            rs5.close();

        } catch (SQLException se) {
            se.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (stmt != null) stmt.close(); } catch (SQLException se) {}
            try {
                if (conn != null) conn.close();
                System.out.println("\n✔ Connection closed. Goodbye!");
            } catch (SQLException se) { se.printStackTrace(); }
        }
    }
}
