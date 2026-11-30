package com.karine.cobblestonearmor;

import com.karine.cobblestonearmor.registry.ModArmorMaterials;
import com.karine.cobblestonearmor.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import java.util.function.IntSupplier;
import net.minecraft.item.ItemGroups;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 圆石铠：以圆石为材料的一套护甲。
 *
 * <p>四件均用圆石合成、以圆石修理。穿戴时按件数降低移动速度；穿齐四件可额外获得
 * 护甲韧性与击退抗性，效果由 {@link CobblestoneArmorEffects} 维护。
 */
public class CobblestoneArmorMod implements ModInitializer {
    public static final String MOD_ID = "cobblestone_armor";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /**
     * 提示框用的「当前穿戴件数」取值器。服务端保持 -1（不显示进度行），
     * 由客户端入口 {@code CobblestoneArmorClient} 替换为真实读取逻辑。
     */
    public static IntSupplier wornPiecesSupplier = () -> -1;

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static int wornPieces() {
        return wornPiecesSupplier.getAsInt();
    }

    @Override
    public void onInitialize() {
        ModArmorMaterials.init();
        ModItems.init();
        CobblestoneArmorEffects.init();

        // 护甲在原版里属于「战斗」物品栏
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(ModItems::addToCombatTab);

        LOGGER.info("圆石铠已加载：{} 件护甲。", ModItems.all().size());
    }
}
