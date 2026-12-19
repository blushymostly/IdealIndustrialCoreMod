package ru.iis.core.mixin.mixins;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Pseudo
@Mixin(targets="lumien.custommainmenu.gui.GuiCustom", remap=false)
public abstract class SplashMixin {
    @ModifyConstant(method="func_73863_a(IIF)V",constant=@Constant(floatValue=-20f),require=0,allow=1)
    private float iis$horizontal(float degrees) { return 0f; }
}
