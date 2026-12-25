package de.beispiel.invseehotkey.mixin;

import de.beispiel.invseehotkey.Config;
import de.beispiel.invseehotkey.InvseeHotkeyClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void invsee$color(CallbackInfoReturnable<Integer> cir) {
        Config c = Config.INSTANCE;
        if (c.marker && c.style != 1 && (Object) this == InvseeHotkeyClient.target) cir.setReturnValue(c.markerRgb());
    }
}
