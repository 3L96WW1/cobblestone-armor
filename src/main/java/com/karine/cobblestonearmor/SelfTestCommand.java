package com.karine.cobblestonearmor;

import com.karine.cobblestonearmor.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * 自检命令：{@code /cobblestoneselftest}
 *
 * <p>用于在整合包 / Sinytra Connector 等环境里快速确认：模组版本、物品与配方是否齐全、
 * 以及狼铠的两处 mixin（{@code hasArmor} 识别）是否真的生效。
 */
public final class SelfTestCommand {
    private static final List<String> ITEMS = List.of(
        "cobblestone_helmet", "cobblestone_chestplate", "cobblestone_leggings", "cobblestone_boots",
        "cobblestone_horse_armor", "cobblestone_wolf_armor"
    );

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            CommandManager.literal("cobblestoneselftest").executes(ctx -> {
                var server = ctx.getSource().getServer();
                String version = net.fabricmc.loader.api.FabricLoader.getInstance()
                    .getModContainer(CobblestoneArmorMod.MOD_ID)
                    .map(c -> c.getMetadata().getVersion().getFriendlyString())
                    .orElse("unknown");

                // 1) 物品注册
                long registered = ITEMS.stream()
                    .filter(path -> net.minecraft.registry.Registries.ITEM.get(Identifier.of(CobblestoneArmorMod.MOD_ID, path))
                        != net.minecraft.item.Items.AIR)
                    .count();

                // 2) 配方
                long recipes = ITEMS.stream()
                    .filter(path -> server.getRecipeManager()
                        .get(Identifier.of(CobblestoneArmorMod.MOD_ID, path)).isPresent())
                    .count();

                // 3) 狼铠 mixin 自检：不进入世界的临时狼
                WolfEntity probe = new WolfEntity(EntityType.WOLF, ctx.getSource().getWorld());
                probe.equipStack(EquipmentSlot.BODY, new ItemStack(ModItems.COBBLESTONE_WOLF_ARMOR));
                boolean wolfArmorMixin = probe.hasArmor();

                String line = String.format(
                    "圆石铠自检 %s｜物品 %d/6｜配方 %d/6｜狼铠修正 %s",
                    version, registered, recipes, wolfArmorMixin ? "生效" : "未生效（mixin 未应用）");
                CobblestoneArmorMod.LOGGER.info("{}", line);
                ctx.getSource().sendFeedback(() -> Text.literal(line), false);
                return 1;
            })
        ));
    }

    private SelfTestCommand() {
    }
}
