package rfg.prospectorpick.item;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 地质探测镐 (Geological Pickaxe)
 * 职责 (SRP): 仅负责处理玩家的右键探测逻辑，获取坐标下方的矿物词典中属于 "stone" 类的方块，并反馈给玩家。
 */
public class ItemGeoPickaxe extends Item {

    public ItemGeoPickaxe() {
        this.setUnlocalizedName("geoPickaxe");
        this.setTextureName("prospectorpick:prospector_pick");
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setMaxStackSize(1);
        this.setMaxDamage(512); // 设置最大耐久为 512
    }

    /**
     * 原理: 覆写 onItemUse 方法。当玩家手持此物品右键方块时被调用。
     * 为了保证数据一致性且防止客户端作弊，所有探测逻辑仅在服务端 (!world.isRemote) 执行。
     */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true; // 客户端直接返回，不处理逻辑
        }

        try {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + StatCollector.translateToLocalFormatted("chat.prospectorpick.start", x, z)));

            // 记录已发现的岩石类型及其最高/最低深度
            // 使用 LinkedHashMap 保证顺序为从上到下的扫描顺序
            LinkedHashMap<String, int[]> stoneRanges = new LinkedHashMap<String, int[]>();

            for (int currY = y; currY >= 0; currY--) {
                Block block = world.getBlock(x, currY, z);
                int meta = world.getBlockMetadata(x, currY, z);
                Item itemFromBlock = Item.getItemFromBlock(block);
                
                if (itemFromBlock == null || block.isAir(world, x, currY, z)) {
                    continue; // 忽略空气和无法转化为物品的方块
                }

                ItemStack blockStack = new ItemStack(itemFromBlock, 1, meta);
                int[] oreIDs = OreDictionary.getOreIDs(blockStack);
                boolean isAnyStone = false;
                
                for (int id : oreIDs) {
                    String oreName = OreDictionary.getOreName(id);
                    // 仅检测矿词包含 "stoneAnyStone" 的方块，这能精准匹配 GT6 的地质岩石
                    if ("stoneAnyStone".equals(oreName)) {
                        isAnyStone = true;
                        break;
                    }
                }

                if (isAnyStone) {
                    // 获取方块在游戏中的实际本地化名称（例如 "Basalt"、"Red Granite" 等）
                    String displayName = blockStack.getDisplayName();
                    if (!stoneRanges.containsKey(displayName)) {
                        // 数组 [0] 存最高Y, [1] 存最低Y
                        stoneRanges.put(displayName, new int[]{currY, currY});
                    } else {
                        // 更新最低Y
                        stoneRanges.get(displayName)[1] = currY;
                    }
                }
            }

            // 反馈给玩家
            if (stoneRanges.isEmpty()) {
                player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + StatCollector.translateToLocal("chat.prospectorpick.empty")));
            } else {
                for (Map.Entry<String, int[]> entry : stoneRanges.entrySet()) {
                    String stoneName = entry.getKey();
                    int maxY = entry.getValue()[0];
                    int minY = entry.getValue()[1];
                    String message = EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted("chat.prospectorpick.entry", stoneName, minY, maxY);
                    player.addChatMessage(new ChatComponentText(message));
                }
            }
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + StatCollector.translateToLocal("chat.prospectorpick.end")));
            
            // 每次使用消耗 1 点耐久，并处理在耐久耗尽时的工具损毁与声音播放
            stack.damageItem(1, player);
            
        } catch (Exception e) {
            // 异常处理：避免单个异常导致服务端崩溃
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_RED + StatCollector.translateToLocal("chat.prospectorpick.error")));
            e.printStackTrace();
        }

        return true;
    }
}
