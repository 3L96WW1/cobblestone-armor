package com.karine.cobblestonearmor.mixin;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 让自定狼铠也能给狼穿上。
 *
 * <p>原版 {@code WolfEntity#interactMob} 用 {@code stack.isOf(Items.WOLF_ARMOR)} 判断手持物是否为狼铠，
 * 这使得任何非原版狼铠都无法通过右键装备。这里把该判断改为「原版狼铠，或任何 CANINE 类型的动物护甲」，
 * 之后的驯服校验、装备音效、剪除与修复逻辑仍然完全走原版代码。
 */
@Mixin(WolfEntity.class)
public class WolfEntityMixin {
    @Redirect(
        method = "interactMob",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z",
            ordinal = 1
        )
    )
    private boolean cobblestoneArmorAcceptsWolfArmor(ItemStack stack, Item item) {
        if (stack.isOf(item)) {
            return true;
        }
        return item == Items.WOLF_ARMOR
            && stack.getItem() instanceof AnimalArmorItem animalArmor
            && animalArmor.getType() == AnimalArmorItem.Type.CANINE;
    }

    /**
     * 修复时使用「狼身上那件护甲自己的修复材料」。
     *
     * <p>原版这段判断写死了 {@code ArmorMaterials.ARMADILLO} 的修复材料（犰狳鳞甲），
     * 自定狼铠因此只能用鳞甲修。改为跟随当前所穿护甲的材质后，石狼铠就能用圆石修复。
     */
    @Redirect(
        method = "interactMob",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/recipe/Ingredient;test(Lnet/minecraft/item/ItemStack;)Z"
        )
    )
    private boolean cobblestoneArmorRepairIngredient(Ingredient ingredient, ItemStack stack, PlayerEntity player, Hand hand) {
        WolfEntity wolf = (WolfEntity) (Object) this;
        ItemStack armor = wolf.getEquippedStack(EquipmentSlot.BODY);
        if (armor.getItem() instanceof AnimalArmorItem animalArmor) {
            return animalArmor.getMaterial().value().repairIngredient().get().test(stack);
        }
        return ingredient.test(stack);
    }
}
