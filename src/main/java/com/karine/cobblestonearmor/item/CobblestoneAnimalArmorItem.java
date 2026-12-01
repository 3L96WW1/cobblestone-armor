package com.karine.cobblestonearmor.item;

import java.util.List;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 动物护甲（马铠 / 狼铠）的圆石版本。
 *
 * <p>实体贴图路径由护甲材质的注册名推导，因此石马铠使用
 * {@code cobblestone_armor:textures/entity/horse/armor/horse_armor_cobblestone.png}，
 * 石狼铠使用 {@code cobblestone_armor:textures/entity/wolf/wolf_armor.png}。
 */
public class CobblestoneAnimalArmorItem extends AnimalArmorItem {
    private final String loreKey;

    public CobblestoneAnimalArmorItem(RegistryEntry<ArmorMaterial> material, Type type, Item.Settings settings, String loreKey) {
        super(material, type, false, settings);
        this.loreKey = loreKey;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable(loreKey).formatted(Formatting.GRAY, Formatting.ITALIC));
        tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.heavy").formatted(Formatting.RED));
        if (this.getType() == Type.CANINE) {
            tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.wolf_heavy").formatted(Formatting.DARK_GRAY));
            tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.wolf_resistance").formatted(Formatting.DARK_GRAY));
        }
        super.appendTooltip(stack, context, tooltip, type);
    }
}
