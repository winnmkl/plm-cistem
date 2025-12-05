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
public class CollegePanel extends javax.swing.JPanel {
    
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form CollegePanel
     */
    public CollegePanel() {
        initComponents();
        initDB();
    }
    
    private void initDB() {
    con = DBConnection.connect();
    if (con != null) {
        // Changed loadColleges() to filterColleges()
        filterColleges(); 
        
        // Setup existing date listeners
        setupDateListeners(cmbOpenMonth, txtOpenYear, cmbOpenDay);
        setupDateListeners(cmbCloseMonth, txtCloseYear, cmbCloseDay);
    }
}
    
    // --- LOAD ---
    private void loadColleges() {
        try {
            String sql = "SELECT * FROM college WHERE status = 'A' ORDER BY college_code";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            DefaultTableModel model = (DefaultTableModel) tblCollege.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("college_code"),
                    rs.getString("description"),
                    rs.getDate("date_opened"),
                    rs.getDate("date_closed"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // --- ADD ---
    private void addCollege() {
        if (txtCode.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Code required."); return; }
        try {
            String opened = txtOpenYear.getText() + "-" + cmbOpenMonth.getSelectedItem() + "-" + cmbOpenDay.getSelectedItem();
            String closed = txtCloseYear.getText() + "-" + cmbCloseMonth.getSelectedItem() + "-" + cmbCloseDay.getSelectedItem();

            String sql = "INSERT INTO college (college_code, description, date_opened, date_closed, status) "
                       + "VALUES (?, ?, TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'), 'A')";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtCode.getText());
            pst.setString(2, txtDescription.getText());
            pst.setString(3, opened);
            pst.setString(4, closed);
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "College Added!");
            filterColleges(); // <-- UPDATED
            loadColleges();
            clearFields();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- UPDATE ---
    private void updateCollege() {
        if (txtCode.getText().isEmpty()) return;
        try {
            String opened = txtOpenYear.getText() + "-" + cmbOpenMonth.getSelectedItem() + "-" + cmbOpenDay.getSelectedItem();
            String closed = txtCloseYear.getText() + "-" + cmbCloseMonth.getSelectedItem() + "-" + cmbCloseDay.getSelectedItem();

            String sql = "UPDATE college SET description=?, date_opened=TO_DATE(?, 'YYYY-MM-DD'), "
                       + "date_closed=TO_DATE(?, 'YYYY-MM-DD'), status=? WHERE college_code=?";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtDescription.getText());
            pst.setString(2, opened);
            pst.setString(3, closed);
            pst.setString(4, cmbStatus.getSelectedItem().toString());
            pst.setString(5, txtCode.getText());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadColleges();
                filterColleges(); // <-- UPDATED
                clearFields();
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- DELETE ---
    private void deleteCollege() {
        String code = txtCode.getText();
        if (code.isEmpty()) { JOptionPane.showMessageDialog(this, "Select a college."); return; }
        
        if (JOptionPane.showConfirmDialog(this, "Archive " + code + "?") == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("UPDATE college SET status = 'I' WHERE college_code = ?");
                pst.setString(1, code);
                pst.executeUpdate();
                loadColleges();
                filterColleges(); // <-- UPDATED
                clearFields();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- HELPERS ---
    private void fillForm() {
        int row = tblCollege.getSelectedRow();
        if(row == -1) return;
        txtCode.setText(tblCollege.getValueAt(row, 0).toString());
        txtDescription.setText(tblCollege.getValueAt(row, 1).toString());
        cmbStatus.setSelectedItem(tblCollege.getValueAt(row, 4).toString());
        // (Note: Logic to parse dates back to dropdowns can be added here)
    }

    private void clearFields() {
        txtCode.setText(""); txtDescription.setText(""); cmbStatus.setSelectedItem("A");
    }

    private void setupDateListeners(JComboBox m, JTextField y, JComboBox d) {
        m.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) updateDays(m, y, d); });
        y.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { updateDays(m, y, d); }});
    }
    private void updateDays(JComboBox mBox, JTextField yField, JComboBox dBox) {
        String m = (String) mBox.getSelectedItem();
        if (m == null) return;
        int max = 31;
        if(m.equals("04") || m.equals("06") || m.equals("09") || m.equals("11")) max = 30;
        else if (m.equals("02")) {
            int y = 2023;
            try { y = Integer.parseInt(yField.getText()); } catch(Exception e){}
            max = ((y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)) ? 29 : 28;
        }
        Object cur = dBox.getSelectedItem();
        DefaultComboBoxModel<String> mod = new DefaultComboBoxModel<>();
        for(int i=1; i<=max; i++) mod.addElement(i<10?"0"+i:""+i);
        dBox.setModel(mod);
        if(cur != null && Integer.parseInt(cur.toString()) <= max) dBox.setSelectedItem(cur);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    @SuppressWarnings("unchecked")
    
    private void filterColleges() {
    // 1. Get the search text and prepare it for non-case-sensitive matching
    String searchKeyword = txtSearch.getText().trim();
    
    // Default SQL query (shows all active colleges)
    String sql = "SELECT * FROM college WHERE status = 'A'";

    // 2. Append the search filter if the keyword is not the default or empty
    if (searchKeyword.length() > 0 && !searchKeyword.equals("Search Description/Code")) {
        // Use LOWER() on both sides for case-insensitive search
        // Check if the keyword matches college_code OR description
        sql += " AND (LOWER(college_code) LIKE ? OR LOWER(description) LIKE ?)";
    }
    
    sql += " ORDER BY college_code";

    try (PreparedStatement localPst = con.prepareStatement(sql)) {
        
        // 3. Set parameters for the prepared statement
        if (searchKeyword.length() > 0 && !searchKeyword.equals("Search Description/Code")) {
            // The search keyword must be converted to lowercase before binding
            String param = "%" + searchKeyword.toLowerCase() + "%";
            localPst.setString(1, param);
            localPst.setString(2, param);
        }

        try (ResultSet localRs = localPst.executeQuery()) {
            DefaultTableModel model = (DefaultTableModel) tblCollege.getModel();
            model.setRowCount(0);

            while (localRs.next()) {
                model.addRow(new Object[]{
                    localRs.getString("college_code"),
                    localRs.getString("description"),
                    localRs.getDate("date_opened"),
                    localRs.getDate("date_closed"),
                    localRs.getString("status")
                });
            }
        }
    } catch (SQLException e) { 
        System.out.println("Error filtering colleges: " + e.getMessage()); 
    }
}
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCollege = new javax.swing.JTable();
        txtCode = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtDescription = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        cmbOpenMonth = new javax.swing.JComboBox<>();
        cmbOpenDay = new javax.swing.JComboBox<>();
        txtOpenYear = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cmbCloseMonth = new javax.swing.JComboBox<>();
        cmbCloseDay = new javax.swing.JComboBox<>();
        txtCloseYear = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();

        setBackground(new java.awt.Color(250, 248, 247));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setPreferredSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(115, 115, 115));
        jLabel1.setText("COLLEGE MANAGEMENT ");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jScrollPane2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane2MouseClicked(evt);
            }
        });

        tblCollege.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "College Code", "Description", "Date Opened", "Date Closed", "Status"
            }
        ));
        tblCollege.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCollegeMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblCollege);

        add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 670, 370));

        txtCode.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        txtCode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodeActionPerformed(evt);
            }
        });
        add(txtCode, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 130, 210, 24));

        jLabel3.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(108, 24, 11));
        jLabel3.setText("College Code");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 110, 100, -1));

        txtDescription.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        add(txtDescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 250, 210, 24));

        jLabel4.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(108, 24, 11));
        jLabel4.setText("College Description");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 230, 120, -1));

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A", "I" }));
        add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 190, 210, 24));

        jLabel5.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(108, 24, 11));
        jLabel5.setText("Status");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 170, 100, -1));

        cmbOpenMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        add(cmbOpenMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 310, 60, 24));

        cmbOpenDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        cmbOpenDay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOpenDayActionPerformed(evt);
            }
        });
        add(cmbOpenDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 310, 60, 24));

        txtOpenYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        add(txtOpenYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 310, 70, 24));

        jLabel6.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(108, 24, 11));
        jLabel6.setText("Date Closed (MM-DD-YYYY)");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 350, 150, -1));

        jLabel7.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(108, 24, 11));
        jLabel7.setText("Date Opened (MM-DD-YYYY)");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 290, 160, -1));

        cmbCloseMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        add(cmbCloseMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 370, 60, 24));

        cmbCloseDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        add(cmbCloseDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 370, 60, 24));

        txtCloseYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        txtCloseYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCloseYearActionPerformed(evt);
            }
        });
        add(txtCloseYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 370, 70, 24));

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
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 420, 100, -1));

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
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 420, 100, -1));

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
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 460, 210, -1));

        jLabel9.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setText("Edit College");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 70, -1, -1));

        txtSearch.setText("Search Description/Code");
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 200, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodeActionPerformed

    private void cmbOpenDayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOpenDayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOpenDayActionPerformed

    private void txtCloseYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCloseYearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCloseYearActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteCollege();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        addCollege();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateCollege();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void jScrollPane2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane2MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jScrollPane2MouseClicked

    private void tblCollegeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCollegeMouseClicked
        // TODO add your handling code here:
        fillForm();
    }//GEN-LAST:event_tblCollegeMouseClicked

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
filterColleges();
    }//GEN-LAST:event_txtSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbCloseDay;
    private javax.swing.JComboBox<String> cmbCloseMonth;
    private javax.swing.JComboBox<String> cmbOpenDay;
    private javax.swing.JComboBox<String> cmbOpenMonth;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblCollege;
    private javax.swing.JTextField txtCloseYear;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtDescription;
    private javax.swing.JTextField txtOpenYear;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
