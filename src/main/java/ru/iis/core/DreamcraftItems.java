package ru.iis.core;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.oredict.OreDictionary;

import java.lang.reflect.Method;

/** Match NHItemList names without advertising the entire dreamcraft mod to integrations. */
final class DreamcraftItems {
    private static final String DOMAIN = "dreamcraft";

    private DreamcraftItems() {}

    static void register() {
        if (Loader.isModLoaded(DOMAIN)) return;
        Item dust = registerItem("MarsStoneDust");
        for (String ore : new String[]{"dustMarsStone", "dustMars", "dustSpace"}) {
            OreDictionary.registerOre(ore, dust);
        }
    }

    private static Item registerItem(String name) {
        String id = DOMAIN + ":" + name;
        if (GameRegistry.findItem(DOMAIN, name) != null) {
            throw new IllegalStateException("Item already registered: " + id);
        }
        Item item = new Item().setUnlocalizedName(name)
            .setTextureName(DOMAIN + ":item" + name)
            .setCreativeTab(CreativeTabs.tabMaterials);
        try {
            // Forge 1.7.10's public registerItem overload ignores the owner argument.
            // Use the same FML allocator with a qualified key and automatic numeric ID.
            Method main = GameData.class.getDeclaredMethod("getMain");
            Method register = GameData.class.getDeclaredMethod("registerItem", Item.class, String.class, int.class);
            main.setAccessible(true);
            register.setAccessible(true);
            register.invoke(main.invoke(null), item, id, -1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot register " + id + " with Forge 1.7.10", e);
        }
        if (GameRegistry.findItem(DOMAIN, name) != item) {
            throw new IllegalStateException("Missing item mapping for " + id);
        }
        return item;
    }
}
