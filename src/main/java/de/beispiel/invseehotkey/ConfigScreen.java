package de.beispiel.invseehotkey;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private static final String[] STYLES = {"Umriss", "Fadenkreuz", "Beides"};

    private record Field(String label, TextFieldWidget widget, boolean isColor) {}
    private final List<Field> fields = new ArrayList<>();

    public ConfigScreen() {
        super(Text.literal("Invsee Einstellungen"));
    }

    @Override
    protected void init() {
        fields.clear();
        Config c = Config.INSTANCE;
        int l = width / 2 - 155, r = width / 2 + 5, y = 28;

        slider(l, y, "Reichweite", " Blöcke", 1, 64, c.reach, v -> c.reach = v);
        slider(l, y + 22, "Größe", " %", 50, 300, c.size, v -> c.size = v);
        slider(l, y + 44, "Position X", " %", 0, 100, c.posX, v -> c.posX = v);
        slider(l, y + 66, "Position Y", " %", 0, 97, c.posY, v -> c.posY = v);
        field(l, y + 88, "Anzeige", c.textColor, true, v -> c.textColor = v);
        field(l, y + 110, "Name", c.nameColor, true, v -> c.nameColor = v);
        field(l, y + 132, "Kein Spieler", c.noneColor, true, v -> c.noneColor = v);

        toggle(r, y, () -> "Markierung: " + (c.marker ? "An" : "Aus"), () -> c.marker = !c.marker);
        toggle(r, y + 22, () -> "Art: " + STYLES[Math.floorMod(c.style, 3)], () -> c.style = Math.floorMod(c.style + 1, 3));
        toggle(r, y + 44, () -> "Pulsieren: " + (c.pulse ? "An" : "Aus"), () -> c.pulse = !c.pulse);
        field(r, y + 66, "Farbe", c.markerColor, true, v -> c.markerColor = v);
        field(r, y + 88, "Symbol", c.symbol, false, v -> c.symbol = v);
        toggle(r, y + 110, () -> "\"Kein Spieler\": " + (c.showNone ? "An" : "Aus"), () -> c.showNone = !c.showNone);

        addDrawableChild(ButtonWidget.builder(Text.literal("Zurücksetzen"), b -> {
            Config.INSTANCE = new Config();
            clearAndInit();
        }).dimensions(l, y + 158, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
                .dimensions(r, y + 158, 150, 20).build());
    }

    private void toggle(int x, int y, Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(x, y, 150, 20).build());
    }

    private void field(int x, int y, String label, String value, boolean isColor, Consumer<String> setter) {
        TextFieldWidget w = new TextFieldWidget(textRenderer, x + 70, y, 60, 20, Text.literal(label));
        w.setMaxLength(isColor ? 7 : 8);
        w.setText(value);
        w.setChangedListener(setter);
        addDrawableChild(w);
        fields.add(new Field(label, w, isColor));
    }

    private void slider(int x, int y, String label, String unit, int min, int max, int start, IntConsumer setter) {
        addDrawableChild(new SliderWidget(x, y, 150, 20, Text.empty(), (start - min) / (double) (max - min)) {
            { updateMessage(); }

            private int current() {
                return (int) Math.round(min + value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(label + ": " + current() + unit));
            }

            @Override
            protected void applyValue() {
                setter.accept(current());
            }
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
        for (Field f : fields) {
            int x = f.widget().getX(), y = f.widget().getY();
            context.drawTextWithShadow(textRenderer, Text.literal(f.label()), x - 70, y + 6, 0xFFFFFFFF);
            if (f.isColor()) context.fill(x + 64, y + 2, x + 80, y + 18, 0xFF000000 | Config.rgb(f.widget().getText()));
        }
        // Live-Vorschau
        InvseeHotkeyClient.drawLabel(context, "Spielername");
        if (Config.INSTANCE.marker && Config.INSTANCE.style > 0) InvseeHotkeyClient.drawCrosshairMarker(context);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
