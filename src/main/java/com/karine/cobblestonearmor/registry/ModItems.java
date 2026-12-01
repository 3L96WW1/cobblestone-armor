package com.karine.cobblestonearmor.registry;

import com.karine.cobblestonearmor.CobblestoneArmorMod;
import com.karine.cobblestonearmor.item.CobblestoneAnimalArmorItem;
import com.karine.cobblestonearmor.item.CobblestoneArmorItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 四件圆石铠，全部用圆石合成与修复。 */
public final class ModItems {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item COBBLESTONE_HELMET = register("cobblestone_helmet", ArmorItem.Type.HELMET);
    public static final Item COBBLESTONE_CHESTPLATE = register("cobblestone_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final Item COBBLESTONE_LEGGINGS = register("cobblestone_leggings", ArmorItem.Type.LEGGINGS);
    public static final Item COBBLESTONE_BOOTS = register("cobblestone_boots", ArmorItem.Type.BOOTS);
    public static final Item COBBLESTONE_HORSE_ARMOR = registerAnimal(
        "cobblestone_horse_armor", AnimalArmorItem.Type.EQUESTRIAN,
        new Item.Settings().maxCount(1).maxDamage(32), "item.cobblestone_armor.tooltip.horse_armor");
    public static final Item COBBLESTONE_WOLF_ARMOR = registerAnimal(
        "cobblestone_wolf_armor", AnimalArmorItem.Type.CANINE,
        new Item.Settings().maxCount(1).maxDamage(32), "item.cobblestone_armor.tooltip.wolf_armor");

    private static Item register(String name, ArmorItem.Type type) {
        Item item = Registry.register(
            Registries.ITEM,
            CobblestoneArmorMod.id(name),
            new CobblestoneArmorItem(
                ModArmorMaterials.COBBLESTONE,
                type,
                new Item.Settings()
                    .maxCount(1)
                    .maxDamage(type.getMaxDamage(ModArmorMaterials.DURABILITY_MULTIPLIER))
            )
        );
        ITEMS.put(name, item);
        return item;
    }

    private static Item registerAnimal(String name, AnimalArmorItem.Type type, Item.Settings settings, String loreKey) {
        Item item = Registry.register(
            Registries.ITEM,
            CobblestoneArmorMod.id(name),
            new CobblestoneAnimalArmorItem(ModArmorMaterials.COBBLESTONE, type, settings, loreKey)
        );
        ITEMS.put(name, item);
        return item;
    }

    public static Map<String, Item> all() {
        return Map.copyOf(ITEMS);
    }

    public static void addToCombatTab(ItemGroup.Entries entries) {
        entries.add(COBBLESTONE_HELMET);
        entries.add(COBBLESTONE_CHESTPLATE);
        entries.add(COBBLESTONE_LEGGINGS);
        entries.add(COBBLESTONE_BOOTS);
        entries.add(COBBLESTONE_HORSE_ARMOR);
        entries.add(COBBLESTONE_WOLF_ARMOR);
    }

    public static void addToGroup(ItemGroup.Entries entries) {
        entries.add(COBBLESTONE_HELMET);
        entries.add(COBBLESTONE_CHESTPLATE);
        entries.add(COBBLESTONE_LEGGINGS);
        entries.add(COBBLESTONE_BOOTS);
        entries.add(COBBLESTONE_HORSE_ARMOR);
        entries.add(COBBLESTONE_WOLF_ARMOR);
    }

    public static void init() {
        // 触发类加载，完成注册
    }

    private ModItems() {
    }
}
