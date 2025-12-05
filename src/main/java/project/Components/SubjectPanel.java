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
public class SubjectPanel extends javax.swing.JPanel {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form SubjectPanel
     */
    public SubjectPanel() {
        initComponents();
        initDB();
    }
    
    private void initDB() {
        con = DBConnection.connect();
        if (con == null) {
            JOptionPane.showMessageDialog(this, "Critical Error: Database Connection Failed!");
            return;
        }
        
        loadSubjects();
        loadColleges(); // Smart Dropdown
        filterSubjects(); // <-- UPDATED
        
        setupDateListeners(cmbOpenMonth, txtOpenYear, cmbOpenDay);
        setupDateListeners(cmbCloseMonth, txtCloseYear, cmbCloseDay);
    }
    
    private void loadSubjects() {
        try {
            String sql = "SELECT * FROM subject WHERE status = 'A' ORDER BY subject_code";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            DefaultTableModel model = (DefaultTableModel) tblSubject.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("subject_code"),
                    rs.getString("description"),
                    rs.getString("units"),
                    rs.getString("curriculum"),
                    rs.getString("college_code"),
                    rs.getString("status"),
                    rs.getDate("date_opened"),
                    rs.getDate("date_closed")
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // --- LOAD COLLEGES TO COMBO ---
    private void loadColleges() {
        try {
            pst = con.prepareStatement("SELECT college_code FROM college WHERE status='A' ORDER BY college_code");
            rs = pst.executeQuery();
            cmbCollege.removeAllItems();
            while(rs.next()){
                cmbCollege.addItem(rs.getString("college_code"));
            }
        } catch(Exception e){}
    }

    // --- ADD ---
    private void addSubject() {
        if (txtCode.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Subject Code required."); return; }
        try {
            String opened = txtOpenYear.getText() + "-" + cmbOpenMonth.getSelectedItem() + "-" + cmbOpenDay.getSelectedItem();
            String closed = txtCloseYear.getText() + "-" + cmbCloseMonth.getSelectedItem() + "-" + cmbCloseDay.getSelectedItem();

            String sql = "INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) "
                       + "VALUES (?, ?, ?, ?, ?, 'A', TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'))";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtCode.getText());
            pst.setString(2, txtDesc.getText());
            pst.setString(3, txtUnits.getText());
            pst.setString(4, txtCurr.getText());
            pst.setString(5, cmbCollege.getSelectedItem().toString());
            pst.setString(6, opened);
            pst.setString(7, closed);
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Subject Added!");
            loadSubjects();
            clearFields();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- UPDATE ---
    private void updateSubject() {
        if (txtCode.getText().isEmpty()) return;
        try {
            String opened = txtOpenYear.getText() + "-" + cmbOpenMonth.getSelectedItem() + "-" + cmbOpenDay.getSelectedItem();
            String closed = txtCloseYear.getText() + "-" + cmbCloseMonth.getSelectedItem() + "-" + cmbCloseDay.getSelectedItem();

            String sql = "UPDATE subject SET description=?, units=?, curriculum=?, college_code=?, status=?, "
                       + "date_opened=TO_DATE(?, 'YYYY-MM-DD'), date_closed=TO_DATE(?, 'YYYY-MM-DD') WHERE subject_code=?";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtDesc.getText());
            pst.setString(2, txtUnits.getText());
            pst.setString(3, txtCurr.getText());
            pst.setString(4, cmbCollege.getSelectedItem().toString());
            pst.setString(5, cmbStatus.getSelectedItem().toString());
            pst.setString(6, opened);
            pst.setString(7, closed);
            pst.setString(8, txtCode.getText());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadSubjects();
                clearFields();
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- DELETE ---
    private void deleteSubject() {
        String code = txtCode.getText();
        if (code.isEmpty()) { JOptionPane.showMessageDialog(this, "Select a subject."); return; }
        
        if (JOptionPane.showConfirmDialog(this, "Archive " + code + "?") == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("UPDATE subject SET status = 'I' WHERE subject_code = ?");
                pst.setString(1, code);
                pst.executeUpdate();
                loadSubjects();
                clearFields();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- HELPERS ---
    private void fillForm() {
        int row = tblSubject.getSelectedRow();
        if(row == -1) return;
        
        txtCode.setText(tblSubject.getValueAt(row, 0).toString());
        txtDesc.setText(tblSubject.getValueAt(row, 1).toString());
        txtUnits.setText(tblSubject.getValueAt(row, 2).toString());
        txtCurr.setText(tblSubject.getValueAt(row, 3).toString());
        cmbCollege.setSelectedItem(tblSubject.getValueAt(row, 4).toString());
        cmbStatus.setSelectedItem(tblSubject.getValueAt(row, 5).toString());
        
        // Handle Dates
        try {
            String open = tblSubject.getValueAt(row, 6).toString(); // 2023-01-01
            String[] parts = open.split("-");
            txtOpenYear.setText(parts[0]); cmbOpenMonth.setSelectedItem(parts[1]); cmbOpenDay.setSelectedItem(String.valueOf(Integer.parseInt(parts[2])));
            
            String close = tblSubject.getValueAt(row, 7).toString();
            if(close != null) {
                parts = close.split("-");
                txtCloseYear.setText(parts[0]); cmbCloseMonth.setSelectedItem(parts[1]); cmbCloseDay.setSelectedItem(String.valueOf(Integer.parseInt(parts[2])));
            }
        } catch(Exception e){}
    }

    private void clearFields() {
        txtCode.setText(""); txtDesc.setText(""); txtUnits.setText(""); txtCurr.setText(""); cmbStatus.setSelectedItem("A");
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
    
    // --- LOAD/FILTER SUBJECTS ---
private void filterSubjects() {
    String searchKeyword = txtSearch.getText().trim();
    String sql = "SELECT * FROM subject WHERE status = 'A'";

    if (searchKeyword.length() > 0 && !searchKeyword.equals("Search Description/Code")) {
        sql += " AND (LOWER(subject_code) LIKE ? OR LOWER(description) LIKE ?)";
    }
    
    sql += " ORDER BY subject_code";

    try (PreparedStatement localPst = con.prepareStatement(sql)) {
        
        if (searchKeyword.length() > 0 && !searchKeyword.equals("Search Description/Code")) {
            String param = "%" + searchKeyword.toLowerCase() + "%";
            localPst.setString(1, param); // subject_code
            localPst.setString(2, param); // description
        }
        
        try (ResultSet localRs = localPst.executeQuery()) {
            DefaultTableModel model = (DefaultTableModel) tblSubject.getModel();
            model.setRowCount(0);

            while (localRs.next()) {
                model.addRow(new Object[]{
                    localRs.getString("subject_code"),
                    localRs.getString("description"),
                    localRs.getString("units"),
                    localRs.getString("curriculum"),
                    localRs.getString("college_code"),
                    localRs.getString("status"),
                    localRs.getDate("date_opened"),
                    localRs.getDate("date_closed")
                });
            }
        }
    } catch (Exception e) { System.out.println("Error filtering subjects: " + e.getMessage()); }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblSubject = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        txtCode = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtDesc = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtUnits = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtCurr = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cmbCollege = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cmbOpenMonth = new javax.swing.JComboBox<>();
        cmbOpenDay = new javax.swing.JComboBox<>();
        txtOpenYear = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cmbCloseMonth = new javax.swing.JComboBox<>();
        cmbCloseDay = new javax.swing.JComboBox<>();
        txtCloseYear = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();

        setBackground(new java.awt.Color(250, 248, 247));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblSubject.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Code", "Description", "Units", "Curriculum", "College", "Status", "Date Opened", "Date Closed"
            }
        ));
        tblSubject.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSubjectMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSubject);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 670, 370));

        jLabel1.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(115, 115, 115));
        jLabel1.setText("SUBJECT MANAGEMENT");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        txtCode.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtCode, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 110, 210, 23));

        jLabel3.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(108, 24, 11));
        jLabel3.setText("Description");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 150, -1, -1));

        txtDesc.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtDesc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDescActionPerformed(evt);
            }
        });
        add(txtDesc, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 170, 210, 23));

        jLabel4.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(108, 24, 11));
        jLabel4.setText("Units");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 210, -1, -1));

        txtUnits.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtUnits, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 230, 100, 23));

        jLabel5.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(108, 24, 11));
        jLabel5.setText("Curriculum");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 210, -1, -1));

        txtCurr.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtCurr, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 230, 100, 23));

        jLabel6.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(108, 24, 11));
        jLabel6.setText("College");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 270, -1, -1));

        cmbCollege.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        add(cmbCollege, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 290, 100, -1));

        jLabel7.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(108, 24, 11));
        jLabel7.setText("Status");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 270, -1, -1));

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A", "I" }));
        add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 290, 100, -1));

        jLabel8.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(108, 24, 11));
        jLabel8.setText("Date Closed(MM-DD-YYYY)");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 390, -1, -1));

        cmbOpenMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        add(cmbOpenMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 350, 60, -1));

        cmbOpenDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        add(cmbOpenDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 350, 60, -1));

        txtOpenYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        add(txtOpenYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 350, 70, 23));

        jLabel9.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setText("Date Opened(MM-DD-YYYY)");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 330, -1, -1));

        cmbCloseMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        add(cmbCloseMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 410, 60, -1));

        cmbCloseDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        add(cmbCloseDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 410, 60, -1));

        txtCloseYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtCloseYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCloseYearActionPerformed(evt);
            }
        });
        add(txtCloseYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 410, 70, 23));

        btnAdd.setBackground(new java.awt.Color(108, 24, 11));
        btnAdd.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 450, 74, 25));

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
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 450, 74, 25));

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
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 450, 74, 25));

        jLabel11.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(108, 24, 11));
        jLabel11.setText("Edit Subject");
        add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 60, -1, -1));

        jLabel10.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(108, 24, 11));
        jLabel10.setText("Subject Code");
        add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 90, -1, -1));

        txtSearch.setText("Search Description/Code");
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 200, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void txtDescActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescActionPerformed

    private void txtCloseYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCloseYearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCloseYearActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        addSubject();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateSubject();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteSubject();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void tblSubjectMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSubjectMouseClicked
        // TODO add your handling code here:
        fillForm();
    }//GEN-LAST:event_tblSubjectMouseClicked

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
        filterSubjects();
    }//GEN-LAST:event_txtSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbCloseDay;
    private javax.swing.JComboBox<String> cmbCloseMonth;
    private javax.swing.JComboBox<String> cmbCollege;
    private javax.swing.JComboBox<String> cmbOpenDay;
    private javax.swing.JComboBox<String> cmbOpenMonth;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblSubject;
    private javax.swing.JTextField txtCloseYear;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtCurr;
    private javax.swing.JTextField txtDesc;
    private javax.swing.JTextField txtOpenYear;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtUnits;
    // End of variables declaration//GEN-END:variables
}
