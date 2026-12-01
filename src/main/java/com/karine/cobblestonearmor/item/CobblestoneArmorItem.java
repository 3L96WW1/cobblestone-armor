package com.karine.cobblestonearmor.item;

import com.karine.cobblestonearmor.CobblestoneArmorMod;
import java.util.List;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 圆石铠部件。
 *
 * <p>提示框按模组常见排版：一行风味描述、一个「套装效果」区块，末尾附当前穿戴进度。
 * 穿戴件数由客户端入口注入的取值器提供，服务端返回 -1（不显示进度行）。
 */
public class CobblestoneArmorItem extends ArmorItem {
    public CobblestoneArmorItem(RegistryEntry<ArmorMaterial> material, Type type, Item.Settings settings) {
        super(material, type, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.lore").formatted(Formatting.GRAY, Formatting.ITALIC));
        tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.heavy").formatted(Formatting.RED));
        tooltip.add(Text.empty());
        tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.set.title").formatted(Formatting.GOLD));

        int worn = CobblestoneArmorMod.wornPieces();
        boolean fullSet = worn >= 4;

        tooltip.add(bullet("item.cobblestone_armor.tooltip.set.piece", Formatting.GRAY));
        tooltip.add(bullet("item.cobblestone_armor.tooltip.set.full", fullSet ? Formatting.GREEN : Formatting.DARK_GRAY));

        if (worn >= 0) {
            tooltip.add(Text.translatable("item.cobblestone_armor.tooltip.worn", worn, 4)
                .formatted(fullSet ? Formatting.GREEN : Formatting.DARK_GRAY));
        }
        super.appendTooltip(stack, context, tooltip, type);
    }

    /** 该物品是否为完好（未损坏）的圆石铠部件；耐久归零的护甲不再提供任何效果。 */
    public static boolean isIntactPiece(ItemStack stack) {
        if (!(stack.getItem() instanceof CobblestoneArmorItem)) {
            return false;
        }
        return stack.getMaxDamage() <= 0 || stack.getDamage() < stack.getMaxDamage();
    }

    private static Text bullet(String key, Formatting color) {
        return Text.literal("◆ ").formatted(Formatting.DARK_GRAY)
            .append(Text.translatable(key).formatted(color));
    }
}
