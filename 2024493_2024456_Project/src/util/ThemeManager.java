package util;

import db.erpDB;
import java.awt.Color;

public class ThemeManager {

    public static final Color LIGHT_BG = new Color(240, 242, 245);
    public static final Color LIGHT_PANEL = Color.WHITE;
    public static final Color LIGHT_TEXT = new Color(50, 50, 50);
    public static final Color LIGHT_ACCENT = new Color(0x42, 0xB0, 0xAC);
    public static final Color LIGHT_BUTTON_DEFAULT = new Color(235, 238, 243);
    public static final Color LIGHT_BUTTON_TEXT = new Color(60, 60, 60);
    public static final Color LIGHT_NAV_BG = Color.WHITE;
    public static final Color LIGHT_TABLE_BG = Color.WHITE;
    public static final Color LIGHT_TABLE_HEADER = new Color(245, 245, 245);
    public static final Color LIGHT_BORDER = new Color(220, 220, 220);
    

    public static final Color DARK_BG = new Color(30, 30, 30);
    public static final Color DARK_PANEL = new Color(45, 45, 45);
    public static final Color DARK_TEXT = new Color(220, 220, 220);
    public static final Color DARK_ACCENT = new Color(0x42, 0xB0, 0xAC);
    public static final Color DARK_BUTTON_DEFAULT = new Color(60, 60, 60);
    public static final Color DARK_BUTTON_TEXT = new Color(220, 220, 220);
    public static final Color DARK_NAV_BG = new Color(40, 40, 40);
    public static final Color DARK_TABLE_BG = new Color(45, 45, 45);
    public static final Color DARK_TABLE_HEADER = new Color(55, 55, 55);
    public static final Color DARK_BORDER = new Color(70, 70, 70);
    
    private static boolean darkMode = false;
    private static erpDB db = new erpDB();
    
    public static boolean isDarkMode() {
        return darkMode;
    }
    
    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
        db.setSetting("dark_mode", enabled ? "ON" : "OFF");
    }
    
    public static void loadDarkModePreference() {
        model.Settings setting = db.getSetting("dark_mode");
        darkMode = setting != null && "ON".equalsIgnoreCase(setting.getValue());
    }
    
    public static Color getBackgroundColor() {
        return darkMode ? DARK_BG : LIGHT_BG;
    }
    
    public static Color getPanelColor() {
        return darkMode ? DARK_PANEL : LIGHT_PANEL;
    }
    
    public static Color getTextColor() {
        return darkMode ? DARK_TEXT : LIGHT_TEXT;
    }
    
    public static Color getAccentColor() {
        return DARK_ACCENT; // Same for both modes
    }
    
    public static Color getButtonDefaultColor() {
        return darkMode ? DARK_BUTTON_DEFAULT : LIGHT_BUTTON_DEFAULT;
    }
    
    public static Color getButtonTextColor() {
        return darkMode ? DARK_BUTTON_TEXT : LIGHT_BUTTON_TEXT;
    }
    
    public static Color getNavBackgroundColor() {
        return darkMode ? DARK_NAV_BG : LIGHT_NAV_BG;
    }
    
    public static Color getTableBackgroundColor() {
        return darkMode ? DARK_TABLE_BG : LIGHT_TABLE_BG;
    }
    
    public static Color getTableHeaderColor() {
        return darkMode ? DARK_TABLE_HEADER : LIGHT_TABLE_HEADER;
    }
    
    public static Color getBorderColor() {
        return darkMode ? DARK_BORDER : LIGHT_BORDER;
    }
}

