package de.beispiel.invseehotkey;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public int reach = 15;
    public int size = 100;       // Prozent
    public int posX = 50;        // Prozent der Bildschirmbreite
    public int posY = 75;        // Prozent der Bildschirmhöhe
    public String textColor = "8AE68A";
    public String nameColor = "FFFFFF";
    public String noneColor = "FF8A8A";
    public boolean showNone = true;
    public boolean marker = true;
    public String markerColor = "FFD700";
    public int style = 0;        // 0 = Umriss, 1 = Fadenkreuz, 2 = beides
    public boolean pulse = false;
    public String symbol = "[ ]";

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseehotkey.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {
        }
        return new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(INSTANCE));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int rgb(String hex) {
        try {
            return Integer.parseInt(hex.replace("#", ""), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }

    public int markerRgb() {
        int c = rgb(markerColor);
        if (!pulse) return c;
        double f = 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 150.0);
        int r = (int) (((c >> 16) & 255) * f), g = (int) (((c >> 8) & 255) * f), b = (int) ((c & 255) * f);
        return r << 16 | g << 8 | b;
    }
}
