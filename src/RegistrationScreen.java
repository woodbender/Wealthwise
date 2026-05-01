import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.regex.Pattern;

import com.stockportfolio.utils.DatabaseManager;
import com.stockportfolio.utils.Logger;
import com.stockportfolio.model.User;

public class RegistrationScreen extends JPanel implements ThemeChangeListener {
    private App app;
    private DatabaseManager dbManager;

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;
    private JPanel cardPanel;
    private JLabel titleLabel;

    public RegistrationScreen(App app, DatabaseManager dbManager) {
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
        titleLabel = new JLabel("Create Your Account", SwingConstants.CENTER);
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

        // Email
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        cardPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        cardPanel.add(emailField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel passwordLabel = new JLabel("Password:");
        cardPanel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        cardPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel confirmLabel = new JLabel("Confirm Password:");
        cardPanel.add(confirmLabel, gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        cardPanel.add(confirmPasswordField, gbc);

        // Action Buttons
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        registerButton = new JButton("Register");
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });
        cardPanel.add(registerButton, gbc);

        gbc.gridx = 1;
        backButton = new JButton("Back to Login");
        backButton.addActionListener(e -> app.showScreen("LOGIN"));
        cardPanel.add(backButton, gbc);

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
        styleField(emailField, foreground, themeManager.getBorderColor());
        styleField(passwordField, foreground, themeManager.getBorderColor());
        styleField(confirmPasswordField, foreground, themeManager.getBorderColor());
        styleButton(registerButton, accent, Color.WHITE);
        styleButton(backButton, surface, foreground);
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

    private void register() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Input validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!isValidUsername(username)) {
            JOptionPane.showMessageDialog(this, "Username must be 3-50 alphanumeric characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!isValidPassword(password)) {
            JOptionPane.showMessageDialog(this, "Password must be at least 8 characters and include uppercase, lowercase, digit, and special character.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Check if username already exists
            User existingUser = dbManager.getUserByUsername(username);
            if (existingUser != null) {
                Logger.warn("Registration failed: Username already exists: " + username);
                JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Hash password and generate salt
            String salt = com.stockportfolio.utils.PasswordSecurity.generateSalt();
            String hashedPassword = com.stockportfolio.utils.PasswordSecurity.hashPassword(password, salt);

            // Create new user
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setSalt(salt);
            newUser.setHashedPassword(hashedPassword);
            newUser.setActive(true);
            newUser.setRole("basic");
            newUser.setExperiencePoints(0);
            newUser.setLevel(1);
            newUser.setTradingStreak(0);
            newUser.setTotalPnL(0.0);
            newUser.setTradesCount(0);
            newUser.setFailedLoginAttempts(0);
            newUser.setAccountLockedUntil(null);
            newUser.setCreatedAt(java.time.LocalDateTime.now());

            dbManager.saveUser(newUser);

            Logger.info("User registered successfully: " + username);
            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            app.showScreen("LOGIN");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidUsername(String username) {
        return username.matches("^[a-zA-Z0-9]{3,50}$");
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(emailRegex, email);
    }

    private boolean isValidPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if ("!@#$%^&*()_+-=[]{}|;':\",.<>/?".indexOf(c) >= 0) hasSpecial = true;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}
