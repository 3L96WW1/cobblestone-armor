package com.karine.cobblestonearmor.registry;

import com.karine.cobblestonearmor.CobblestoneArmorMod;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * 圆石护甲材质。
 *
 * <p>数值定位在铁与锁链之间：护甲值合计 16（铁 15，钻石 20），本身不带韧性与击退抗性
 * （这两项在穿戴齐全时由全套效果提供），耐久倍率 13，略低于铁甲；附魔性 11。
 * 修理材料就是圆石本身。
 * 代价是重：每件降低 3% 移动速度，见 {@link com.karine.cobblestonearmor.CobblestoneArmorEffects}。
 */
public final class ModArmorMaterials {
    public static final RegistryKey<ArmorMaterial> COBBLESTONE_KEY =
        RegistryKey.of(RegistryKeys.ARMOR_MATERIAL, CobblestoneArmorMod.id("cobblestone"));

    /** 耐久倍率：略低于原版铁甲（头盔 143 / 胸甲 208 / 护腿 195 / 靴子 169）。 */
    public static final int DURABILITY_MULTIPLIER = 13;

    public static final RegistryEntry<ArmorMaterial> COBBLESTONE = Registry.registerReference(
        Registries.ARMOR_MATERIAL,
        COBBLESTONE_KEY,
        new ArmorMaterial(
            defense(),
            11,   // 附魔性：介于钻石（10）与铁（14）之间
            stoneEquipSound(),
            () -> Ingredient.ofItems(Items.COBBLESTONE),
            List.of(new ArmorMaterial.Layer(CobblestoneArmorMod.id("cobblestone"))),
            0.0F,   // 护甲韧性按件累加，这里留 0，韧性全部由全套效果提供
            0.0F    // 击退抗性同理，避免廉价材料堆出过高的数值
        )
    );

    private static Map<ArmorItem.Type, Integer> defense() {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.CHESTPLATE, 6);
        defense.put(ArmorItem.Type.LEGGINGS, 5);
        defense.put(ArmorItem.Type.BOOTS, 2);
        defense.put(ArmorItem.Type.BODY, 5);   // 马铠 / 狼铠
        return defense;
    }

    /** 穿脱时是石头的磕碰声，而不是金属声。 */
    private static RegistryEntry<SoundEvent> stoneEquipSound() {
        RegistryEntry<SoundEvent> entry = Registries.SOUND_EVENT.getEntry(SoundEvents.BLOCK_STONE_PLACE);
        return entry != null ? entry : SoundEvents.ITEM_ARMOR_EQUIP_IRON;
    }

    public static void init() {
        // 触发类加载，完成注册
    }

    private ModArmorMaterials() {
    }
}
