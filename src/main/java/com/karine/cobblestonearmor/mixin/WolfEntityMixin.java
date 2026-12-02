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
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
     * 让 {@code hasArmor()} 认得自定狼铠。
     *
     * <p>原版实现是 {@code getBodyArmor().isOf(Items.WOLF_ARMOR)}，因此自定狼铠虽然穿上了，
     * 渲染层与「用剪刀取下」等逻辑都认不出来。这里把判定放宽为「原版狼铠或任何 CANINE 动物护甲」。
     */
    @Redirect(
        method = "hasArmor",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z")
    )
    private boolean cobblestoneArmorHasArmor(ItemStack stack, Item item) {
        if (stack.isOf(item)) {
            return true;
        }
        return item == Items.WOLF_ARMOR
            && stack.getItem() instanceof AnimalArmorItem animalArmor
            && animalArmor.getType() == AnimalArmorItem.Type.CANINE;
    }

    /**
     * 主手空、副手持圆石狼铠时，也能通过右键装备。
     *
     * <p>原版只处理「参与交互的那只手」，空手右键会先把狼切换成坐下，副手永远轮不到。
     * 这里在主手为空时把交互转交给副手，其余判定仍走原版。
     */
    @Inject(method = "interactMob", at = @At("HEAD"), cancellable = true)
    private void cobblestoneArmorOffhandEquip(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty()) {
            return;
        }
        ItemStack offhand = player.getOffHandStack();
        if (offhand.getItem() instanceof AnimalArmorItem armor && armor.getType() == AnimalArmorItem.Type.CANINE) {
            WolfEntity wolf = (WolfEntity) (Object) this;
            cir.setReturnValue(wolf.interactMob(player, Hand.OFF_HAND));
        }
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
