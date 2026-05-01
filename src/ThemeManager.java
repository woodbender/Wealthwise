import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public class ThemeManager {
    public enum Theme {
        LIGHT,
        DARK
    }

    private static ThemeManager instance;
    private Theme currentTheme;
    private PropertyChangeSupport pcs;

    private static final Color LIGHT_BACKGROUND = new Color(244, 247, 251);
    private static final Color LIGHT_SURFACE = Color.WHITE;
    private static final Color LIGHT_FOREGROUND = new Color(15, 23, 42);
    private static final Color LIGHT_MUTED = new Color(100, 116, 139);
    private static final Color LIGHT_BORDER = new Color(226, 232, 240);
    private static final Color LIGHT_ACCENT = new Color(37, 99, 235);

    private static final Color DARK_BACKGROUND = new Color(15, 23, 42);
    private static final Color DARK_SURFACE = new Color(30, 41, 59);
    private static final Color DARK_FOREGROUND = new Color(226, 232, 240);
    private static final Color DARK_MUTED = new Color(148, 163, 184);
    private static final Color DARK_BORDER = new Color(51, 65, 85);
    private static final Color DARK_ACCENT = new Color(56, 189, 248);

    private ThemeManager() {
        pcs = new PropertyChangeSupport(this);
        // Detect system theme or default to LIGHT
        currentTheme = detectSystemTheme();
        applySwingDefaults();
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    private Theme detectSystemTheme() {
        // Placeholder for system theme detection logic
        // For now, default to LIGHT
        return Theme.LIGHT;
    }

    public Theme getCurrentTheme() {
        return currentTheme;
    }

    public void setTheme(Theme newTheme) {
        Theme oldTheme = this.currentTheme;
        this.currentTheme = newTheme;
        applySwingDefaults();
        pcs.firePropertyChange("theme", oldTheme, newTheme);
    }

    public void toggleTheme() {
        if (currentTheme == Theme.LIGHT) {
            setTheme(Theme.DARK);
        } else {
            setTheme(Theme.LIGHT);
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    // Utility colors for themes
    public Color getBackgroundColor() {
        return currentTheme == Theme.DARK ? DARK_BACKGROUND : LIGHT_BACKGROUND;
    }

    public Color getSurfaceColor() {
        return currentTheme == Theme.DARK ? DARK_SURFACE : LIGHT_SURFACE;
    }

    public Color getForegroundColor() {
        return currentTheme == Theme.DARK ? DARK_FOREGROUND : LIGHT_FOREGROUND;
    }

    public Color getAccentColor() {
        return currentTheme == Theme.DARK ? DARK_ACCENT : LIGHT_ACCENT;
    }

    public Color getMutedForegroundColor() {
        return currentTheme == Theme.DARK ? DARK_MUTED : LIGHT_MUTED;
    }

    public Color getBorderColor() {
        return currentTheme == Theme.DARK ? DARK_BORDER : LIGHT_BORDER;
    }

    private void applySwingDefaults() {
        Color background = getBackgroundColor();
        Color surface = getSurfaceColor();
        Color foreground = getForegroundColor();
        Color muted = getMutedForegroundColor();
        Color border = getBorderColor();
        Color accent = getAccentColor();

        FontUIResource defaultFont = new FontUIResource(new Font("Segoe UI", Font.PLAIN, 14));
        FontUIResource headingFont = new FontUIResource(new Font("Segoe UI Semibold", Font.BOLD, 16));

        UIManager.put("defaultFont", defaultFont);
        UIManager.put("Label.font", defaultFont);
        UIManager.put("Button.font", defaultFont);
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("PasswordField.font", defaultFont);
        UIManager.put("TextArea.font", defaultFont);
        UIManager.put("Table.font", defaultFont);
        UIManager.put("TableHeader.font", headingFont);
        UIManager.put("TitledBorder.font", headingFont);

        UIManager.put("Panel.background", background);
        UIManager.put("ScrollPane.background", background);
        UIManager.put("Viewport.background", background);
        UIManager.put("Label.foreground", foreground);
        UIManager.put("Button.background", surface);
        UIManager.put("Button.foreground", foreground);
        UIManager.put("Button.select", accent.darker());
        UIManager.put("ToggleButton.background", surface);
        UIManager.put("ToggleButton.foreground", foreground);
        UIManager.put("TextField.background", surface);
        UIManager.put("TextField.foreground", foreground);
        UIManager.put("PasswordField.background", surface);
        UIManager.put("PasswordField.foreground", foreground);
        UIManager.put("TextArea.background", surface);
        UIManager.put("TextArea.foreground", foreground);
        UIManager.put("Table.background", surface);
        UIManager.put("Table.foreground", foreground);
        UIManager.put("Table.selectionBackground", accent);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", border);
        UIManager.put("TableHeader.background", background);
        UIManager.put("TableHeader.foreground", foreground);
        UIManager.put("ComboBox.background", surface);
        UIManager.put("ComboBox.foreground", foreground);
        UIManager.put("List.background", surface);
        UIManager.put("List.foreground", foreground);
        UIManager.put("ProgressBar.background", surface);
        UIManager.put("ProgressBar.foreground", accent);
        UIManager.put("OptionPane.background", background);
        UIManager.put("OptionPane.foreground", foreground);
        UIManager.put("ToolTip.background", surface);
        UIManager.put("ToolTip.foreground", foreground);
        UIManager.put("Separator.foreground", border);
        UIManager.put("Separator.background", border);

        for (Window window : Window.getWindows()) {
            if (window != null) {
                SwingUtilities.updateComponentTreeUI(window);
            }
        }
    }
}
