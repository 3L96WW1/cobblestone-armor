package com.karine.cobblestonearmor.mixin;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让自定狼铠能像原版狼铠一样使用。
 *
 * <p>原版把狼铠写死成 {@code Items.WOLF_ARMOR}，共三处：{@code interactMob} 的手持判定、
 * {@code hasArmor()}、以及修复材料（犰狳鳞甲）。这里逐一放宽为「原版狼铠或任何 {@code CANINE} 动物护甲」。
 *
 * <p>为了避免依赖原版字节码的指令序号（NeoForge / Sinytra Connector 等环境会改动这些方法，
 * 序号定位会指错位置），装备与 {@code hasArmor()} 都改为在方法头注入，
 * 只有修复材料一处仍是 {@code @Redirect}（且 {@code require = 0}，匹配不到时退化为原版行为而不是崩溃）。
 */
@Mixin(WolfEntity.class)
public class WolfEntityMixin {
    private static boolean isCobblestoneWolfArmor(ItemStack stack) {
        return stack.getItem() instanceof AnimalArmorItem armor
            && armor.getType() == AnimalArmorItem.Type.CANINE;
    }

    /**
     * 装备：主手或副手持圆石狼铠时右键即可穿上；已驯服且主人是自己才会生效。
     */
    @Inject(method = "interactMob", at = @At("HEAD"), cancellable = true)
    private void cobblestoneArmorEquip(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        WolfEntity wolf = (WolfEntity) (Object) this;
        ItemStack held = player.getStackInHand(hand);
        if (!isCobblestoneWolfArmor(held)) {
            // 主手空、副手持铠时也能装备（原版空手右键会先切坐下）
            if (hand != Hand.MAIN_HAND || !held.isEmpty() || !isCobblestoneWolfArmor(player.getOffHandStack())) {
                return;
            }
            held = player.getOffHandStack();
        }

        if (wolf.getWorld().isClient) {
            cir.setReturnValue(ActionResult.SUCCESS);
            return;
        }
        if (!wolf.isTamed() || !wolf.isOwner(player) || wolf.hasArmor()) {
            return; // 未驯服 / 不是主人 / 已有护甲：交回原版逻辑
        }

        wolf.equipStack(EquipmentSlot.BODY, held.copy());
        wolf.getWorld().playSound(
            null, wolf.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_WOLF.value(), SoundCategory.NEUTRAL, 1.0F, 1.0F
        );
        if (!player.isCreative()) {
            held.decrement(1);
        }
        cir.setReturnValue(ActionResult.SUCCESS);
    }

    /**
     * 让 {@code hasArmor()} 认得自定狼铠：渲染层与「用剪刀取下」都依赖它。
     */
    @Inject(method = "hasArmor", at = @At("HEAD"), cancellable = true)
    private void cobblestoneArmorHasArmor(CallbackInfoReturnable<Boolean> cir) {
        WolfEntity wolf = (WolfEntity) (Object) this;
        if (isCobblestoneWolfArmor(wolf.getEquippedStack(EquipmentSlot.BODY))) {
            cir.setReturnValue(true);
        }
    }

    /**
     * 修复时使用「狼身上那件护甲自己的修复材料」，使石狼铠可以用圆石修复。
     *
     * <p>{@code require = 0}：若目标调用在某些加载器下不存在，则跳过注（退化为原版鳞甲修复）而不崩溃。
     */
    @Redirect(
        method = "interactMob",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/recipe/Ingredient;test(Lnet/minecraft/item/ItemStack;)Z"),
        require = 0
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
