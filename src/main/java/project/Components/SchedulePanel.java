/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package project.Components;

import project.Connection.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Winfred Mikhail
 */
public class SchedulePanel extends javax.swing.JPanel {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form SchedulePanel
     */
    public SchedulePanel() {
        initComponents();
        initDB();
    }

    private void initDB() {
    con = DBConnection.connect();
    if (con == null) {
        JOptionPane.showMessageDialog(this, "Critical: Database Connection Failed!");
        return;
    }
 
    // -------------------------------------------------------------
    // INPUT / EDIT Dropdowns (Don't need "All")
    // -------------------------------------------------------------
    loadToCombo("SELECT syear FROM schoolyear ORDER BY syear DESC", cmbSY, "syear", false);
    loadToCombo("SELECT semester FROM semester ORDER BY semester", cmbSem, "semester", false);
    loadToCombo("SELECT college_code FROM college WHERE status='A' ORDER BY college_code", cmbCollege, "college_code", false);
    loadToCombo("SELECT subject_code FROM subject WHERE status='A' ORDER BY subject_code", cmbSubject, "subject_code", false);
    loadFacultyCombo(); // Already implemented correctly
    
    // -------------------------------------------------------------
    // FILTER Dropdowns (Need "All" option)
    // Note: I'm calling loadToCombo with the new 4th parameter (true)
    // -------------------------------------------------------------
    loadToCombo("SELECT syear FROM schoolyear ORDER BY syear DESC", SchoolYear, "syear", true);
    loadToCombo("SELECT semester FROM semester ORDER BY semester", Semester, "semester", true);
    loadToCombo("SELECT college_code FROM college WHERE status='A' ORDER BY college_code", College, "college_code", true);
    // For blocks, you might need a query that loads distinct blocks across all years/semesters/colleges:
    loadToCombo("SELECT DISTINCT block_no FROM subject_schedule ORDER BY block_no", Block, "block_no", true);

    // -------------------------------------------------------------
    // ATTACH LISTENERS FOR AUTOMATIC FILTERING
    // -------------------------------------------------------------
    SchoolYear.addActionListener(e -> filterSchedule());
    Semester.addActionListener(e -> filterSchedule());
    College.addActionListener(e -> filterSchedule());
    Block.addActionListener(e -> filterSchedule());

    // Initial load: Call the filter method, which defaults to 'All' selected
    filterSchedule(); 
}

    private void loadFacultyCombo() {
        try {
            String sql = "SELECT employee_id FROM employee WHERE status='A' AND emp_type='Teaching' ORDER BY employee_id";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            cmbFaculty.removeAllItems();
            while(rs.next()) {
                cmbFaculty.addItem(rs.getString("employee_id"));
            }
        } catch(Exception e) { System.out.println("Faculty Load Error: " + e.getMessage()); }
    }

    // **MODIFIED** loadToCombo - Now includes the addAllOption parameter
    private void loadToCombo(String query, JComboBox box, String colName, boolean addAllOption) {
    // Use try-with-resources for reliable resource closing
    try (PreparedStatement localPst = con.prepareStatement(query);
         ResultSet localRs = localPst.executeQuery()) {

        box.removeAllItems(); // Clear existing items

        // Add "All" option if requested for filter dropdowns
        if (addAllOption) {
            box.addItem("All");
        }

        while(localRs.next()) {
            box.addItem(localRs.getString(colName));
        }

        // Ensure the first item (either "All" or the first actual item) is selected
        if (box.getItemCount() > 0) {
            box.setSelectedIndex(0);
        }

    } catch(SQLException e) {
        System.out.println("Error loading combo box '" + colName + "': " + e.getMessage());
        // You might want a JOptionPane here as well
    }
}

    // =========================================================================
    // 1. LOAD SCHEDULE TABLE
    // =========================================================================
    private void loadSchedule() {
        try {
            String sql = "SELECT * FROM subject_schedule ORDER BY syear, semester, block_no";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            DefaultTableModel model = (DefaultTableModel) tblSchedule.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("syear"),
                    rs.getString("semester"),
                    rs.getString("college_code"),
                    rs.getString("block_no"),
                    rs.getString("subject_code"),
                    rs.getString("day"),
                    rs.getString("time"),
                    rs.getString("room"),
                    rs.getString("type"),
                    rs.getString("sequence_no"),
                    rs.getString("employee_id")
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 2. ADD SCHEDULE
    // =========================================================================
    private void addSchedule() {
        if(txtBlock.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Block required."); return; }
        
        try {
            // --- COMBINE LOGIC ---
            // Time: "07:00-10:00"
            String fullTime = txtTimeStart.getText() + "-" + txtTimeEnd.getText();
            // Room: "GCA 306"
            String fullRoom = cmbBuilding.getSelectedItem().toString() + " " + txtRoomNumber.getText();
            // ---------------------

            String sql = "INSERT INTO subject_schedule (syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, cmbSY.getSelectedItem().toString());
            pst.setString(2, cmbSem.getSelectedItem().toString());
            pst.setString(3, cmbCollege.getSelectedItem().toString());
            pst.setString(4, txtBlock.getText());
            pst.setString(5, cmbSubject.getSelectedItem().toString());
            pst.setString(6, cmbDay.getSelectedItem().toString());
            
            pst.setString(7, fullTime); // Saved as Combined String
            pst.setString(8, fullRoom); // Saved as Combined String
            
            pst.setString(9, cmbType.getSelectedItem().toString());
            pst.setString(10, txtSeq.getText());
            pst.setString(11, cmbFaculty.getSelectedItem().toString());

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Schedule Added!");
            loadSchedule();
            clearFields();
        } catch (Exception e) { 
            JOptionPane.showMessageDialog(this, "Error Adding: " + e.getMessage()); 
        }
    }

    // =========================================================================
    // 3. UPDATE SCHEDULE
    // =========================================================================
    private void updateSchedule() {
        if(txtBlock.getText().isEmpty()) return;
        try {
            // --- COMBINE LOGIC ---
            String fullTime = txtTimeStart.getText() + "-" + txtTimeEnd.getText();
            String fullRoom = cmbBuilding.getSelectedItem().toString() + " " + txtRoomNumber.getText();
            // ---------------------

            String sql = "UPDATE subject_schedule SET day=?, time=?, room=?, type=?, employee_id=?, college_code=? "
                       + "WHERE syear=? AND semester=? AND block_no=? AND subject_code=? AND sequence_no=?";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, cmbDay.getSelectedItem().toString());
            pst.setString(2, fullTime);
            pst.setString(3, fullRoom);
            pst.setString(4, cmbType.getSelectedItem().toString());
            pst.setString(5, cmbFaculty.getSelectedItem().toString());
            pst.setString(6, cmbCollege.getSelectedItem().toString());
            
            // WHERE Keys
            pst.setString(7, cmbSY.getSelectedItem().toString());
            pst.setString(8, cmbSem.getSelectedItem().toString());
            pst.setString(9, txtBlock.getText());
            pst.setString(10, cmbSubject.getSelectedItem().toString());
            pst.setString(11, txtSeq.getText());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadSchedule();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Update Failed: Record keys mismatch.");
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 4. DELETE SCHEDULE
    // =========================================================================
    private void deleteSchedule() {
        if(txtBlock.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
        
        if(JOptionPane.showConfirmDialog(this, "Delete this schedule?") == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM subject_schedule WHERE syear=? AND semester=? AND block_no=? AND subject_code=? AND sequence_no=?";
                pst = con.prepareStatement(sql);
                pst.setString(1, cmbSY.getSelectedItem().toString());
                pst.setString(2, cmbSem.getSelectedItem().toString());
                pst.setString(3, txtBlock.getText());
                pst.setString(4, cmbSubject.getSelectedItem().toString());
                pst.setString(5, txtSeq.getText());
                
                pst.executeUpdate();
                loadSchedule();
                clearFields();
                JOptionPane.showMessageDialog(this, "Deleted!");
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // =========================================================================
    // HELPER: FILL FORM (Includes Splitting)
    // =========================================================================
    private void fillForm() {
        int r = tblSchedule.getSelectedRow();
        if(r == -1) return;
        
        cmbSY.setSelectedItem(tblSchedule.getValueAt(r, 0).toString());
        cmbSem.setSelectedItem(tblSchedule.getValueAt(r, 1).toString());
        cmbCollege.setSelectedItem(tblSchedule.getValueAt(r, 2).toString());
        txtBlock.setText(tblSchedule.getValueAt(r, 3).toString());
        cmbSubject.setSelectedItem(tblSchedule.getValueAt(r, 4).toString());
        cmbDay.setSelectedItem(tblSchedule.getValueAt(r, 5).toString());
        
        // --- SPLIT TIME ---
        String t = tblSchedule.getValueAt(r, 6).toString(); // "07:00-10:00"
        if(t.contains("-")) {
            String[] parts = t.split("-");
            txtTimeStart.setText(parts[0]);
            txtTimeEnd.setText(parts[1]);
        } else {
            txtTimeStart.setText(t);
        }

        // --- SPLIT ROOM ---
        String rm = tblSchedule.getValueAt(r, 7).toString(); // "GCA 306"
        if(rm.contains(" ")) {
            String[] parts = rm.split(" "); // Split by space
            cmbBuilding.setSelectedItem(parts[0]); // GCA
            txtRoomNumber.setText(parts[1]);       // 306
        } else {
            // Fallback if old data has no building
            txtRoomNumber.setText(rm);
        }

        cmbType.setSelectedItem(tblSchedule.getValueAt(r, 8).toString());
        txtSeq.setText(tblSchedule.getValueAt(r, 9).toString());
        cmbFaculty.setSelectedItem(tblSchedule.getValueAt(r, 10).toString());
    }
    
    // =========================================================================
// 1. DYNAMICALLY FILTER AND LOAD SCHEDULE TABLE
// =========================================================================
private void filterSchedule() {
    String selectedSY = SchoolYear.getSelectedItem() == null ? "All" : SchoolYear.getSelectedItem().toString();
    String selectedSem = Semester.getSelectedItem() == null ? "All" : Semester.getSelectedItem().toString();
    String selectedCollege = College.getSelectedItem() == null ? "All" : College.getSelectedItem().toString();
    String selectedBlock = Block.getSelectedItem() == null ? "All" : Block.getSelectedItem().toString();

    // Base SQL query
    String sql = "SELECT * FROM subject_schedule WHERE 1=1"; // 1=1 is a trick to easily append WHERE clauses

    // Build the WHERE clause dynamically
    if (!selectedSY.equals("All")) {
        sql += " AND syear = '" + selectedSY + "'";
    }
    if (!selectedSem.equals("All")) {
        sql += " AND semester = '" + selectedSem + "'";
    }
    if (!selectedCollege.equals("All")) {
        sql += " AND college_code = '" + selectedCollege + "'";
    }
    if (!selectedBlock.equals("All")) {
        sql += " AND block_no = '" + selectedBlock + "'";
    }

    // Add ordering
    sql += " ORDER BY syear, semester, block_no";

    try (PreparedStatement localPst = con.prepareStatement(sql);
         ResultSet localRs = localPst.executeQuery()) {

        DefaultTableModel model = (DefaultTableModel) tblSchedule.getModel();
        model.setRowCount(0);

        while (localRs.next()) {
            model.addRow(new Object[]{
                localRs.getString("syear"),
                localRs.getString("semester"),
                localRs.getString("college_code"),
                localRs.getString("block_no"),
                localRs.getString("subject_code"),
                localRs.getString("day"),
                localRs.getString("time"),
                localRs.getString("room"),
                localRs.getString("type"),
                localRs.getString("sequence_no"),
                localRs.getString("employee_id")
            });
        }
    } catch (Exception e) {
        System.out.println("Filter Schedule Error: " + e.getMessage());
        JOptionPane.showMessageDialog(this, "Failed to load schedule: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private void clearFields() {
        txtBlock.setText(""); txtTimeStart.setText(""); txtTimeEnd.setText(""); txtRoomNumber.setText(""); txtSeq.setText("1");
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSchedule = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        cmbSY = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cmbSem = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cmbCollege = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtBlock = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cmbSubject = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cmbFaculty = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cmbDay = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        txtTimeStart = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtTimeEnd = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        cmbBuilding = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        txtRoomNumber = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        txtSeq = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        Block = new javax.swing.JComboBox<>();
        Semester = new javax.swing.JComboBox<>();
        SchoolYear = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        College = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(250, 248, 247));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(115, 115, 115));
        jLabel1.setText("CLASS SCHEDULE");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        tblSchedule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "School Year", "Semester", "College", "Block", "Subject", "Day", "Time", "Room", "Type", "Seq", "Faculty"
            }
        ));
        tblSchedule.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblScheduleMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSchedule);
        if (tblSchedule.getColumnModel().getColumnCount() > 0) {
            tblSchedule.getColumnModel().getColumn(10).setResizable(false);
        }

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 670, 380));

        jLabel2.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(108, 24, 11));
        jLabel2.setText("School Year");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 100, -1, -1));

        cmbSY.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbSY, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 120, 100, -1));

        jLabel3.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(108, 24, 11));
        jLabel3.setText("Semester");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 100, -1, -1));

        cmbSem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbSem, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 120, 100, -1));

        jLabel4.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(108, 24, 11));
        jLabel4.setText("College");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 280, -1, -1));

        cmbCollege.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbCollege, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 300, 100, -1));

        jLabel5.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(108, 24, 11));
        jLabel5.setText("Block");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 90, 40, -1));

        txtBlock.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtBlock, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 70, 140, 20));

        jLabel6.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(108, 24, 11));
        jLabel6.setText("Subject");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 160, -1, -1));

        cmbSubject.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbSubject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSubjectActionPerformed(evt);
            }
        });
        add(cmbSubject, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 180, 100, -1));

        jLabel7.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(108, 24, 11));
        jLabel7.setText("Faculty");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 160, -1, -1));

        cmbFaculty.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbFaculty, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 180, 100, -1));

        jLabel8.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(108, 24, 11));
        jLabel8.setText("Day");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 220, -1, -1));

        cmbDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sun", "Mon", "Tues", "Wed", "Thurs", "Fri", "Sat" }));
        add(cmbDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 240, 100, -1));

        jLabel9.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setText("End of Class");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 400, -1, -1));

        txtTimeStart.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtTimeStart, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 420, 100, 21));

        jLabel10.setText("-");
        add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 420, -1, -1));

        txtTimeEnd.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtTimeEnd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTimeEndActionPerformed(evt);
            }
        });
        add(txtTimeEnd, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 420, 100, 21));

        jLabel11.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(108, 24, 11));
        jLabel11.setText("Start of Class");
        add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 400, -1, -1));

        jLabel12.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(108, 24, 11));
        jLabel12.setText("Room Number");
        add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 340, -1, -1));

        cmbBuilding.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FIELD", "GA", "GB", "GCA", "GEE", "GK", "GL", "GV", "COMP LAB", "SCI LAB", "GYM", "UAC", "MS TEAMS" }));
        add(cmbBuilding, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 360, 100, -1));

        jLabel13.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(108, 24, 11));
        jLabel13.setText("Building");
        add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 340, -1, -1));

        txtRoomNumber.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtRoomNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 360, 100, 21));

        btnAdd.setBackground(new java.awt.Color(108, 24, 11));
        btnAdd.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.setBorderPainted(false);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 460, 70, 25));

        btnUpdate.setBackground(new java.awt.Color(108, 24, 11));
        btnUpdate.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.setBorderPainted(false);
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(815, 460, 70, 25));

        btnDelete.setBackground(new java.awt.Color(108, 24, 11));
        btnDelete.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Delete");
        btnDelete.setBorderPainted(false);
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 460, 70, 25));

        jLabel14.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(108, 24, 11));
        jLabel14.setText("Sequence");
        add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 280, -1, -1));

        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "F2F", "Online" }));
        add(cmbType, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 240, 100, -1));

        jLabel15.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(108, 24, 11));
        jLabel15.setText("Type");
        add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 220, -1, -1));

        txtSeq.setText("1");
        txtSeq.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtSeq, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 300, 100, 21));

        jLabel16.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(108, 24, 11));
        jLabel16.setText("Edit Schedule");
        add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 30, -1, -1));

        Block.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(Block, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 80, 110, -1));

        Semester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(Semester, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 80, 110, -1));

        SchoolYear.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        SchoolYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SchoolYearActionPerformed(evt);
            }
        });
        add(SchoolYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 80, 110, -1));

        jLabel17.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(108, 24, 11));
        jLabel17.setText("Block/Section");
        add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 73, -1, -1));

        jLabel18.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(108, 24, 11));
        jLabel18.setText("Semester");
        add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 60, -1));

        jLabel19.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(108, 24, 11));
        jLabel19.setText("SY");
        add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 90, 40, -1));

        jLabel20.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(108, 24, 11));
        jLabel20.setText("College");
        add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 90, 40, -1));

        College.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(College, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 80, 110, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void txtTimeEndActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTimeEndActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTimeEndActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        addSchedule();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateSchedule();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteSchedule();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void tblScheduleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblScheduleMouseClicked
        // TODO add your handling code here:
        fillForm();
    }//GEN-LAST:event_tblScheduleMouseClicked

    private void cmbSubjectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubjectActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbSubjectActionPerformed

    private void SchoolYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SchoolYearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SchoolYearActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> Block;
    private javax.swing.JComboBox<String> College;
    private javax.swing.JComboBox<String> SchoolYear;
    private javax.swing.JComboBox<String> Semester;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbBuilding;
    private javax.swing.JComboBox<String> cmbCollege;
    private javax.swing.JComboBox<String> cmbDay;
    private javax.swing.JComboBox<String> cmbFaculty;
    private javax.swing.JComboBox<String> cmbSY;
    private javax.swing.JComboBox<String> cmbSem;
    private javax.swing.JComboBox<String> cmbSubject;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblSchedule;
    private javax.swing.JTextField txtBlock;
    private javax.swing.JTextField txtRoomNumber;
    private javax.swing.JTextField txtSeq;
    private javax.swing.JTextField txtTimeEnd;
    private javax.swing.JTextField txtTimeStart;
    // End of variables declaration//GEN-END:variables
}
