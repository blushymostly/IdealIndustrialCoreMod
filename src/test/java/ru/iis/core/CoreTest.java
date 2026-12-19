package ru.iis.core;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.*;
import ru.iis.core.bootstrap.IdealPlugin;

class CoreTest implements Opcodes {
    @TempDir Path config;

    @Test void serverHasIndependentSettings() throws Exception {
        Settings s = new Settings(config);
        assertEquals("true",s.load(false).getProperty("welcome"));
        Path dir = config.resolve("idealindustrialcore");
        assertFalse(Files.exists(dir.resolve("client.cfg")));
        Files.write(dir.resolve("server.cfg"), "welcome=false".getBytes("UTF-8"));
        assertEquals("false",s.load(false).getProperty("welcome"));
        Properties p=s.load(true);
        assertEquals("false",p.getProperty("confirmExit"));
        assertEquals("true",p.getProperty("windowTitle"));
        assertEquals("true",p.getProperty("windowIcon"));
        assertNull(p.getProperty("welcome"));
    }

    @Test void versionsAndWelcome() throws Exception {
        Settings s = new Settings(config);
        assertEquals("Добро пожаловать в ИИС!",IdealCore.welcome(s.version(false)));
        Files.createDirectories(config.resolve("txloader/load/iis"));
        Files.write(config.resolve("txloader/load/iis/version.txt"), "1.19.13".getBytes("UTF-8"));
        assertEquals("",s.version(false));
        assertEquals("1.19.13",s.version(true));
        Files.createDirectories(config.resolve("idealindustrialcore"));
        Files.write(config.resolve("idealindustrialcore/version.txt"), "1.20-rc.2".getBytes("UTF-8"));
        assertEquals("Добро пожаловать в ИИС · 1.20-rc.2",IdealCore.welcome(s.version(false)));
        assertEquals(s.version(false),s.version(true));
    }

    @Test void transformerLeavesUnknownLayoutsUntouched() {
        IdealPlugin.Layout t=new IdealPlugin.Layout();
        String name="alexiil.mods.load.MinecraftDisplayer";
        ClassWriter writer=new ClassWriter(0);
        writer.visit(V1_8,ACC_PUBLIC,name.replace('.','/'),null,"java/lang/Object",null);
        MethodVisitor m=writer.visitMethod(ACC_PUBLIC,"displayProgressInWorkerThread",
            "(Ljava/lang/String;FLjava/lang/String;F)V",null,null);
        m.visitCode();
        m.visitInsn(RETURN);
        m.visitMaxs(0,5);
        m.visitEnd();
        writer.visitEnd();
        byte[] unknown=writer.toByteArray();
        assertSame(unknown,t.transform(name,name,unknown));
        assertSame(unknown,t.transform("Other","Other",unknown));
        assertNull(t.transform(name,name,null));
    }

    @Test void pinnedLoaderMatchesAndIsOnlyPatchedOnce() throws Exception {
        String name="alexiil.mods.load.MinecraftDisplayer";
        IdealPlugin.Layout t=new IdealPlugin.Layout();
        org.objectweb.asm.ClassReader reader=new ClassReader(name);
        ClassWriter writer=new ClassWriter(0);
        reader.accept(writer,0);
        byte[] input=writer.toByteArray();
        byte[] patched=t.transform(name,name,input);
        assertNotSame(input,patched);
        assertSame(patched,t.transform(name,name,patched));
    }
}
