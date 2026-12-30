package dev.nova;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("novavisuals.properties");
    private static final int[] COLORS = {0xFF8B5CF6, 0xFF22D3EE, 0xFFF472B6, 0xFF4ADE80, 0xFFFBBF24};
    private static int color = 0;
    private static final String[] SKY_NAMES = {"обычное", "фиолетовое", "розовое", "закат", "красное", "мятное"};
    private static final int[] SKY_COLORS = {0, 0xFF5B2A86, 0xFFF29AC2, 0xFFF2783C, 0xFF8A1C1C, 0xFF5FD9B0};
    private static int sky = 0;
    private static final String[] WEATHER_NAMES = {"обычная", "дождь", "сакура", "зима", "осень"};
    private static int weather = 0;

    public static int weather() { return weather; }

    public static String weatherName() { return WEATHER_NAMES[weather]; }

    public static void nextWeather() { weather = (weather + 1) % WEATHER_NAMES.length; }

    public static boolean customSky() { return sky != 0; }

    public static int skyColor() { return SKY_COLORS[sky]; }

    public static String skyName() { return SKY_NAMES[sky]; }

    public static void nextSky() { sky = (sky + 1) % SKY_COLORS.length; }

    public static int accent() { return COLORS[color]; }

    public static void nextColor() { color = (color + 1) % COLORS.length; }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Module m : Module.values())
                m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.enabled)));
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
            sky = Math.floorMod(Integer.parseInt(p.getProperty("sky", "0")), SKY_COLORS.length);
            weather = Math.floorMod(Integer.parseInt(p.getProperty("weather", "0")), WEATHER_NAMES.length);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[Nova] config load failed: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.enabled));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("sky", String.valueOf(sky));
        p.setProperty("weather", String.valueOf(weather));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Nova Visuals");
        } catch (IOException e) {
            System.err.println("[Nova] config save failed: " + e);
        }
    }
}
