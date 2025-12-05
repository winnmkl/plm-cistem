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
public class StudentPanel extends javax.swing.JPanel {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form StudentPanel
     */
    public StudentPanel() {
        initComponents();
        initDB();
    }

   private void initDB() {
        con = DBConnection.connect();
        if (con != null) {
            loadStudents();
            loadCoursesToCombo();
            // Setup smart date dropdowns
            setupDateListeners(cmbBirthMonth, txtBirthYear, cmbBirthDay);
            setupDateListeners(cmbStartMonth, txtStartYear, cmbStartDay);
            setupDateListeners(cmbGradMonth, txtGradYear, cmbGradDay);
        }
    }

    //-- LOAD COURSES TO COMBO
   private void loadCoursesToCombo() {
        try {
            pst = con.prepareStatement("SELECT course_code FROM course WHERE status = 'A' ORDER BY course_code");
            rs = pst.executeQuery();
            cmbCourse.removeAllItems();
            while(rs.next()) cmbCourse.addItem(rs.getString("course_code"));
        } catch (Exception e) {}
    }

    // =========================================================================
    // 1. LOAD DATA
    // =========================================================================
    private void loadStudents() {
        try {
            String sql = "SELECT * FROM student WHERE status = 'A' ORDER BY lastname";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblStudents.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                String mid = rs.getString("middlename");
                String fullName = rs.getString("lastname") + ", " + rs.getString("firstname") + " " + (mid == null ? "" : mid);

                model.addRow(new Object[]{
                    rs.getString("student_no"), fullName, rs.getString("email"), rs.getString("gender"),
                    rs.getString("course_code"), 
                    rs.getInt("year_level"), // <--- Get as Integer now
                    rs.getString("cp_num"), rs.getString("address"),
                    rs.getDate("bday"), rs.getString("status"), rs.getString("student_type"), 
                    rs.getDate("date_started"), rs.getDate("date_graduated")
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 2. ADD STUDENT (Updated for Integer)
    // =========================================================================
    private void addStudent() {
        if (txtStudentNo.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Student No required."); return; }
        try {
            String bday = txtBirthYear.getText() + "-" + cmbBirthMonth.getSelectedItem() + "-" + cmbBirthDay.getSelectedItem();
            String started = txtStartYear.getText() + "-" + cmbStartMonth.getSelectedItem() + "-" + cmbStartDay.getSelectedItem();
            String graduated = txtGradYear.getText() + "-" + cmbGradMonth.getSelectedItem() + "-" + cmbGradDay.getSelectedItem();

            String sql = "INSERT INTO student (student_no, lastname, firstname, middlename, email, gender, course_code, year_level, "
                       + "cp_num, address, bday, status, student_type, date_started, date_graduated) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), 'A', ?, TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'))";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtStudentNo.getText());
            pst.setString(2, txtLastName.getText());
            pst.setString(3, txtFirstName.getText());
            pst.setString(4, txtMiddleName.getText());
            pst.setString(5, txtEmail.getText());
            pst.setString(6, cmbGender.getSelectedItem().toString());
            pst.setString(7, cmbCourse.getSelectedItem().toString());
            
            // Parse Year Level to Integer
            int yl = Integer.parseInt(cmbYearLevel.getSelectedItem().toString());
            pst.setInt(8, yl); 
            
            pst.setString(9, txtMobile.getText());
            pst.setString(10, txtAddress.getText());
            pst.setString(11, bday);
            pst.setString(12, cmbStudentType.getSelectedItem().toString());
            pst.setString(13, started);
            pst.setString(14, graduated);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Added!");
            loadStudents();
            clearFields();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // =========================================================================
    // 3. UPDATE STUDENT (Updated for Integer)
    // =========================================================================
    private void updateStudent() {
        if (txtStudentNo.getText().isEmpty()) return;
        try {
            String bday = txtBirthYear.getText() + "-" + cmbBirthMonth.getSelectedItem() + "-" + cmbBirthDay.getSelectedItem();
            String started = txtStartYear.getText() + "-" + cmbStartMonth.getSelectedItem() + "-" + cmbStartDay.getSelectedItem();
            String graduated = txtGradYear.getText() + "-" + cmbGradMonth.getSelectedItem() + "-" + cmbGradDay.getSelectedItem();

            String sql = "UPDATE student SET lastname=?, firstname=?, middlename=?, email=?, gender=?, course_code=?, year_level=?, "
                       + "cp_num=?, address=?, bday=TO_DATE(?, 'YYYY-MM-DD'), student_type=?, "
                       + "date_started=TO_DATE(?, 'YYYY-MM-DD'), date_graduated=TO_DATE(?, 'YYYY-MM-DD'), status=? "
                       + "WHERE student_no=?";

            pst = con.prepareStatement(sql);
            pst.setString(1, txtLastName.getText());
            pst.setString(2, txtFirstName.getText());
            pst.setString(3, txtMiddleName.getText());
            pst.setString(4, txtEmail.getText());
            pst.setString(5, cmbGender.getSelectedItem().toString());
            pst.setString(6, cmbCourse.getSelectedItem().toString());
            
            // Parse Year Level to Integer
            int yl = Integer.parseInt(cmbYearLevel.getSelectedItem().toString());
            pst.setInt(7, yl);
            
            pst.setString(8, txtMobile.getText());
            pst.setString(9, txtAddress.getText());
            pst.setString(10, bday);
            pst.setString(11, cmbStudentType.getSelectedItem().toString());
            pst.setString(12, started);
            pst.setString(13, graduated);
            pst.setString(14, cmbStatus.getSelectedItem().toString());
            pst.setString(15, txtStudentNo.getText());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadStudents();
                clearFields();
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- DELETE ---
    private void deleteStudent() {
        String id = txtStudentNo.getText();
        if(id.isEmpty()) { JOptionPane.showMessageDialog(this, "Select a student."); return; }
        if(JOptionPane.showConfirmDialog(this, "Archive " + id + "?") == JOptionPane.YES_OPTION){
            try {
                pst = con.prepareStatement("UPDATE student SET status = 'I' WHERE student_no = ?");
                pst.setString(1, id);
                pst.executeUpdate();
                loadStudents();
                clearFields();
            } catch(Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- FILL FORM ---
    private void fillFormFromSelection() {
        int row = tblStudents.getSelectedRow();
        if (row == -1) return;
        String id = tblStudents.getValueAt(row, 0).toString();
        try {
            pst = con.prepareStatement("SELECT * FROM student WHERE student_no = ?");
            pst.setString(1, id);
            ResultSet rs2 = pst.executeQuery();
            if(rs2.next()) {
                txtStudentNo.setText(rs2.getString("student_no"));
                txtLastName.setText(rs2.getString("lastname"));
                txtFirstName.setText(rs2.getString("firstname"));
                txtMiddleName.setText(rs2.getString("middlename"));
                txtEmail.setText(rs2.getString("email"));
                txtMobile.setText(rs2.getString("cp_num"));
                txtAddress.setText(rs2.getString("address"));
                cmbCourse.setSelectedItem(rs2.getString("course_code"));
                cmbGender.setSelectedItem(rs2.getString("gender"));
                cmbStatus.setSelectedItem(rs2.getString("status"));
                
                // Load Year Level (Convert Int to String for Combo)
                int yl = rs2.getInt("year_level");
                cmbYearLevel.setSelectedItem(String.valueOf(yl));
                
                String type = rs2.getString("student_type");
                if(type != null) cmbStudentType.setSelectedItem(type);
                
                parseDateToFields(rs2.getDate("bday"), cmbBirthMonth, cmbBirthDay, txtBirthYear);
                parseDateToFields(rs2.getDate("date_started"), cmbStartMonth, cmbStartDay, txtStartYear);
                parseDateToFields(rs2.getDate("date_graduated"), cmbGradMonth, cmbGradDay, txtGradYear);
            }
        } catch (Exception e) {}
    }

    private void parseDateToFields(java.sql.Date d, JComboBox m, JComboBox day, JTextField y) {
        if(d == null) return;
        String[] parts = d.toString().split("-");
        y.setText(parts[0]);
        m.setSelectedItem(parts[1]);
        day.setSelectedItem(String.valueOf(Integer.parseInt(parts[2])));
    }

    private void clearFields() {
        txtStudentNo.setText(""); txtLastName.setText(""); txtFirstName.setText(""); txtMiddleName.setText(""); 
        txtEmail.setText(""); txtMobile.setText(""); txtAddress.setText(""); 
        cmbStatus.setSelectedItem("A"); cmbStudentType.setSelectedIndex(0); cmbYearLevel.setSelectedIndex(0);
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
    
 private void searchStudents() {
    String searchKey = txtSearch.getText().trim().toLowerCase(); 

    if (searchKey.isEmpty()) {
        loadStudents();
        return;
    }

    String wildcardSearch = "%" + searchKey + "%";
    
    try {
        String sql = "SELECT * FROM student WHERE status = 'A' AND " 
                   + "(LOWER(lastname) LIKE ? OR LOWER(firstname) LIKE ? OR LOWER(middlename) LIKE ? OR LOWER(student_no) LIKE ?) "
                   + "ORDER BY lastname";
        
        pst = con.prepareStatement(sql);
        
        pst.setString(1, wildcardSearch); 
        pst.setString(2, wildcardSearch);
        pst.setString(3, wildcardSearch); 
        pst.setString(4, wildcardSearch); 
        
        rs = pst.executeQuery();
        
        DefaultTableModel model = (DefaultTableModel) tblStudents.getModel();
        model.setRowCount(0); 

        while (rs.next()) {
            String mid = rs.getString("middlename");
            String fullName = rs.getString("lastname") + ", " + 
                              rs.getString("firstname") + " " + 
                              (mid == null ? "" : mid);
            
            model.addRow(new Object[]{
                rs.getString("student_no"), 
                fullName, 
                rs.getString("email"), 
                rs.getString("gender"),
                rs.getString("course_code"), 
                rs.getInt("year_level"),    
                rs.getString("cp_num"), 
                rs.getString("address"), 
                rs.getDate("bday"),
                rs.getString("status"), 
                rs.getString("student_type"), 
                rs.getDate("date_started"), 
                rs.getDate("date_graduated")  
            });
        }
        
    } catch (SQLException e) { 
        JOptionPane.showMessageDialog(this, "Database Search Error: " + e.getMessage(), "SQL Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace(); 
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

        jScrollPane1 = new javax.swing.JScrollPane();
        tblStudents = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        pnlFormContainer = new javax.swing.JPanel();
        txtStudentNo = new javax.swing.JTextField();
        txtMiddleName = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtLastName = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        txtFirstName = new javax.swing.JTextField();
        cmbStudentType = new javax.swing.JComboBox<>();
        jLabel25 = new javax.swing.JLabel();
        txtBirthYear = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        cmbBirthMonth = new javax.swing.JComboBox<>();
        jLabel32 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        cmbGender = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        cmbCourse = new javax.swing.JComboBox<>();
        cmbStatus = new javax.swing.JComboBox<>();
        cmbYearLevel = new javax.swing.JComboBox<>();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        cmbBirthDay = new javax.swing.JComboBox<>();
        txtMobile = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        cmbStartMonth = new javax.swing.JComboBox<>();
        cmbStartDay = new javax.swing.JComboBox<>();
        txtStartYear = new javax.swing.JTextField();
        cmbGradMonth = new javax.swing.JComboBox<>();
        cmbGradDay = new javax.swing.JComboBox<>();
        txtGradYear = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        btnUpdate = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();

        setBackground(new java.awt.Color(250, 248, 247));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setPreferredSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        tblStudents.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Student No", "Name", "Email", "Gender", "Course", "Year Level", "Mobile", "Address", "Birthdate", "Status", "Type", "Date Started", "Date Graduated"
            }
        ));
        tblStudents.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblStudentsMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblStudents);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 670, 370));

        jLabel18.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(115, 115, 115));
        jLabel18.setText("STUDENT MANAGEMENT ");
        add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlFormContainer.setBackground(new java.awt.Color(250, 248, 247));
        pnlFormContainer.setPreferredSize(new java.awt.Dimension(285, 586));
        pnlFormContainer.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtStudentNo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtStudentNo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStudentNoActionPerformed(evt);
            }
        });
        pnlFormContainer.add(txtStudentNo, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 26, 120, 24));

        txtMiddleName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtMiddleName, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 146, 120, 24));

        jLabel28.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(108, 24, 11));
        jLabel28.setText("Address");
        pnlFormContainer.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 246, 100, -1));

        jLabel14.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(108, 24, 11));
        jLabel14.setText("Status");
        pnlFormContainer.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(214, 365, 50, -1));

        txtLastName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtLastName, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 86, 120, 24));

        jLabel30.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(108, 24, 11));
        jLabel30.setText("Email");
        pnlFormContainer.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 305, 100, -1));

        txtFirstName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtFirstName, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 86, 120, 24));

        cmbStudentType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Regular", "Irregular" }));
        cmbStudentType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStudentTypeActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbStudentType, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 26, 120, -1));

        jLabel25.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(108, 24, 11));
        jLabel25.setText("Mobile");
        pnlFormContainer.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 305, 100, -1));

        txtBirthYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtBirthYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 206, 94, 24));

        jLabel23.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(108, 24, 11));
        jLabel23.setText("Gender");
        pnlFormContainer.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 126, 50, -1));

        cmbBirthMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        cmbBirthMonth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbBirthMonthActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbBirthMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 206, 74, -1));

        jLabel32.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(108, 24, 11));
        jLabel32.setText("Year Level");
        pnlFormContainer.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(149, 365, 79, -1));

        jLabel22.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(108, 24, 11));
        jLabel22.setText("Student No.");
        pnlFormContainer.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 6, 100, -1));

        txtAddress.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtAddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 265, 248, 24));

        cmbGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "M", "F" }));
        cmbGender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbGenderActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbGender, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 146, 120, 24));

        jLabel21.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(108, 24, 11));
        jLabel21.setText("First Name");
        pnlFormContainer.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 66, 100, -1));

        cmbCourse.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlFormContainer.add(cmbCourse, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 385, 122, -1));

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A", "I" }));
        pnlFormContainer.add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(214, 385, 50, -1));

        cmbYearLevel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5" }));
        cmbYearLevel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbYearLevelActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbYearLevel, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 385, 58, -1));

        jLabel26.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(108, 24, 11));
        jLabel26.setText("Middle Name");
        pnlFormContainer.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 126, 100, -1));

        jLabel27.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(108, 24, 11));
        jLabel27.setText("Birthdate (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 186, 150, -1));

        jLabel24.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(108, 24, 11));
        jLabel24.setText("Last Name");
        pnlFormContainer.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 66, 100, -1));

        txtEmail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEmailActionPerformed(evt);
            }
        });
        pnlFormContainer.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 325, 122, 24));

        jLabel29.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(108, 24, 11));
        jLabel29.setText("Type");
        pnlFormContainer.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 6, 100, -1));

        jLabel31.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(108, 24, 11));
        jLabel31.setText("Course");
        pnlFormContainer.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 365, 100, -1));

        cmbBirthDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        pnlFormContainer.add(cmbBirthDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 206, 70, -1));

        txtMobile.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtMobile, new org.netbeans.lib.awtextra.AbsoluteConstraints(144, 325, 122, 24));

        jLabel33.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(108, 24, 11));
        jLabel33.setText("Date Started (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 425, 150, -1));

        cmbStartMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        cmbStartMonth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStartMonthActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbStartMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 444, 74, -1));

        cmbStartDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        pnlFormContainer.add(cmbStartDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(94, 444, 70, -1));

        txtStartYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtStartYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStartYearActionPerformed(evt);
            }
        });
        pnlFormContainer.add(txtStartYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(172, 444, 90, 24));

        cmbGradMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        cmbGradMonth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbGradMonthActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbGradMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 503, 74, -1));

        cmbGradDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        cmbGradDay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbGradDayActionPerformed(evt);
            }
        });
        pnlFormContainer.add(cmbGradDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(94, 503, 70, -1));

        txtGradYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtGradYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(172, 503, 90, 24));

        jLabel34.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(108, 24, 11));
        jLabel34.setText("Date Graduated (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 484, 170, -1));

        btnUpdate.setBackground(new java.awt.Color(108, 24, 11));
        btnUpdate.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(106, 551, 78, -1));

        btnAdd.setBackground(new java.awt.Color(108, 24, 11));
        btnAdd.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 551, 84, -1));

        btnDelete.setBackground(new java.awt.Color(108, 24, 11));
        btnDelete.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 551, 79, -1));

        jScrollPane2.setViewportView(pnlFormContainer);

        add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 100, 300, 390));

        jLabel9.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setText("Edit Student");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 60, -1, -1));

        txtSearch.setText("Search Name");
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 200, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void txtStudentNoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStudentNoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStudentNoActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void cmbBirthMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBirthMonthActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbBirthMonthActionPerformed

    private void cmbGradDayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGradDayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbGradDayActionPerformed

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jScrollPane1MouseClicked

    private void cmbGradMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGradMonthActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbGradMonthActionPerformed

    private void cmbGenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGenderActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbGenderActionPerformed

    private void tblStudentsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblStudentsMouseClicked
        // TODO add your handling code here:
          fillFormFromSelection();
    }//GEN-LAST:event_tblStudentsMouseClicked

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteStudent();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateStudent();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        addStudent();
    }//GEN-LAST:event_btnAddActionPerformed

    private void cmbYearLevelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbYearLevelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbYearLevelActionPerformed

    private void cmbStudentTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStudentTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStudentTypeActionPerformed

    private void txtStartYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStartYearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStartYearActionPerformed

    private void cmbStartMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStartMonthActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStartMonthActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:

        searchStudents();
    }//GEN-LAST:event_txtSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbBirthDay;
    private javax.swing.JComboBox<String> cmbBirthMonth;
    private javax.swing.JComboBox<String> cmbCourse;
    private javax.swing.JComboBox<String> cmbGender;
    private javax.swing.JComboBox<String> cmbGradDay;
    private javax.swing.JComboBox<String> cmbGradMonth;
    private javax.swing.JComboBox<String> cmbStartDay;
    private javax.swing.JComboBox<String> cmbStartMonth;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbStudentType;
    private javax.swing.JComboBox<String> cmbYearLevel;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel pnlFormContainer;
    private javax.swing.JTable tblStudents;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBirthYear;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFirstName;
    private javax.swing.JTextField txtGradYear;
    private javax.swing.JTextField txtLastName;
    private javax.swing.JTextField txtMiddleName;
    private javax.swing.JTextField txtMobile;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStartYear;
    private javax.swing.JTextField txtStudentNo;
    // End of variables declaration//GEN-END:variables
}
