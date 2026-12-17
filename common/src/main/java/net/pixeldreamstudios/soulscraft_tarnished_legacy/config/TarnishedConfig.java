package net.pixeldreamstudios.soulscraft_tarnished_legacy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.architectury.platform.Platform;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TarnishedConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoulsCraftTarnishedLegacy.MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = SoulsCraftTarnishedLegacy.MOD_ID + ".json";

    public static final int DEFAULT_RELIC_USES = 1;
    public static final int MIN_RELIC_USES = 1;
    public static final int MAX_RELIC_USES = 4;

    public static final double DEFAULT_LOOT_MULTIPLIER = 1.0D;
    public static final double MIN_LOOT_MULTIPLIER = 0.0D;
    public static final double MAX_LOOT_MULTIPLIER = 5.0D;

    public static final double DEFAULT_DURABILITY_MULTIPLIER = 1.0D;
    public static final double MIN_DURABILITY_MULTIPLIER = 0.25D;
    public static final double MAX_DURABILITY_MULTIPLIER = 5.0D;

    private static volatile TarnishedConfig instance;

    private final int relicUsesPerItem;
    private final double relicLootChanceMultiplier;
    private final double armorDurabilityMultiplier;
    private final double weaponDurabilityMultiplier;

    private TarnishedConfig(
            int relicUsesPerItem,
            double relicLootChanceMultiplier,
            double armorDurabilityMultiplier,
            double weaponDurabilityMultiplier
    ) {
        this.relicUsesPerItem = clampInt(relicUsesPerItem, MIN_RELIC_USES, MAX_RELIC_USES);
        this.relicLootChanceMultiplier = clampDouble(
                relicLootChanceMultiplier, MIN_LOOT_MULTIPLIER, MAX_LOOT_MULTIPLIER, DEFAULT_LOOT_MULTIPLIER);
        this.armorDurabilityMultiplier = clampDouble(
                armorDurabilityMultiplier, MIN_DURABILITY_MULTIPLIER, MAX_DURABILITY_MULTIPLIER, DEFAULT_DURABILITY_MULTIPLIER);
        this.weaponDurabilityMultiplier = clampDouble(
                weaponDurabilityMultiplier, MIN_DURABILITY_MULTIPLIER, MAX_DURABILITY_MULTIPLIER, DEFAULT_DURABILITY_MULTIPLIER);
    }

    public int relicUsesPerItem() {
        return this.relicUsesPerItem;
    }

    public double relicLootChanceMultiplier() {
        return this.relicLootChanceMultiplier;
    }

    public double armorDurabilityMultiplier() {
        return this.armorDurabilityMultiplier;
    }

    public double weaponDurabilityMultiplier() {
        return this.weaponDurabilityMultiplier;
    }

    public static TarnishedConfig get() {
        TarnishedConfig current = instance;
        if (current == null) {
            return load();
        }
        return current;
    }

    public static synchronized TarnishedConfig load() {
        Path path = Platform.getConfigFolder().resolve(FILE_NAME);
        RawConfig raw = new RawConfig();
        boolean shouldWrite = !Files.exists(path);

        if (!shouldWrite) {
            try (Reader reader = Files.newBufferedReader(path)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) {
                    JsonObject obj = parsed.getAsJsonObject();
                    if (obj.has("relicUsesPerItem")) {
                        raw.relicUsesPerItem = obj.get("relicUsesPerItem").getAsInt();
                    } else {
                        shouldWrite = true;
                    }
                    if (obj.has("relicLootChanceMultiplier")) {
                        raw.relicLootChanceMultiplier = obj.get("relicLootChanceMultiplier").getAsDouble();
                    } else {
                        shouldWrite = true;
                    }
                    if (obj.has("armorDurabilityMultiplier")) {
                        raw.armorDurabilityMultiplier = obj.get("armorDurabilityMultiplier").getAsDouble();
                    } else {
                        shouldWrite = true;
                    }
                    if (obj.has("weaponDurabilityMultiplier")) {
                        raw.weaponDurabilityMultiplier = obj.get("weaponDurabilityMultiplier").getAsDouble();
                    } else {
                        shouldWrite = true;
                    }
                } else {
                    shouldWrite = true;
                }
            } catch (IOException | JsonParseException | UnsupportedOperationException | NumberFormatException e) {
                LOGGER.warn("Failed to read {}, falling back to defaults: {}", path, e.getMessage());
                shouldWrite = true;
            }
        }

        int clampedUses = clampInt(raw.relicUsesPerItem, MIN_RELIC_USES, MAX_RELIC_USES);
        double clampedLoot = clampDouble(
                raw.relicLootChanceMultiplier, MIN_LOOT_MULTIPLIER, MAX_LOOT_MULTIPLIER, DEFAULT_LOOT_MULTIPLIER);
        double clampedArmorDur = clampDouble(
                raw.armorDurabilityMultiplier, MIN_DURABILITY_MULTIPLIER, MAX_DURABILITY_MULTIPLIER, DEFAULT_DURABILITY_MULTIPLIER);
        double clampedWeaponDur = clampDouble(
                raw.weaponDurabilityMultiplier, MIN_DURABILITY_MULTIPLIER, MAX_DURABILITY_MULTIPLIER, DEFAULT_DURABILITY_MULTIPLIER);

        if (clampedUses != raw.relicUsesPerItem
                || clampedLoot != raw.relicLootChanceMultiplier
                || clampedArmorDur != raw.armorDurabilityMultiplier
                || clampedWeaponDur != raw.weaponDurabilityMultiplier) {
            raw.relicUsesPerItem = clampedUses;
            raw.relicLootChanceMultiplier = clampedLoot;
            raw.armorDurabilityMultiplier = clampedArmorDur;
            raw.weaponDurabilityMultiplier = clampedWeaponDur;
            shouldWrite = true;
        }

        if (shouldWrite) {
            writeDefault(path, raw);
        }

        instance = new TarnishedConfig(clampedUses, clampedLoot, clampedArmorDur, clampedWeaponDur);
        return instance;
    }

    private static void writeDefault(Path path, RawConfig raw) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(raw, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write config {}: {}", path, e.getMessage());
        }
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max, double fallback) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    @SuppressWarnings("unused")
    private static final class RawConfig {
        String _comment_relicUsesPerItem =
                "Number of crafts each Tarnished relic lasts before being consumed (1 to 4; default 1).";
        int relicUsesPerItem = DEFAULT_RELIC_USES;

        String _comment_relicLootChanceMultiplier =
                "Global multiplier for all relic chest and mob drop chances (0.0 disables drops, 1.0 = default, up to 5.0).";
        double relicLootChanceMultiplier = DEFAULT_LOOT_MULTIPLIER;

        String _comment_armorDurabilityMultiplier =
                "Global multiplier for Tarnished Legacy armor durability (0.25 to 5.0; default 1.0).";
        double armorDurabilityMultiplier = DEFAULT_DURABILITY_MULTIPLIER;

        String _comment_weaponDurabilityMultiplier =
                "Global multiplier for Tarnished Legacy weapon and shield durability (0.25 to 5.0; default 1.0).";
        double weaponDurabilityMultiplier = DEFAULT_DURABILITY_MULTIPLIER;
    }
}
