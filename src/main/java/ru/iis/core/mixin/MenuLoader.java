package ru.iis.core.mixin;

import java.util.*;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

@LateMixin
public final class MenuLoader implements ILateMixinLoader {
    public String getMixinConfig() { return "mixins.idealindustrialcore.late.json"; }
    public List<String> getMixins(Set<String> mods) {
        return FMLLaunchHandler.side().isClient() && (mods.contains("custommainmenu") || mods.contains("CustomMainMenu"))
            ? Collections.singletonList("SplashMixin") : Collections.emptyList();
    }
}
