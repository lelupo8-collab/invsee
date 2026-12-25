package de.beispiel.invseehotkey;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class InvseeHotkeyClient implements ClientModInitializer {
    public static PlayerEntity target;
    private static KeyBinding openKey, configKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("invseehotkey", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.invseehotkey.open", InputUtil.Type.KEYSYM, 86, category));   // V
        configKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.invseehotkey.config", InputUtil.Type.KEYSYM, 75, category)); // K

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                target = null;
                return;
            }
            target = findTarget(client);
            while (configKey.wasPressed()) client.setScreen(new ConfigScreen());
            while (openKey.wasPressed()) {
                if (target != null) {
                    client.player.networkHandler.sendChatCommand("invsee " + target.getGameProfile().name());
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of("invseehotkey", "hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || client.currentScreen instanceof ConfigScreen) return;
            Config c = Config.INSTANCE;
            if (target != null) {
                drawLabel(context, target.getGameProfile().name());
                if (c.marker && c.style > 0) drawCrosshairMarker(context);
            } else if (c.showNone) {
                drawLabel(context, null);
            }
        });
    }

    static void drawLabel(DrawContext context, String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        Config c = Config.INSTANCE;
        Text key = openKey.getBoundKeyLocalizedText();
        Text text = name == null
                ? Text.literal("[").append(key).append("] Kein Spieler").withColor(Config.rgb(c.noneColor))
                : Text.literal("[").append(key).append("] /invsee ")
                        .append(Text.literal(name).withColor(Config.rgb(c.nameColor)))
                        .withColor(Config.rgb(c.textColor));
        drawCentered(context, text, context.getScaledWindowWidth() * c.posX / 100f,
                context.getScaledWindowHeight() * c.posY / 100f, c.size / 100f, 0xFFFFFFFF);
    }

    static void drawCrosshairMarker(DrawContext context) {
        Config c = Config.INSTANCE;
        drawCentered(context, Text.literal(c.symbol), context.getScaledWindowWidth() / 2f,
                context.getScaledWindowHeight() / 2f - 4, 1.5f, 0xFF000000 | c.markerRgb());
    }

    private static void drawCentered(DrawContext context, Text text, float x, float y, float scale, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x, y);
        context.getMatrices().scale(scale, scale);
        context.drawTextWithShadow(font, text, -font.getWidth(text) / 2, 0, color);
        context.getMatrices().popMatrix();
    }

    private static PlayerEntity findTarget(MinecraftClient client) {
        Vec3d eye = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1.0f);
        PlayerEntity best = null;
        double bestValue = 0.8;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || p.isInvisible() || p.isSpectator()) continue;
            if (client.player.distanceTo(p) > Config.INSTANCE.reach || !client.player.canSee(p)) continue;
            if (client.player.networkHandler.getPlayerListEntry(p.getUuid()) == null) continue;
            double value = p.getEyePos().subtract(eye).normalize().dotProduct(look);
            if (value > bestValue) {
                bestValue = value;
                best = p;
            }
        }
        return best;
    }
}
