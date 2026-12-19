package ru.iis.core.mixin.mixins;

import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.iis.core.Settings;
import ru.iis.core.client.IconLoader;

@Mixin(Minecraft.class)
public abstract class WindowMixin {
    @Unique private boolean iis$confirm;
    @Unique private boolean iis$confirmed;

    @Inject(method="startGame",at=@At("RETURN"),require=0)
    private void iis$decorate(CallbackInfo ci) {
        Minecraft mc = (Minecraft)(Object)this;
        Settings s = new Settings(mc.mcDataDir.toPath().resolve("config"));
        Properties p = s.load(true);
        iis$confirm = Boolean.parseBoolean(p.getProperty("confirmExit"));
        if (Boolean.parseBoolean(p.getProperty("windowTitle"))) {
            Display.setTitle(("Идеальная Индустриальная Сборка " + s.version(true)).trim());
        }
    }

    // Only substitute pixels in the original call. A second SDL_SetWindowIcon
    // after creation can block the client thread on Windows with lwjgl3ify.
    @ModifyArg(method="startGame",at=@At(value="INVOKE",
        target="Lorg/lwjgl/opengl/Display;setIcon([Ljava/nio/ByteBuffer;)I",remap=false),require=0)
    private java.nio.ByteBuffer[] iis$icon(java.nio.ByteBuffer[] original) {
        Settings s = new Settings(((Minecraft)(Object)this).mcDataDir.toPath().resolve("config"));
        return Boolean.parseBoolean(s.load(true).getProperty("windowIcon")) ? IconLoader.iconOrDefault(original) : original;
    }
    @Inject(method="shutdown",at=@At("HEAD"),cancellable=true,require=0)
    private void iis$quit(CallbackInfo ci) {
        if (!iis$confirm || iis$confirmed) return;
        Minecraft mc = (Minecraft)(Object)this;
        GuiScreen previous = mc.currentScreen;
        ci.cancel();
        if (previous instanceof ru.iis.core.client.ExitScreen) return;
        mc.displayGuiScreen(new ru.iis.core.client.ExitScreen(mc,previous,() -> {
            iis$confirmed = true;
            mc.shutdown();
        }));
    }
}

