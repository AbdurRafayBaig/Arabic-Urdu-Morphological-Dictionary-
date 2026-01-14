// com/dictionary/presentation/LoginFrame.java
package com.dictionary.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.dictionary.business.IBusinessFacade;

public class LoginFrame extends JFrame {

    private final IBusinessFacade business;

    private JTextField txtLogin;
    private JPasswordField txtPassword;

    public LoginFrame(IBusinessFacade business) {
        this.business = business;
        initUI();
    }

    private void initUI() {
        setTitle("Login - Arabic Urdu Dictionary");
        setSize(400, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("Dictionary Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 2, 8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        center.add(new JLabel("Login name:"));
        txtLogin = new JTextField();
        center.add(txtLogin);

        center.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        center.add(txtPassword);

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");
        row1.add(btnLogin);
        row1.add(btnExit);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnSignup = new JButton("Sign up");
        JButton btnForgot = new JButton("Forgot password");
        row2.add(btnSignup);
        row2.add(btnForgot);

        bottom.add(row1);
        bottom.add(row2);

        add(bottom, BorderLayout.SOUTH);

        // Actions
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));
        btnSignup.addActionListener(e -> showSignupDialog());
        btnForgot.addActionListener(e -> showForgotDialog());
    }

    // ---------- LOGIN ----------
    private void doLogin() {
        String loginName = txtLogin.getText().trim();
        String pwd = new String(txtPassword.getPassword());

        if (loginName.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter login name and password.");
            return;
        }

        boolean ok = business.login(loginName, pwd);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Invalid login or password.");
            return;
        }

        // success ⇒ open main menu
        DictionaryConsoleUI main = new DictionaryConsoleUI(business);
        main.setVisible(true);
        dispose();
    }

    // ---------- SIGN UP ----------
    private void showSignupDialog() {
        JDialog dialog = new JDialog(this, "Sign up", true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtNewLogin = new JTextField();
        JPasswordField txtNewPwd = new JPasswordField();
        JPasswordField txtConfirmPwd = new JPasswordField();
        JTextField txtBackup = new JTextField();

        form.add(new JLabel("Login name:"));
        form.add(txtNewLogin);
        form.add(new JLabel("Password:"));
        form.add(txtNewPwd);
        form.add(new JLabel("Confirm password:"));
        form.add(txtConfirmPwd);
        form.add(new JLabel("Backup question (Best AI tool?)"));
        form.add(txtBackup);

        dialog.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnRegister = new JButton("Register");
        JButton btnCancel = new JButton("Cancel");
        bottom.add(btnRegister);
        bottom.add(btnCancel);
        dialog.add(bottom, BorderLayout.SOUTH);

        btnRegister.addActionListener(ev -> {
            String loginName = txtNewLogin.getText().trim();
            String pwd = new String(txtNewPwd.getPassword());
            String confirm = new String(txtConfirmPwd.getPassword());
            String backup = txtBackup.getText().trim();

            if (loginName.isEmpty() || pwd.isEmpty() || backup.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.");
                return;
            }
            if (!pwd.equals(confirm)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match.");
                return;
            }

            String pwdError = validatePassword(pwd);
            if (pwdError != null) {
                JOptionPane.showMessageDialog(dialog, pwdError);
                return;
            }

            boolean ok = business.register(loginName, pwd, backup);
            if (!ok) {
                JOptionPane.showMessageDialog(dialog, "Cannot register (maybe login already exists).");
            } else {
                JOptionPane.showMessageDialog(dialog, "Registration successful. You can login now.");
                dialog.dispose();
            }
        });

        btnCancel.addActionListener(ev -> dialog.dispose());

        dialog.setVisible(true);
    }

    // ---------- FORGOT PASSWORD ----------
    private void showForgotDialog() {
        JDialog dialog = new JDialog(this, "Reset password", true);
        dialog.setSize(420, 240);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtLoginName = new JTextField();
        JTextField txtBackup = new JTextField();
        JPasswordField txtNewPwd = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();

        form.add(new JLabel("Login name:"));
        form.add(txtLoginName);
        form.add(new JLabel("Backup question (Best AI tool?)"));
        form.add(txtBackup);
        form.add(new JLabel("New password:"));
        form.add(txtNewPwd);
        form.add(new JLabel("Confirm password:"));
        form.add(txtConfirm);

        dialog.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnReset = new JButton("Reset");
        JButton btnCancel = new JButton("Cancel");
        bottom.add(btnReset);
        bottom.add(btnCancel);
        dialog.add(bottom, BorderLayout.SOUTH);

        btnReset.addActionListener(ev -> {
            String loginName = txtLoginName.getText().trim();
            String backup = txtBackup.getText().trim();
            String newPwd = new String(txtNewPwd.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (loginName.isEmpty() || backup.isEmpty() || newPwd.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.");
                return;
            }
            if (!newPwd.equals(confirm)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match.");
                return;
            }

            String pwdError = validatePassword(newPwd);
            if (pwdError != null) {
                JOptionPane.showMessageDialog(dialog, pwdError);
                return;
            }

            boolean ok = business.resetPassword(loginName, backup, newPwd);
            if (!ok) {
                JOptionPane.showMessageDialog(dialog, "Backup answer or login incorrect.");
            } else {
                JOptionPane.showMessageDialog(dialog, "Password updated. You can login now.");
                dialog.dispose();
            }
        });

        btnCancel.addActionListener(ev -> dialog.dispose());

        dialog.setVisible(true);
    }

    // ---------- PASSWORD VALIDATION ----------
    /**
     * Returns null if OK, otherwise an error message.
     */
    private String validatePassword(String pwd) {
        if (pwd == null || pwd.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;

        for (char c : pwd.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                // treat everything else as symbol
                hasSymbol = true;
            }
        }

        if (!hasUpper) return "Password must contain at least one uppercase letter.";
        if (!hasLower) return "Password must contain at least one lowercase letter.";
        if (!hasDigit) return "Password must contain at least one digit.";
        if (!hasSymbol) return "Password must contain at least one symbol (e.g. !@#$%^&*).";

        return null; // OK
    }
}