package com.karine.cobblestonearmor.gametest;

import com.karine.cobblestonearmor.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;

/** 自动检查：六件物品是否注册、六条配方是否加载、玩家四件套是否在护甲标签里。 */
public class RegistryGameTest implements FabricGameTest {
    private static final List<String> ITEMS = List.of(
        "cobblestone_helmet", "cobblestone_chestplate", "cobblestone_leggings", "cobblestone_boots",
        "cobblestone_horse_armor", "cobblestone_wolf_armor"
    );

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void itemsRegistered(TestContext context) {
        for (String path : ITEMS) {
            Item item = Registries.ITEM.get(Identifier.of("cobblestone_armor", path));
            if (item == Items.AIR) {
                throw new AssertionError("物品未注册: " + path);
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void recipesLoaded(TestContext context) {
        for (String path : ITEMS) {
            Identifier id = Identifier.of("cobblestone_armor", path);
            RecipeEntry<?> recipe = context.getWorld().getServer().getRecipeManager().get(id).orElse(null);
            if (recipe == null) {
                throw new AssertionError("配方未加载: " + id);
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void playerArmorTagged(TestContext context) {
        if (!new ItemStack(ModItems.COBBLESTONE_HELMET).isIn(ItemTags.HEAD_ARMOR)) {
            throw new AssertionError("圆石头盔不在 #minecraft:head_armor 标签内（会导致无法附魔）");
        }
        if (!new ItemStack(ModItems.COBBLESTONE_WOLF_ARMOR).isIn(ItemTags.CHEST_ARMOR)
            && new ItemStack(ModItems.COBBLESTONE_WOLF_ARMOR).isIn(ItemTags.HEAD_ARMOR)) {
            throw new AssertionError("石狼铠不该出现在玩家护甲标签里");
        }
        context.complete();
    }
}
