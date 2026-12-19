package ru.iis.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;

public final class ExitScreen extends GuiYesNo {
    public ExitScreen(Minecraft mc, GuiScreen previous, Runnable quit) {
        super((yes, id) -> {
            if (yes) quit.run();
            else mc.displayGuiScreen(previous);
        }, "Выйти из игры?", "Идеальная Индустриальная Сборка", "Выйти", "Отмена", 0);
    }
}
