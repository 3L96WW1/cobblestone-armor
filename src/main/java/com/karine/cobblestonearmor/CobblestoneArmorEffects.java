package com.karine.cobblestonearmor;

import com.karine.cobblestonearmor.item.CobblestoneAnimalArmorItem;
import com.karine.cobblestonearmor.item.CobblestoneArmorItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

/**
 * 圆石铠的被动效果。
 *
 * <p><b>重量</b>：每穿戴一件圆石铠，移动速度 -3%，四件合计 -12%。
 * <p><b>全套</b>：穿齐四件额外获得 +3 护甲韧性与 +15% 击退抗性。
 * <p><b>石马铠 / 石狼铠</b>：马或狼穿戴时移动速度 -8%，并获得隐藏的「抗性提升 I」
 * （受到伤害 -20%），效果每秒刷新一次，脱下后 3 秒内自然结束。
 *
 * <p>两种效果都用临时属性修饰符实现：不进存档、下线即失效，每 10 tick 按当前装备重新校准，
 * 换装、死亡、掉装备都能正确收回，不会因反复穿脱而叠加。
 */
public final class CobblestoneArmorEffects {
    private static final Identifier TOUGHNESS_ID = CobblestoneArmorMod.id("full_set_toughness");
    private static final Identifier KNOCKBACK_ID = CobblestoneArmorMod.id("full_set_knockback");
    private static final Identifier WEIGHT_ID = CobblestoneArmorMod.id("weight_slowdown");

    private static final Identifier MOUNT_WEIGHT_ID = CobblestoneArmorMod.id("mount_weight_slowdown");

    private static final double DEFAULT_BONUS_TOUGHNESS = 3.0;
    private static final double DEFAULT_BONUS_KNOCKBACK = 0.15;
    /** 每件圆石铠降低的移动速度比例。 */
    private static final double DEFAULT_SLOWDOWN_PER_PIECE = 0.03;
    private static final int CHECK_INTERVAL = 10;
    /** 石马铠 / 石狼铠：移动速度惩罚与抗性效果参数。 */
    private static final double DEFAULT_MOUNT_SLOWDOWN = 0.08;
    private static final int MOUNT_EFFECT_DURATION = 60;
    private static final int MOUNT_INTERVAL = 20;

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % CHECK_INTERVAL != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                update(player);
            }
            if (server.getTicks() % MOUNT_INTERVAL == 0) {
                for (ServerWorld world : server.getWorlds()) {
                    for (Entity entity : world.iterateEntities()) {
                        if (entity instanceof WolfEntity || entity instanceof AbstractHorseEntity) {
                            updateMount((LivingEntity) entity);
                        }
                    }
                }
            }
        });
    }

    private static void update(ServerPlayerEntity player) {
        int pieces = wornPieces(player);
        boolean fullSet = pieces == 4;

        // 重量：按件数线性减速
        setModifier(
            player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED),
            WEIGHT_ID,
            -config().playerSlowdownPerPiece * pieces,
            Operation.ADD_MULTIPLIED_TOTAL,
            pieces > 0
        );

        boolean justCompleted = setModifier(
            player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS),
            TOUGHNESS_ID,
            config().fullSetToughness,
            Operation.ADD_VALUE,
            fullSet
        );
        setModifier(
            player.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE),
            KNOCKBACK_ID,
            config().fullSetKnockback,
            Operation.ADD_VALUE,
            fullSet
        );

        if (justCompleted) {
            // 穿上最后一件时播放石头落位音效
            player.getWorld().playSound(
                null,
                player.getBlockPos(),
                SoundEvents.BLOCK_STONE_PLACE,
                SoundCategory.PLAYERS,
                0.6F,
                0.75F
            );
        }
    }

    /** 石马铠 / 石狼铠：沉重减速 + 抗性提升 I。 */
    private static CobblestoneArmorConfig config() {
        return CobblestoneArmorMod.config;
    }

    private static void updateMount(LivingEntity mount) {
        ItemStack armor = mount.getEquippedStack(EquipmentSlot.BODY);
        boolean wearing = armor.getItem() instanceof CobblestoneAnimalArmorItem;

        setModifier(
            mount.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED),
            MOUNT_WEIGHT_ID,
            -config().mountSlowdown,
            Operation.ADD_MULTIPLIED_TOTAL,
            wearing
        );

        if (wearing && config().mountResistance) {
            // 隐藏的抗性提升 I：无粒子、无图标，靠提示框说明
            mount.addStatusEffect(new StatusEffectInstance(
                StatusEffects.RESISTANCE, MOUNT_EFFECT_DURATION, 0, false, false, false
            ));
        }
    }

    /** @return 本次是否新加上了修饰符 */
    private static boolean setModifier(
        EntityAttributeInstance instance,
        Identifier id,
        double value,
        Operation operation,
        boolean enabled
    ) {
        if (instance == null) {
            return false;
        }
        EntityAttributeModifier existing = instance.getModifier(id);
        if (!enabled) {
            if (existing != null) {
                instance.removeModifier(id);
            }
            return false;
        }
        if (existing != null
            && existing.operation() == operation
            && Math.abs(existing.value() - value) < 1.0E-9) {
            return false;
        }
        if (existing != null) {
            instance.removeModifier(id);
        }
        instance.addTemporaryModifier(new EntityAttributeModifier(id, value, operation));
        return true;
    }


    public static int wornPieces(ServerPlayerEntity player) {
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[] {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        }) {
            if (CobblestoneArmorItem.isIntactPiece(player.getEquippedStack(slot))) {
                pieces++;
            }
        }
        return pieces;
    }

    private CobblestoneArmorEffects() {
    }
}
