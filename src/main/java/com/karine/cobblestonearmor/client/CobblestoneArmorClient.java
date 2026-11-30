package com.karine.cobblestonearmor.client;

import com.karine.cobblestonearmor.CobblestoneArmorMod;
import com.karine.cobblestonearmor.item.CobblestoneArmorItem;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;

/** 客户端入口：为提示框提供「当前穿戴了几件」的信息。 */
public class CobblestoneArmorClient implements ClientModInitializer {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        CobblestoneArmorMod.wornPiecesSupplier = () -> {
            if (MinecraftClient.getInstance().player == null) {
                return -1;
            }
            int pieces = 0;
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                if (CobblestoneArmorItem.isIntactPiece(MinecraftClient.getInstance().player.getEquippedStack(slot))) {
                    pieces++;
                }
            }
            return pieces;
        };
    }
}
