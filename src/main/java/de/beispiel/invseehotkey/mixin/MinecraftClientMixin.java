package de.beispiel.invseehotkey.mixin;

import de.beispiel.invseehotkey.Config;
import de.beispiel.invseehotkey.InvseeHotkeyClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void invsee$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Config c = Config.INSTANCE;
        if (c.marker && c.style != 1 && entity == InvseeHotkeyClient.target) cir.setReturnValue(true);
    }
}
