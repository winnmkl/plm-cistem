/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package project.Components;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Winfred Mikhail
 */
public class HomePanel extends javax.swing.JPanel {

    /**
     * Creates new form HomePanel
     */
    public HomePanel() {
    initComponents();

    // Rounded edges for jButton1
    jButton1.setBorder(new javax.swing.border.LineBorder(
        new java.awt.Color(56, 59, 161), 2, true));
    jButton1.setPreferredSize(new java.awt.Dimension(115, 26));

    // Straight blue line filler
    javax.swing.JSeparator line = new javax.swing.JSeparator();
    line.setOpaque(true);
    line.setBackground(new java.awt.Color(0x38, 0x3b, 0xa1));

    // Add to panel with fixed position and size
    jPanel1.add(line, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 300, 215, 2));

    jButton1.addActionListener(e -> {
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Select a new picture");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image files", "jpg", "jpeg", "png", "gif"));

        int result = fileChooser.showOpenDialog(this);
        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            javax.swing.ImageIcon newIcon = new javax.swing.ImageIcon(selectedFile.getAbsolutePath());
            java.awt.Image scaledImage = newIcon.getImage().getScaledInstance(
                jLabel7.getWidth(), jLabel7.getHeight(), java.awt.Image.SCALE_SMOOTH);
            jLabel7.setIcon(new javax.swing.ImageIcon(scaledImage));
        }
    });

    // Clear labels before running queries
    nameLabel.setText("");
    jLabel12.setText("");
    jLabel13.setText("");
    jLabel15.setText("");
    jLabel16.setText("");
    jLabel17.setText("");
    jLabel18.setText("");

    // Restore box styling for course code labels
    jLabel15.setOpaque(true);
    jLabel15.setBackground(new java.awt.Color(0x38, 0x3b, 0xa1)); // dark blue background
    jLabel15.setForeground(new java.awt.Color(0xED, 0xE8, 0xD0)); // light text
    jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, 50, 50));

    jLabel16.setOpaque(true);
    jLabel16.setBackground(new java.awt.Color(0x38, 0x3b, 0xa1));
    jLabel16.setForeground(new java.awt.Color(0xED, 0xE8, 0xD0));
    jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 395, 50, 50));
    
    // Name label
    nameLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    jPanel1.add(nameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 185, 200, 25));

    // Employee ID label
    jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 205, 200, 25));

    // Email label
    jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 220, 200, 25));

    String employeeID = "EMP001";
    System.out.println("Querying employee: " + employeeID);

    try (Connection conn = DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:xe", "plm", "plm")) {

        // Employee info
        String sqlEmp = "SELECT firstname, lastname, email FROM employee WHERE employee_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sqlEmp)) {
            stmt.setString(1, employeeID);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    nameLabel.setText(rs.getString("firstname") + " " + rs.getString("lastname"));
                    jLabel12.setText(employeeID);
                    jLabel13.setText(rs.getString("email"));
                } else {
                    nameLabel.setText("Not found");
                }
            }
        }

        // Subject info
        String sqlSubj = "SELECT s.subject_code, subj.description " +
                         "FROM subject_schedule s " +
                         "JOIN subject subj ON s.subject_code = subj.subject_code " +
                         "WHERE s.employee_id = ? ORDER BY s.sequence_no";

        try (PreparedStatement stmt2 = conn.prepareStatement(sqlSubj)) {
            stmt2.setString(1, employeeID);
            try (ResultSet rs2 = stmt2.executeQuery()) {
                int index = 0;
                while (rs2.next()) {
                    System.out.println("Subject: " + rs2.getString("subject_code") +
                                       " - " + rs2.getString("description"));
                    if (index == 0) {
                        jLabel15.setText(rs2.getString("subject_code"));
                        jLabel17.setText(rs2.getString("description"));
                    } else if (index == 1) {
                        jLabel16.setText(rs2.getString("subject_code"));
                        jLabel18.setText(rs2.getString("description"));
                    }
                    index++;
                }
            }
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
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

        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        nameLabel = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(226, 221, 221));
        setMaximumSize(new java.awt.Dimension(1103, 465));
        setMinimumSize(new java.awt.Dimension(1103, 465));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(108, 24, 11));
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 300, -1, -1));

        jLabel3.setFont(new java.awt.Font("Arial Black", 3, 15)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(108, 24, 11));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("“Karunungan, Kaunlaran, Kadakilaan.”");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 170, 350, 30));

        jLabel4.setFont(new java.awt.Font("Arial Black", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(108, 24, 11));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("WELCOME TO PLM’S COLLEGE INFORMATION SYSTEM");
        jLabel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(108, 24, 11), 3, true));
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 210, 600, 40));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/plm-logo.png"))); // NOI18N
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 70, -1, -1));

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/homepanel.png"))); // NOI18N
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 710, -1));

        jLabel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(108, 24, 11), 3));
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 330, 710, 140));

        jLabel8.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(108, 24, 11));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("The CIS provides a view of student records and academic progress. As part of PLM's ");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 360, 600, 20));

        jLabel9.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(108, 24, 11));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("commitment to data integrity and efficient governance, this system supports informed");
        add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 380, -1, -1));

        jLabel10.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(108, 24, 11));
        jLabel10.setText("decision-making across all departments, ensuring the highest standards of service and");
        add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 400, -1, -1));

        jLabel11.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(108, 24, 11));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("accuracy.");
        add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 420, -1, -1));

        jPanel1.setBackground(new java.awt.Color(149, 151, 213));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/default.png"))); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(100, 100));
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 35, 150, 150));

        jButton1.setBackground(new java.awt.Color(56, 59, 161));
        jButton1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Change Picture");
        jButton1.setMargin(new java.awt.Insets(5, 14, 5, 14));
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(67, 253, -1, -1));

        nameLabel.setFont(new java.awt.Font("Arial Black", 0, 12)); // NOI18N
        nameLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        nameLabel.setText("Name");
        jPanel1.add(nameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 200, -1, -1));

        jLabel12.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        jLabel12.setText("employeenumber");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 220, -1, 20));

        jLabel13.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        jLabel13.setText("email");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(108, 240, -1, -1));

        jLabel14.setFont(new java.awt.Font("Arial Black", 0, 12)); // NOI18N
        jLabel14.setText("Subjects");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 310, -1, -1));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Course Code");
        jLabel15.setPreferredSize(new java.awt.Dimension(55, 55));
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, -1, -1));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel16.setText("Course Code");
        jLabel16.setPreferredSize(new java.awt.Dimension(55, 55));
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 405, -1, -1));

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel17.setText("Subject Name");
        jLabel17.setPreferredSize(new java.awt.Dimension(100, 18));
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(85, 355, 140, -1));

        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel18.setText("Subject Name");
        jLabel18.setPreferredSize(new java.awt.Dimension(100, 18));
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(85, 410, 140, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 20, 240, 480));
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel nameLabel;
    // End of variables declaration//GEN-END:variables
}
