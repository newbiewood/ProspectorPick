package rfg.prospectorpick;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rfg.prospectorpick.item.ItemGeoPickaxe;

@Mod(modid = "prospectorpick", name = "Prospector Pick", version = Tags.VERSION)
public class ProspectorPick {

    public static final Logger LOGGER = LogManager.getLogger("prospectorpick");

    public static Item geoPickaxe;

    /**
     * 原理: 预初始化阶段 (preInit) 是模组注册方块和物品的最佳时机。
     * 在此阶段初始化我们的地质镐并将其注册到游戏注册表 (GameRegistry)。
     */
    @Mod.EventHandler
    @SuppressWarnings("unused")
    public void preInit(FMLPreInitializationEvent event) {
        geoPickaxe = new ItemGeoPickaxe();
        GameRegistry.registerItem(geoPickaxe, "geoPickaxe");
    }

    @Mod.EventHandler
    @SuppressWarnings("unused")
    public void init(FMLInitializationEvent ev) {
        LOGGER.info("Hello, Prospector Pick mod!");
        
        // 注册地质探测镐的合成表，对应玩家要求的镐子形配方（顶部3个铁锭，第二行左侧1个铁锭、中间1个木棍，第三行中间1个木棍）
        GameRegistry.addRecipe(new ItemStack(geoPickaxe), 
            "III",
            "IS ",
            " S ",
            'I', Items.iron_ingot,
            'S', Items.stick
        );
    }
}
