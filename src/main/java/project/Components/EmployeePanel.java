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
public class EmployeePanel extends javax.swing.JPanel {
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    /**
     * Creates new form EmployeePanel
     */
    public EmployeePanel() {
        initComponents();
        initDB();
    }
    
    private void initDB() {
        con = DBConnection.connect();
        if (con == null) {
            JOptionPane.showMessageDialog(this, "Critical Error: Database Connection Failed!");
            return;
        }
        
        loadEmployees();
        setupDateListeners(cmbBirthMonth, txtBirthYear, cmbBirthDay);
        setupDateListeners(cmbStartMonth, txtStartYear, cmbStartDay);
        setupDateListeners(cmbResignMonth, txtResignYear, cmbResignDay);
    }
    
    // --- LOAD ---
   private void loadEmployees() {
        try {
            // Added middlename to query
            String sql = "SELECT * FROM employee WHERE status = 'A' ORDER BY lastname";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            DefaultTableModel model = (DefaultTableModel) tblEmployee.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                // Combine Name for display (Last, First Middle)
                String mid = rs.getString("middlename");
                String fullName = rs.getString("lastname") + ", " + 
                                  rs.getString("firstname") + " " + 
                                  (mid == null ? "" : mid);
                
                model.addRow(new Object[]{
                    rs.getString("employee_id"), 
                    fullName, 
                    rs.getString("email"), 
                    rs.getString("gender"),
                    rs.getString("cp_num"), 
                    rs.getString("address"), 
                    rs.getDate("bday"),
                    rs.getString("status"), 
                    rs.getString("emp_type"), 
                    rs.getDate("date_started"), 
                    rs.getDate("date_resigned")
                });
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // --- ADD ---
   private void addEmployee() {
        if (txtId.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "ID required."); return; }
        
        try {
            String bday = txtBirthYear.getText() + "-" + cmbBirthMonth.getSelectedItem() + "-" + cmbBirthDay.getSelectedItem();
            String started = txtStartYear.getText() + "-" + cmbStartMonth.getSelectedItem() + "-" + cmbStartDay.getSelectedItem();
            String resigned = txtResignYear.getText() + "-" + cmbResignMonth.getSelectedItem() + "-" + cmbResignDay.getSelectedItem();

            // Added middlename to INSERT
            String sql = "INSERT INTO employee (employee_id, lastname, firstname, middlename, email, gender, cp_num, address, "
                       + "bday, status, emp_type, date_started, date_resigned) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), 'A', ?, TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'))";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtId.getText());
            pst.setString(2, txtLast.getText());
            pst.setString(3, txtFirst.getText());
            pst.setString(4, txtMiddle.getText()); // <--- New Field
            pst.setString(5, txtEmail.getText());
            pst.setString(6, cmbGender.getSelectedItem().toString());
            pst.setString(7, txtMobile.getText());
            pst.setString(8, txtAddress.getText());
            pst.setString(9, bday);
            pst.setString(10, cmbType.getSelectedItem().toString()); 
            pst.setString(11, started);
            pst.setString(12, resigned);
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Employee Added Successfully!");
            loadEmployees();
            clearFields();
            
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error Adding: " + e.getMessage()); }
    }
    // --- UPDATE ---
    private void updateEmployee() {
        if (txtId.getText().isEmpty()) return;
        try {
            String bday = txtBirthYear.getText() + "-" + cmbBirthMonth.getSelectedItem() + "-" + cmbBirthDay.getSelectedItem();
            String started = txtStartYear.getText() + "-" + cmbStartMonth.getSelectedItem() + "-" + cmbStartDay.getSelectedItem();
            String resigned = txtResignYear.getText() + "-" + cmbResignMonth.getSelectedItem() + "-" + cmbResignDay.getSelectedItem();

            // Added middlename to UPDATE
            String sql = "UPDATE employee SET lastname=?, firstname=?, middlename=?, email=?, gender=?, cp_num=?, address=?, "
                       + "bday=TO_DATE(?, 'YYYY-MM-DD'), emp_type=?, date_started=TO_DATE(?, 'YYYY-MM-DD'), "
                       + "date_resigned=TO_DATE(?, 'YYYY-MM-DD'), status=? "
                       + "WHERE employee_id=?";
            
            pst = con.prepareStatement(sql);
            pst.setString(1, txtLast.getText());
            pst.setString(2, txtFirst.getText());
            pst.setString(3, txtMiddle.getText()); // <--- New Field
            pst.setString(4, txtEmail.getText());
            pst.setString(5, cmbGender.getSelectedItem().toString());
            pst.setString(6, txtMobile.getText());
            pst.setString(7, txtAddress.getText());
            pst.setString(8, bday);
            pst.setString(9, cmbType.getSelectedItem().toString()); 
            pst.setString(10, started);
            pst.setString(11, resigned);
            pst.setString(12, cmbStatus.getSelectedItem().toString());
            pst.setString(13, txtId.getText());

            if(pst.executeUpdate() == 1) {
                JOptionPane.showMessageDialog(this, "Updated!");
                loadEmployees();
                clearFields();
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Update Error: " + e.getMessage()); }
    }

    // --- DELETE ---
    private void deleteEmployee() {
      String id = txtId.getText();
        if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Select an employee."); return; }
        
        if (JOptionPane.showConfirmDialog(this, "Archive " + id + "?") == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("UPDATE employee SET status = 'I' WHERE employee_id = ?");
                pst.setString(1, id);
                pst.executeUpdate();
                loadEmployees();
                clearFields();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- HELPERS ---
 private void fillForm() {
        int row = tblEmployee.getSelectedRow();
        if(row == -1) return;
        
        String id = tblEmployee.getValueAt(row, 0).toString();
        
        try {
            pst = con.prepareStatement("SELECT * FROM employee WHERE employee_id=?");
            pst.setString(1, id);
            ResultSet rs2 = pst.executeQuery();
            if(rs2.next()){
                txtId.setText(rs2.getString("employee_id"));
                txtLast.setText(rs2.getString("lastname"));
                txtFirst.setText(rs2.getString("firstname"));
                txtMiddle.setText(rs2.getString("middlename")); // <--- Fill Middle Name
                txtEmail.setText(rs2.getString("email"));
                txtMobile.setText(rs2.getString("cp_num"));
                txtAddress.setText(rs2.getString("address"));
                cmbGender.setSelectedItem(rs2.getString("gender"));
                cmbStatus.setSelectedItem(rs2.getString("status"));
                
                String type = rs2.getString("emp_type");
                if(type != null) cmbType.setSelectedItem(type);
            }
        } catch(Exception e) { System.out.println(e.getMessage()); }
    }

    private void clearFields() {
        txtId.setText(""); txtLast.setText(""); txtFirst.setText(""); txtMiddle.setText("");
        txtEmail.setText(""); txtMobile.setText(""); txtAddress.setText(""); 
        cmbStatus.setSelectedItem("A"); cmbType.setSelectedIndex(0);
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
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    // </editor-fold>                        

    // --- SEARCH ---
    // --- SEARCH ---
    
private void searchEmployee() {
    // 1. Get the text input and convert to lowercase for case-insensitivity
    String searchKey = txtSearch.getText().trim().toLowerCase(); 

    // If the search bar is empty, just reload all active employees
    if (searchKey.isEmpty() || searchKey.equals("search lastname/id")) { // Added check for common placeholder
        loadEmployees();
        return;
    }

    // Wrap the search term in '%' for partial matching (e.g., "smi" finds "Smith")
    String wildcardSearch = "%" + searchKey + "%";
    
    try {
        // 2. Construct the SQL query using the LOWER() function on database fields
        String sql = "SELECT * FROM employee WHERE status = 'A' AND " 
                   + "(LOWER(lastname) LIKE ? OR LOWER(firstname) LIKE ? OR LOWER(middlename) LIKE ? OR LOWER(employee_id) LIKE ?) " 
                   + "ORDER BY lastname";
        
        // Use PreparedStatement to prevent SQL injection
        pst = con.prepareStatement(sql);
        
        // 3. Set the parameters (The fix is applied here, using pst and wildcardSearch for all four)
        pst.setString(1, wildcardSearch); 
        pst.setString(2, wildcardSearch);
        pst.setString(3, wildcardSearch); 
        pst.setString(4, wildcardSearch); // <-- CORRECTED LINE
        
        rs = pst.executeQuery();
        
        // 4. Populate the JTable with search results (rest of your logic remains the same)
        DefaultTableModel model = (DefaultTableModel) tblEmployee.getModel();
        model.setRowCount(0); // Clear existing rows

        while (rs.next()) {
            // Combine Name for display (Last, First Middle) - same logic as loadEmployees()
            String mid = rs.getString("middlename");
            String fullName = rs.getString("lastname") + ", " + 
                              rs.getString("firstname") + " " + 
                              (mid == null ? "" : mid);
            
            model.addRow(new Object[]{
                rs.getString("employee_id"), 
                fullName, 
                rs.getString("email"), 
                rs.getString("gender"),
                rs.getString("cp_num"), 
                rs.getString("address"), 
                rs.getDate("bday"),
                rs.getString("status"), 
                rs.getString("emp_type"), 
                rs.getDate("date_started"), 
                rs.getDate("date_resigned")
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
        tblEmployee = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        pnlFormContainer = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        cmbType = new javax.swing.JComboBox<>();
        txtLast = new javax.swing.JTextField();
        txtFirst = new javax.swing.JTextField();
        txtMiddle = new javax.swing.JTextField();
        cmbBirthMonth = new javax.swing.JComboBox<>();
        cmbBirthDay = new javax.swing.JComboBox<>();
        txtBirthYear = new javax.swing.JTextField();
        cmbGender = new javax.swing.JComboBox<>();
        txtAddress = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtMobile = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel35 = new javax.swing.JLabel();
        cmbStartMonth = new javax.swing.JComboBox<>();
        cmbStartDay = new javax.swing.JComboBox<>();
        txtStartYear = new javax.swing.JTextField();
        cmbResignMonth = new javax.swing.JComboBox<>();
        cmbResignDay = new javax.swing.JComboBox<>();
        txtResignYear = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel31 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();

        setBackground(new java.awt.Color(250, 248, 247));
        setToolTipText("");
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblEmployee.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Email", "Gender", "Mobile", "Address", "Birthdate", "Status", "Type", "Date Started", "Date Resigned"
            }
        ));
        tblEmployee.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEmployeeMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblEmployee);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 670, 370));

        jLabel18.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(115, 115, 115));
        jLabel18.setText("EMPLOYEE MANAGEMENT ");
        add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel16.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(108, 24, 11));
        jLabel16.setText("Edit Employee");
        add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 60, -1, -1));

        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlFormContainer.setBackground(new java.awt.Color(250, 248, 247));
        pnlFormContainer.setPreferredSize(new java.awt.Dimension(285, 530));
        pnlFormContainer.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel28.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(108, 24, 11));
        jLabel28.setText("Address");
        pnlFormContainer.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 246, 100, -1));

        jLabel30.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(108, 24, 11));
        jLabel30.setText("Email");
        pnlFormContainer.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 305, 100, -1));

        jLabel25.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(108, 24, 11));
        jLabel25.setText("Mobile");
        pnlFormContainer.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 305, 100, -1));

        jLabel23.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(108, 24, 11));
        jLabel23.setText("Gender");
        pnlFormContainer.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 126, 50, -1));

        jLabel21.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(108, 24, 11));
        jLabel21.setText("First Name");
        pnlFormContainer.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 66, 100, -1));

        jLabel26.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(108, 24, 11));
        jLabel26.setText("Middle Name");
        pnlFormContainer.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 126, 100, -1));

        jLabel27.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(108, 24, 11));
        jLabel27.setText("Birthdate (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 186, 150, -1));

        jLabel24.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(108, 24, 11));
        jLabel24.setText("Last Name");
        pnlFormContainer.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 66, 100, -1));

        jLabel29.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(108, 24, 11));
        jLabel29.setText("Type");
        pnlFormContainer.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 6, 100, -1));

        jLabel33.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(108, 24, 11));
        jLabel33.setText("Date Started (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 365, 150, -1));

        jLabel34.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(108, 24, 11));
        jLabel34.setText("Date Resigned (MM-DD-YYYY)");
        pnlFormContainer.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 424, 150, -1));

        txtId.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdActionPerformed(evt);
            }
        });
        pnlFormContainer.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 26, 122, 24));

        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Teaching", "Non-Teaching" }));
        pnlFormContainer.add(cmbType, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 26, 121, -1));

        txtLast.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtLast, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 85, 122, 24));

        txtFirst.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtFirst, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 85, 121, 24));

        txtMiddle.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtMiddle, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 146, 122, 24));

        cmbBirthMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        pnlFormContainer.add(cmbBirthMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 206, 74, -1));

        cmbBirthDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        pnlFormContainer.add(cmbBirthDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 206, 70, -1));

        txtBirthYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtBirthYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(162, 206, 90, 24));

        cmbGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "M", "F" }));
        pnlFormContainer.add(cmbGender, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 146, 50, -1));

        txtAddress.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        txtAddress.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAddressActionPerformed(evt);
            }
        });
        pnlFormContainer.add(txtAddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 265, 249, 24));

        txtEmail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 325, 122, 24));

        txtMobile.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtMobile, new org.netbeans.lib.awtextra.AbsoluteConstraints(134, 325, 121, 24));

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A", "I" }));
        pnlFormContainer.add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 146, 65, -1));

        jLabel35.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(108, 24, 11));
        jLabel35.setText("Status");
        pnlFormContainer.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 126, 50, -1));

        cmbStartMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        pnlFormContainer.add(cmbStartMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 382, 74, -1));

        cmbStartDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        pnlFormContainer.add(cmbStartDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 382, 70, -1));

        txtStartYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtStartYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(162, 443, 90, 24));

        cmbResignMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));
        pnlFormContainer.add(cmbResignMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 443, 74, -1));

        cmbResignDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31" }));
        pnlFormContainer.add(cmbResignDay, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 443, 70, -1));

        txtResignYear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(115, 115, 115), 1, true));
        pnlFormContainer.add(txtResignYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(162, 382, 90, 24));

        btnAdd.setBackground(new java.awt.Color(108, 24, 11));
        btnAdd.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 492, 84, -1));

        btnUpdate.setBackground(new java.awt.Color(108, 24, 11));
        btnUpdate.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 492, 76, -1));

        btnDelete.setBackground(new java.awt.Color(108, 24, 11));
        btnDelete.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        pnlFormContainer.add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(178, 492, 81, -1));

        jLabel31.setFont(new java.awt.Font("Arial", 2, 11)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(108, 24, 11));
        jLabel31.setText("Employee ID");
        pnlFormContainer.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 100, -1));

        jScrollPane2.setViewportView(pnlFormContainer);

        add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 100, 290, 390));

        txtSearch.setText("Search Name");
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 210, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void txtIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
    addEmployee();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        updateEmployee();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        deleteEmployee();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void tblEmployeeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEmployeeMouseClicked
        // TODO add your handling code here:
        fillForm();
    }//GEN-LAST:event_tblEmployeeMouseClicked

    private void txtAddressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddressActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAddressActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
      
    searchEmployee();
    }//GEN-LAST:event_txtSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbBirthDay;
    private javax.swing.JComboBox<String> cmbBirthMonth;
    private javax.swing.JComboBox<String> cmbGender;
    private javax.swing.JComboBox<String> cmbResignDay;
    private javax.swing.JComboBox<String> cmbResignMonth;
    private javax.swing.JComboBox<String> cmbStartDay;
    private javax.swing.JComboBox<String> cmbStartMonth;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel pnlFormContainer;
    private javax.swing.JTable tblEmployee;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBirthYear;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFirst;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtLast;
    private javax.swing.JTextField txtMiddle;
    private javax.swing.JTextField txtMobile;
    private javax.swing.JTextField txtResignYear;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStartYear;
    // End of variables declaration//GEN-END:variables
}
