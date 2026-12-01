package com.karine.cobblestonearmor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * 模组配置，位于 {@code config/cobblestone_armor.json}，首次启动自动生成。
 *
 * <p>只包含「可调手感」的参数；护甲值、耐久等注册期数据不在此列（改动需要重开世界才会完全生效）。
 */
public final class CobblestoneArmorConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("cobblestone_armor.json");

    /** 玩家每穿戴一件圆石铠的移动速度惩罚（0.03 = 3%）。 */
    public double playerSlowdownPerPiece = 0.03;
    /** 穿齐四件时的护甲韧性加成。 */
    public double fullSetToughness = 3.0;
    /** 穿齐四件时的击退抗性加成（0.15 = 15%）。 */
    public double fullSetKnockback = 0.15;
    /** 石马铠 / 石狼铠的移动速度惩罚（0.08 = 8%）。 */
    public double mountSlowdown = 0.08;
    /** 石马铠 / 石狼铠是否提供隐藏的抗性提升 I。 */
    public boolean mountResistance = true;

    public static CobblestoneArmorConfig load() {
        if (Files.exists(PATH)) {
            try (var reader = Files.newBufferedReader(PATH)) {
                CobblestoneArmorConfig loaded = GSON.fromJson(reader, CobblestoneArmorConfig.class);
                if (loaded != null) {
                    CobblestoneArmorMod.LOGGER.info("已载入配置: {}", PATH);
                    return loaded;
                }
            } catch (Exception exception) {
                CobblestoneArmorMod.LOGGER.warn("配置读取失败，改用默认值: {}", PATH, exception);
            }
        }
        CobblestoneArmorConfig defaults = new CobblestoneArmorConfig();
        defaults.save();
        return defaults;
    }

    private void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
            CobblestoneArmorMod.LOGGER.info("已生成默认配置: {}", PATH);
        } catch (Exception exception) {
            CobblestoneArmorMod.LOGGER.warn("配置写入失败: {}", PATH, exception);
        }
    }
}
