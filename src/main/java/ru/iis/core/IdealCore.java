package ru.iis.core;

import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.*;
import net.minecraftforge.common.util.FakePlayer;
import java.io.File;

@Mod(modid="idealindustrialcore", name="Ideal Industrial Core Mod", version="0.1.3",
    acceptableRemoteVersions="*")
public final class IdealCore {
    static final String REPO = "https://github.com/blushymostly/Ideal-Industrial-Modpack";
    private Settings settings;
    private String greeting;
    private boolean enabled;

    @Mod.EventHandler
    public void init(FMLPreInitializationEvent e) {
        DreamcraftItems.register();
        settings = new Settings(e.getModConfigurationDirectory().toPath());
        FMLCommonHandler.instance().bus().register(this);
    }

    @Mod.EventHandler
    public void remapItems(FMLMissingMappingsEvent event) {
        for (FMLMissingMappingsEvent.MissingMapping mapping : event.get()) {
            if (mapping.type == GameRegistry.Type.ITEM && "idealindustrialcore:MarsStoneDust".equals(mapping.name)) {
                mapping.remap(GameRegistry.findItem("dreamcraft", "MarsStoneDust"));
            }
        }
    }

    @Mod.EventHandler
    public void start(FMLServerStartingEvent e) {
        enabled = Boolean.parseBoolean(settings.load(false).getProperty("welcome"));
        greeting = welcome(settings.version(!e.getServer().isDedicatedServer()));
    }

    static String welcome(String version) {
        return "Добро пожаловать в ИИС" + (version.isEmpty() ? "!" : " · " + version);
    }

    // Adapted from DreamCraft LoginHandler. Plain components work with older IIS clients.
    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!enabled || e.player.worldObj.isRemote || e.player instanceof FakePlayer) return;
        e.player.addChatMessage(new ChatComponentText(greeting)
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
        e.player.addChatMessage(new ChatComponentText("").appendSibling(link("GitHub",""))
            .appendText("  ").appendSibling(link("Релизы","/releases"))
            .appendText("  ").appendSibling(link("Сообщить об ошибке","/issues")));
    }

    private static IChatComponent link(String name, String suffix) {
        String url = REPO + suffix;
        return new ChatComponentText("[" + name + "]").setChatStyle(new ChatStyle()
            .setColor(EnumChatFormatting.AQUA)
            .setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,url))
            .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,new ChatComponentText(url))));
    }
}
