package fun.cookieworld.concertdisplay.registry;

import fun.cookieworld.concertdisplay.ConcertDisplay;
import fun.cookieworld.concertdisplay.block.DisplayBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ConcertDisplay.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ConcertDisplay.MODID);
    public static final RegistryObject<Block> LED_DISPLAY = BLOCKS.register("led_display", () -> new DisplayBlock(Block.Properties.create(Material.IRON).hardnessAndResistance(3.0F).setLightLevel(s -> 5)));
    public static final RegistryObject<Item> LED_DISPLAY_ITEM = ITEMS.register("led_display", () -> new BlockItem(LED_DISPLAY.get(), new Item.Properties().group(net.minecraft.item.ItemGroup.DECORATIONS)));
}
