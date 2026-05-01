import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class SidebarPanel extends JPanel implements ThemeChangeListener {
    private App app;
    private String[] sectionNames = {
        "Dashboard", "Analytics",
        "Watchlist", "Trading", "Portfolio", "Settings"
    };
    private String[] sectionKeys = {
        "DASHBOARD", "ANALYTICS",
        "WATCHLIST", "TRADING", "PORTFOLIO", "SETTINGS"
    };
    private JLabel[] labels;
    private JLabel activeLabel;
    private JButton logoutButton;

    public SidebarPanel(App app) {
        this.app = app;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(245, 0));
        setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));

        add(createBrandBlock());
        add(Box.createVerticalStrut(18));

        labels = new JLabel[sectionNames.length];
        for (int i = 0; i < sectionNames.length; i++) {
            labels[i] = createSidebarLabel(sectionNames[i], sectionKeys[i]);
            add(labels[i]);
            add(Box.createVerticalStrut(8));
        }

        add(Box.createVerticalGlue());
        logoutButton = createLogoutButton();
        add(logoutButton);

        applyTheme();

        // Register for theme changes
        ThemeManager.getInstance().addPropertyChangeListener(this);
    }

    private JLabel createSidebarLabel(String text, String key) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setOpaque(true);
        label.setForeground(ThemeManager.getInstance().getMutedForegroundColor());
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        label.setAlignmentX(LEFT_ALIGNMENT);

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.showScreen(key);
                highlightLabel(label);
                activeLabel = label;
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                ThemeManager.Theme theme = ThemeManager.getInstance().getCurrentTheme();
                if (label != activeLabel) {
                    Color hoverBg = theme == ThemeManager.Theme.DARK ? new Color(51, 65, 85) : new Color(226, 232, 240);
                    label.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (label != activeLabel) {
                    ThemeManager themeManager = ThemeManager.getInstance();
                    label.setBackground(themeManager.getSurfaceColor());
                }
            }
        });

        return label;
    }

    private JPanel createBrandBlock() {
        JPanel brandBlock = new JPanel();
        brandBlock.setOpaque(false);
        brandBlock.setLayout(new BoxLayout(brandBlock, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Stock Portfolio");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Command center");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(ThemeManager.getInstance().getMutedForegroundColor());
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        brandBlock.add(title);
        brandBlock.add(Box.createVerticalStrut(4));
        brandBlock.add(subtitle);
        return brandBlock;
    }

    private JButton createLogoutButton() {
        JButton button = new JButton("Back to Login");
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.addActionListener(e -> {
            activeLabel = null;
            app.logout();
        });
        return button;
    }

    public void highlightLabel(JLabel labelToHighlight) {
        ThemeManager.Theme theme = ThemeManager.getInstance().getCurrentTheme();
        Color highlightBg = ThemeManager.getInstance().getAccentColor();
        Color normalBg = ThemeManager.getInstance().getSurfaceColor();
        Color normalFg = ThemeManager.getInstance().getForegroundColor();
        Color highlightFg = Color.WHITE;

        for (JLabel label : labels) {
            if (label == labelToHighlight) {
                label.setBackground(highlightBg);
                label.setForeground(highlightFg);
            } else {
                label.setBackground(normalBg);
                label.setForeground(normalFg);
            }
        }

        activeLabel = labelToHighlight;
    }

    @Override
    public void onThemeChanged(ThemeManager.Theme newTheme) {
        applyTheme();
        // Reapply highlight to current active label
        if (activeLabel != null) {
            highlightLabel(activeLabel);
        }
    }

    private void applyTheme() {
        ThemeManager themeManager = ThemeManager.getInstance();
        setBackground(themeManager.getSurfaceColor());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, themeManager.getBorderColor()));

        // Update all labels
        for (JLabel label : labels) {
            label.setForeground(themeManager.getMutedForegroundColor());
            label.setBackground(themeManager.getSurfaceColor());
        }

        if (logoutButton != null) {
            logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            logoutButton.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            logoutButton.setBackground(themeManager.getAccentColor());
            logoutButton.setForeground(Color.WHITE);
            logoutButton.setOpaque(true);
            logoutButton.setFocusPainted(false);
            logoutButton.setBorderPainted(false);
        }
    }
}
