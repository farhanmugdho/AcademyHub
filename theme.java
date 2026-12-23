/**
 * Academy Hub - White / Dark Theme (Java source of truth)
 *
 * Mirrors the web theme assets in /theme (theme.css, theme.js) used by
 * academy-hub.vercel.app. Keeps the Java application and the web UI on the
 * same palette, mode names, storage key, and toggle rules.
 *
 * Usage (JavaFX, see login.java):
 *   theme.apply(primaryStage.getScene(), theme.Mode.DARK);
 *   theme.Mode next = theme.toggle(current);
 */
import javafx.scene.Parent;
import javafx.scene.Scene;

public class theme {

    /** Theme modes supported by Academy Hub. */
    public enum Mode {
        LIGHT("light", "White"),
        DARK("dark", "Dark");

        private final String key;   // value stored in localStorage / data-theme
        private final String label; // display label

        Mode(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public String key() { return key; }
        public String label() { return label; }

        public static Mode fromKey(String key) {
            if (key == null) return LIGHT;
            for (Mode m : values()) {
                if (m.key.equalsIgnoreCase(key.trim())) return m;
            }
            return LIGHT;
        }

        public Mode toggle() { return this == LIGHT ? DARK : LIGHT; }
    }

    /** localStorage key used by both Java and the web UI. */
    public static final String STORAGE_KEY = "academyhub_theme_v1";

    /** Palette for the White (Light) theme - mirrors :root tokens in styles.css. */
    public static final class Light {
        public static final String BG = "#f5f7fb";
        public static final String SURFACE = "#ffffff";
        public static final String INK = "#172033";
        public static final String MUTED = "#6b778c";
        public static final String LINE = "#e6e9f0";
        public static final String BRAND = "#1f6a5a";
        public static final String LOGIN_BG = "#f5f7fb";
        public static final String LOGIN_CARD = "#ffffff";
        public static final String LOGIN_BRAND = "#1f6a5a";
        public static final String LOGIN_BTN = "#1f6a5a";
    }

    /** Palette for the Dark theme - mirrors [data-theme="dark"] in theme/theme.css. */
    public static final class Dark {
        public static final String BG = "#0f172a";
        public static final String SURFACE = "#1e293b";
        public static final String INK = "#e2e8f0";
        public static final String MUTED = "#94a3b8";
        public static final String LINE = "#334155";
        public static final String BRAND = "#38bdf8";
        public static final String LOGIN_BG = "#0f172a";
        public static final String LOGIN_CARD = "#1e293b";
        public static final String LOGIN_BRAND = "#60a5fa";
        public static final String LOGIN_BTN = "#2563eb";
    }

    /** Toggle between White and Dark. */
    public static Mode toggle(Mode current) {
        return (current == null ? Mode.LIGHT : current).toggle();
    }

    /** Resolve a saved preference ("light" / "dark") to a Mode. */
    public static Mode fromPreference(String stored) {
        return Mode.fromKey(stored);
    }

    /** JavaFX stylesheet path (web equivalent: /theme/theme.css). */
    public static String stylesheet(Mode mode) {
        return "/theme/theme.css";
    }

    /** CSS class added to the JavaFX root (matches web <html class>). */
    public static String styleClass(Mode mode) {
        return mode == Mode.DARK ? "theme-dark" : "theme-light";
    }

    /** Apply a theme to a JavaFX Parent root. */
    public static void apply(Parent root, Mode mode) {
        if (root == null) return;
        Mode m = (mode == null ? Mode.LIGHT : mode);
        root.getStyleClass().removeAll("theme-light", "theme-dark");
        root.getStyleClass().add(styleClass(m));
    }

    /** Apply a theme to a JavaFX Scene (root + stylesheet). */
    public static void apply(Scene scene, Mode mode) {
        if (scene == null) return;
        Mode m = (mode == null ? Mode.LIGHT : mode);
        apply(scene.getRoot(), m);
        String css = stylesheet(m);
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }

    /** Colors for a given mode (use in JavaFX styles, matching the web). */
    public static String bg(Mode mode)      { return mode == Mode.DARK ? Dark.BG : Light.BG; }
    public static String surface(Mode mode) { return mode == Mode.DARK ? Dark.SURFACE : Light.SURFACE; }
    public static String ink(Mode mode)     { return mode == Mode.DARK ? Dark.INK : Light.INK; }
    public static String muted(Mode mode)   { return mode == Mode.DARK ? Dark.MUTED : Light.MUTED; }
    public static String line(Mode mode)    { return mode == Mode.DARK ? Dark.LINE : Light.LINE; }
    public static String brand(Mode mode)   { return mode == Mode.DARK ? Dark.BRAND : Light.BRAND; }

    /** Small standalone demo: prints both palettes. */
    public static void main(String[] args) {
        for (Mode m : Mode.values()) {
            System.out.println(m.label() + " [" + m.key() + "]  bg=" + bg(m)
                + "  surface=" + surface(m) + "  ink=" + ink(m)
                + "  muted=" + muted(m) + "  line=" + line(m)
                + "  brand=" + brand(m));
        }
        System.out.println("toggle(LIGHT) -> " + toggle(Mode.LIGHT));
        System.out.println("theme.css -> " + stylesheet(Mode.DARK));
    }
}
