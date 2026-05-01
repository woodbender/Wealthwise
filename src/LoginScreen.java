import javax.swing.*;

import com.stockportfolio.utils.DatabaseManager;
import com.stockportfolio.utils.Logger;
import com.stockportfolio.model.User;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;

public class LoginScreen extends JPanel implements ThemeChangeListener {
    private App app;
    private DatabaseManager dbManager;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JPanel cardPanel;
    private JLabel titleLabel;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    public LoginScreen(App app, DatabaseManager dbManager) {
        this.app = app;
        this.dbManager = dbManager;
        initializeUI();
        ThemeManager.getInstance().addPropertyChangeListener(this);
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeManager.getInstance().getBorderColor(), 1),
            BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        titleLabel = new JLabel("Stock Portfolio Manager Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        cardPanel.add(titleLabel, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel usernameLabel = new JLabel("Username:");
        cardPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        cardPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel passwordLabel = new JLabel("Password:");
        cardPanel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        cardPanel.add(passwordField, gbc);

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        loginButton = new JButton("Login");
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        cardPanel.add(loginButton, gbc);

        // Register Button
        gbc.gridx = 1;
        gbc.gridy = 3;
        registerButton = new JButton("Register");
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                app.showScreen("REGISTRATION");
            }
        });
        cardPanel.add(registerButton, gbc);

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.weightx = 1.0;
        outer.weighty = 1.0;
        add(cardPanel, outer);

        applyTheme();
        styleComponents();
    }

    private void styleComponents() {
        ThemeManager themeManager = ThemeManager.getInstance();
        Color background = themeManager.getBackgroundColor();
        Color surface = themeManager.getSurfaceColor();
        Color foreground = themeManager.getForegroundColor();
        Color muted = themeManager.getMutedForegroundColor();
        Color accent = themeManager.getAccentColor();

        setBackground(background);
        cardPanel.setBackground(surface);
        titleLabel.setForeground(accent);

        for (Component component : cardPanel.getComponents()) {
            if (component instanceof JLabel && component != titleLabel) {
                component.setForeground(muted);
                component.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            }
        }

        styleField(usernameField, foreground, themeManager.getBorderColor());
        styleField(passwordField, foreground, themeManager.getBorderColor());
        styleButton(loginButton, accent, Color.WHITE);
        styleButton(registerButton, surface, foreground);
    }

    private void styleField(JTextField field, Color foreground, Color borderColor) {
        field.setBackground(Color.WHITE);
        field.setForeground(foreground);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void applyTheme() {
        setBackground(ThemeManager.getInstance().getBackgroundColor());
    }

    @Override
    public void onThemeChanged(ThemeManager.Theme newTheme) {
        styleComponents();
        repaint();
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Input validation
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = dbManager.getUserByUsername(username);
            if (user == null) {
                Logger.warn("Failed login attempt for non-existent user: " + username);
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if account is locked
            LocalDateTime now = LocalDateTime.now();
            if (user.getAccountLockedUntil() != null && now.isBefore(user.getAccountLockedUntil())) {
                Logger.warn("Login attempt for locked account: " + username);
                JOptionPane.showMessageDialog(this, "Account is locked until " + user.getAccountLockedUntil() + ". Please try again later.", "Account Locked", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (com.stockportfolio.utils.PasswordSecurity.verifyPassword(password, user.getHashedPassword(), user.getSalt())) {
                // Successful login: reset failed attempts and lock, update last login
                dbManager.updateUserLoginSecurity(user.getId(), 0, null);
                dbManager.updateLastLogin(user.getId());
                Logger.info("Successful login for user: " + username);
                app.setCurrentUser(user);
                app.showScreen("DASHBOARD");
            } else {
                // Increment failed attempts
                int failedAttempts = user.getFailedLoginAttempts() + 1;
                LocalDateTime lockUntil = null;
                if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                    lockUntil = now.plusMinutes(LOCK_DURATION_MINUTES);
                    Logger.warn("Account locked for user: " + username + " after " + failedAttempts + " failed attempts");
                    JOptionPane.showMessageDialog(this, "Account locked due to too many failed login attempts. Try again after " + lockUntil + ".", "Account Locked", JOptionPane.ERROR_MESSAGE);
                } else {
                    Logger.warn("Failed login attempt for user: " + username + " (attempt " + failedAttempts + ")");
                    JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
                dbManager.updateUserLoginSecurity(user.getId(), failedAttempts, lockUntil);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Login error: " + e.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }
}
