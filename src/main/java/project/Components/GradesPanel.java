/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package project.Components;

import project.Connection.DBConnection;
import java.sql.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Winfred Mikhail
 */
public class GradesPanel extends javax.swing.JPanel {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form GradesPanel
     */
    public GradesPanel() {
        initComponents();
        initDB();
    }

  private void initDB() {
    con = DBConnection.connect();
    if (con == null) {
        JOptionPane.showMessageDialog(this, "Critical: Database Connection Failed!");
        return;
    }
    // Note: loadGrades() must be called *after* all combos are loaded and listeners are set, 
    // but we will keep it here for now if it's required for table initialization.
    // loadGrades(); 
    // Populate Input/Edit Dropdowns (DO NOT add "All" option)
    loadToCombo("SELECT syear FROM schoolyear ORDER BY syear DESC", cmbSY, "syear", false);
    loadToCombo("SELECT semester FROM semester ORDER BY semester", cmbSem, "semester", false);
    loadToCombo("SELECT subject_code FROM subject WHERE status='A' ORDER BY subject_code", cmbSubject, "subject_code", false);
    loadToCombo("SELECT student_no FROM student WHERE status='A' ORDER BY lastname", cmbStudent, "student_no", false);
    // Populate Filter Dropdowns (MUST add "All" option for filtering logic to work)
    loadToCombo("SELECT syear FROM schoolyear ORDER BY syear DESC", SchoolYear, "syear", true);
    loadToCombo("SELECT semester FROM semester ORDER BY semester", Semester, "semester", true);
    
    // Load Distinct Blocks from Schedule Table (assuming 'cmbBlock' is an input combo)
    loadBlocks();
    // Auto-fill Name Listener
    cmbStudent.addActionListener(e -> fetchStudentName());
    
    // ADD LISTENERS FOR FILTERING (This is where the user interacts)
   
    // Load the initial data, which will use the default "All" filter selection
    loadGrades(); 
}

    private void loadToCombo(String query, JComboBox box, String colName, boolean addAllOption) {
    box.removeAllItems(); // Clear existing items
    
    // Add "All" option if requested for filter dropdowns
    if (addAllOption) {
        box.addItem("All");
    }

    // Use try-with-resources for automatic resource closing (best practice)
    try (PreparedStatement localPst = con.prepareStatement(query);
         ResultSet localRs = localPst.executeQuery()) {
        
        while(localRs.next()) {
            box.addItem(localRs.getString(colName));
        }
        
        // After loading, ensure the first item ("All") is selected if present
        if (addAllOption && box.getItemCount() > 0) {
            box.setSelectedIndex(0);
        }
        
    } catch(SQLException e) {
        // Handle the error gracefully
        System.out.println("Error loading combo box '" + colName + "': " + e.getMessage());
        JOptionPane.showMessageDialog(this, "Failed to load data for " + colName, "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private void loadBlocks() {
        try {
            // Get unique blocks from the schedule
            pst = con.prepareStatement("SELECT DISTINCT block_no FROM subject_schedule ORDER BY block_no");
            rs = pst.executeQuery();
            cmbBlock.removeAllItems();
            while(rs.next()) cmbBlock.addItem(rs.getString("block_no"));
        } catch(Exception e) {}
    }

    private void fetchStudentName() {
        try {
            if(cmbStudent.getSelectedItem() == null) return;
            String id = cmbStudent.getSelectedItem().toString();
            pst = con.prepareStatement("SELECT lastname, firstname FROM student WHERE student_no=?");
            pst.setString(1, id);
            ResultSet r = pst.executeQuery();
            if(r.next()) {
                txtName.setText(r.getString("lastname") + ", " + r.getString("firstname"));
            }
        } catch(Exception e) {}
    }

    // =========================================================================
    // 1. LOAD GRADES (With Remark Calculation)
    // =========================================================================
    private void loadGrades() {
        try {
            String sql = "SELECT g.*, s.lastname, s.firstname FROM grades g "
                       + "JOIN student s ON g.student_no = s.student_no "
                       + "ORDER BY g.syear, g.semester, s.lastname";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            DefaultTableModel model = (DefaultTableModel) tblGrades.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                String fullName = rs.getString("lastname") + ", " + rs.getString("firstname");
                String grade = rs.getString("grade");
                String remark = getRemark(grade); // Auto-calculate

                model.addRow(new Object[]{
                    rs.getString("syear"),
                    rs.getString("semester"),
                    rs.getString("student_no"),
                    fullName,
                    rs.getString("subject_code"),
                    rs.getString("block_no"),
                    grade,
                    remark
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 2. ADD GRADE
    // =========================================================================
    private void addGrade() {
        if(txtName.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Select a student."); return; }
        try {
            String sql = "INSERT INTO grades (syear, semester, student_no, subject_code, block_no, grade) VALUES (?, ?, ?, ?, ?, ?)";
            pst = con.prepareStatement(sql);
            pst.setString(1, cmbSY.getSelectedItem().toString());
            pst.setString(2, cmbSem.getSelectedItem().toString());
            pst.setString(3, cmbStudent.getSelectedItem().toString());
            pst.setString(4, cmbSubject.getSelectedItem().toString());
            pst.setString(5, cmbBlock.getSelectedItem().toString());
            pst.setString(6, cmbGrade.getSelectedItem().toString());
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Grade Added!");
            loadGrades();
            clearFields();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 3. UPDATE GRADE
    // =========================================================================
    private void updateGrade() {
        if(txtName.getText().isEmpty()) return;
        try {
            // We update the Grade and Block based on the 4 Primary Keys
            String sql = "UPDATE grades SET grade=?, block_no=? WHERE syear=? AND semester=? AND student_no=? AND subject_code=?";
            pst = con.prepareStatement(sql);
            pst.setString(1, cmbGrade.getSelectedItem().toString());
            pst.setString(2, cmbBlock.getSelectedItem().toString());
            
            // Keys
            pst.setString(3, cmbSY.getSelectedItem().toString());
            pst.setString(4, cmbSem.getSelectedItem().toString());
            pst.setString(5, cmbStudent.getSelectedItem().toString());
            pst.setString(6, cmbSubject.getSelectedItem().toString());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadGrades();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Update Failed. Record keys not found.");
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 4. DELETE GRADE
    // =========================================================================
    private void deleteGrade() {
        if(txtName.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
        
        if(JOptionPane.showConfirmDialog(this, "Delete this grade?") == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM grades WHERE syear=? AND semester=? AND student_no=? AND subject_code=?";
                pst = con.prepareStatement(sql);
                pst.setString(1, cmbSY.getSelectedItem().toString());
                pst.setString(2, cmbSem.getSelectedItem().toString());
                pst.setString(3, cmbStudent.getSelectedItem().toString());
                pst.setString(4, cmbSubject.getSelectedItem().toString());
                
                pst.executeUpdate();
                loadGrades();
                clearFields();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- HELPER ---
    private String getRemark(String grade) {
        if (grade == null) return "";
        try {
            double g = Double.parseDouble(grade);
            if (g <= 3.00) return "Passed";
            else return "Failed";
        } catch (NumberFormatException e) { return grade; }
    }

    private void fillForm() {
        int r = tblGrades.getSelectedRow();
        if(r == -1) return;
        
        cmbSY.setSelectedItem(tblGrades.getValueAt(r, 0).toString());
        cmbSem.setSelectedItem(tblGrades.getValueAt(r, 1).toString());
        cmbStudent.setSelectedItem(tblGrades.getValueAt(r, 2).toString());
        // Name auto-fills via listener
        cmbSubject.setSelectedItem(tblGrades.getValueAt(r, 4).toString());
        cmbBlock.setSelectedItem(tblGrades.getValueAt(r, 5).toString());
        cmbGrade.setSelectedItem(tblGrades.getValueAt(r, 6).toString());
    }

    private void clearFields() {
        txtName.setText(""); 
    }
    
private void filterGradesByTerm() {
    // 1. Get Selections from UI. ***FIX: Use SchoolYear and Semester***
    if (SchoolYear.getSelectedItem() == null || Semester.getSelectedItem() == null) {
        // If combos aren't loaded yet, just return
        return; 
    }
    
    String selectedYear = SchoolYear.getSelectedItem().toString();
    String selectedSemester = Semester.getSelectedItem().toString();
    
    // Check for "All" or null/empty selections to form the base query
    String sql = "SELECT g.*, s.lastname, s.firstname "
               + "FROM grades g " 
               + "JOIN student s ON g.student_no = s.student_no "
               + "WHERE 1=1 "; 

    int paramIndex = 1; 
    
    // 2. Build the WHERE clause dynamically
    if (!selectedYear.equals("All")) {
        sql += " AND g.syear = ?";
    }
    
    if (!selectedSemester.equals("All")) {
        sql += " AND g.semester = ?";
    }
    
    sql += " ORDER BY g.syear, g.semester, s.lastname";
    
    // ... rest of the try-catch block is correct ...
    try (PreparedStatement pst = con.prepareStatement(sql)) {
        
        // 3. Set the parameters
        if (!selectedYear.equals("All")) {
            pst.setString(paramIndex++, selectedYear);
        }
        
        if (!selectedSemester.equals("All")) {
            pst.setString(paramIndex++, selectedSemester);
        }

        try (ResultSet rs = pst.executeQuery()) {
            DefaultTableModel model = (DefaultTableModel) tblGrades.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                String fullName = rs.getString("lastname") + ", " + rs.getString("firstname");
                String grade = rs.getString("grade");
                String remark = getRemark(grade);

                model.addRow(new Object[]{
                    rs.getString("syear"),
                    rs.getString("semester"),
                    rs.getString("student_no"),
                    fullName,
                    rs.getString("subject_code"),
                    rs.getString("block_no"),
                    grade,
                    remark
                });
            }
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage(), "SQL Error", JOptionPane.ERROR_MESSAGE);
    }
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
        tblGrades = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        cmbSY = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cmbSem = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cmbStudent = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cmbSubject = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cmbBlock = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cmbGrade = new javax.swing.JComboBox<>();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        Semester = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        SchoolYear = new javax.swing.JComboBox<>();
        Set = new javax.swing.JButton();

        setBackground(new java.awt.Color(250, 248, 247));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(115, 115, 115));
        jLabel1.setText("STUDENT GRADES");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jScrollPane1.setBackground(new java.awt.Color(250, 248, 247));

        tblGrades.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "School Year", "Semester", "Student No", "Name", "Subject", "Block", "Grade", "Remark"
            }
        ));
        tblGrades.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblGradesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblGrades);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 670, 370));

        jLabel2.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(108, 24, 11));
        jLabel2.setText("School Year");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 170, -1, -1));

        cmbSY.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbSY, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 190, 100, 24));

        jLabel3.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(108, 24, 11));
        jLabel3.setText("Semester");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 170, -1, -1));

        cmbSem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbSem, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 190, 100, 24));

        jLabel4.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(108, 24, 11));
        jLabel4.setText("Student No.");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 230, -1, -1));

        cmbStudent.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbStudent, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 250, 100, 24));

        jLabel5.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(108, 24, 11));
        jLabel5.setText("Semester");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 100, 50, -1));

        txtName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtName, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 130, 230, 24));

        jLabel6.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(108, 24, 11));
        jLabel6.setText("Block");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 290, -1, -1));

        cmbSubject.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbSubject, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 250, 100, 24));

        jLabel7.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(108, 24, 11));
        jLabel7.setText("Subject");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 230, -1, -1));

        cmbBlock.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbBlock, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 310, 100, 24));

        jLabel8.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(108, 24, 11));
        jLabel8.setText("Grade");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 290, -1, -1));

        cmbGrade.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1.00", "1.25", "1.50", "1.75", "2.00", "2.25", "2.50", "2.75", "3.00", "5.00", "INC", "DRP" }));
        add(cmbGrade, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 310, 100, 24));

        btnAdd.setBackground(new java.awt.Color(108, 24, 11));
        btnAdd.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 370, 110, -1));

        btnUpdate.setBackground(new java.awt.Color(108, 24, 11));
        btnUpdate.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 370, 110, -1));

        btnDelete.setBackground(new java.awt.Color(108, 24, 11));
        btnDelete.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 410, 230, -1));

        jLabel9.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setText("Edit Grades");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 80, -1, -1));

        Semester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        Semester.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SemesterActionPerformed(evt);
            }
        });
        add(Semester, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, -1, -1));

        jLabel10.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(108, 24, 11));
        jLabel10.setText("Name");
        add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 110, -1, -1));

        jLabel11.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(108, 24, 11));
        jLabel11.setText("SY");
        add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 100, 30, -1));

        SchoolYear.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        SchoolYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SchoolYearActionPerformed(evt);
            }
        });
        add(SchoolYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, -1, -1));

        Set.setBackground(new java.awt.Color(108, 24, 11));
        Set.setForeground(new java.awt.Color(255, 255, 255));
        Set.setText("SET");
        Set.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SetActionPerformed(evt);
            }
        });
        add(Set, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 90, 80, 20));
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        addGrade();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateGrade();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteGrade();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void tblGradesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblGradesMouseClicked
        // TODO add your handling code here:
        fillForm();
    }//GEN-LAST:event_tblGradesMouseClicked

    private void SemesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SemesterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SemesterActionPerformed

    private void SchoolYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SchoolYearActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_SchoolYearActionPerformed

    private void SetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SetActionPerformed
        // TODO add your handling code here:
        filterGradesByTerm();
    }//GEN-LAST:event_SetActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> SchoolYear;
    private javax.swing.JComboBox<String> Semester;
    private javax.swing.JButton Set;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbBlock;
    private javax.swing.JComboBox<String> cmbGrade;
    private javax.swing.JComboBox<String> cmbSY;
    private javax.swing.JComboBox<String> cmbSem;
    private javax.swing.JComboBox<String> cmbStudent;
    private javax.swing.JComboBox<String> cmbSubject;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblGrades;
    private javax.swing.JTextField txtName;
    // End of variables declaration//GEN-END:variables
}
