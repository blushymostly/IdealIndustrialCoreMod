package ru.iis.core.bootstrap;

import java.util.*;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import java.util.Map;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/** Client-only adapter for BetterLoadingScreen 1.7.19-GTNH and CustomMainMenu (legacy and GTNH). */
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.TransformerExclusions({"ru.iis.core.bootstrap."})
public final class IdealPlugin implements IFMLLoadingPlugin, IEarlyMixinLoader {
    public String[] getASMTransformerClass() { return FMLLaunchHandler.side().isClient() ? new String[]{Layout.class.getName()} : new String[0]; }
    public String getModContainerClass() { return null; }
    public String getSetupClass() { return null; }
    public String getAccessTransformerClass() { return null; }
    public void injectData(Map<String, Object> data) {}

    public String getMixinConfig() { return "mixins.idealindustrialcore.early.json"; }
    public List<String> getMixins(Set<String> coreMods) {
        return FMLLaunchHandler.side().isClient() ? Collections.singletonList("WindowMixin") : Collections.emptyList();
    }

    public static final class Layout implements IClassTransformer, Opcodes {
        private static final String BLS = "alexiil/mods/load/MinecraftDisplayer";
        private static final String RES = "net/minecraft/client/gui/ScaledResolution";
        private static final String ARGS = "Lalexiil/mods/load/json/ImageRender;Ljava/lang/String;D";

        public byte[] transform(String name, String transformed, byte[] bytes) {
            if (bytes == null) return null;

            if (!"alexiil.mods.load.MinecraftDisplayer".equals(transformed)) return bytes;
            ClassNode type = new ClassNode();
            new ClassReader(bytes).accept(type, 0);
            for (MethodNode m : type.methods) {
                if (!m.name.equals("displayProgressInWorkerThread")
                        || !m.desc.equals("(Ljava/lang/String;FLjava/lang/String;F)V")) continue;
                int count = 0;
                for (AbstractInsnNode insn : m.instructions.toArray()) {
                    if (!(insn instanceof MethodInsnNode)) continue;
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (!call.owner.equals(BLS) || !call.name.equals("drawImageRender")
                            || !call.desc.equals("(" + ARGS + ")V")) continue;
                    // Same SRG accessors as BLS's own projection. Never use desktop pixels.
                    for (String getter : new String[]{"func_78326_a", "func_78328_b"}) {
                        m.instructions.insertBefore(call, new VarInsnNode(ALOAD, 0));
                        m.instructions.insertBefore(call, new FieldInsnNode(GETFIELD, BLS, "resolution", "L" + RES + ";"));
                        m.instructions.insertBefore(call, new MethodInsnNode(INVOKEVIRTUAL, RES, getter, "()I", false));
                    }
                    m.instructions.set(call, new MethodInsnNode(INVOKESTATIC, "ru/iis/core/client/Instruments",
                            "draw", "(L" + BLS + ";" + ARGS + "II)V", false));
                    count++;
                }
                if (count != 12) { System.err.println("[IdealIndustrialCore] Unsupported BLS layout: " + count); return bytes; }
                ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                type.accept(writer);
                System.out.println("[IdealIndustrialCore] Cockpit layout enabled");
                return writer.toByteArray();
            }
            return bytes;
        }
    }
}

