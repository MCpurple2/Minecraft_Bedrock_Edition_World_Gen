package net.mcpe.worldgen.fabric.client;

import java.util.function.Consumer;
import net.mcpe.worldgen.fabric.PeBiomeCompatibility;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;

final class PeCompatibilityScreen extends Screen {
    private final Screen parent;
    private final Consumer<PeBiomeCompatibility> save;
    private boolean bop, byg;

    PeCompatibilityScreen(Screen parent, PeBiomeCompatibility options, Consumer<PeBiomeCompatibility> save) {
        super(PeCustomizeScreen.label("mod_compatibility"));
        this.parent = parent;
        this.save = save;
        bop = options.bop();
        byg = options.byg();
    }

    @Override protected void init() {
        int w = Math.min(width - 20, 310);
        int x = (width - w) / 2;
        addDrawableChild(CyclingButtonWidget.onOffBuilder(bop).build(x, 40, w, 20,
            PeCustomizeScreen.label("compat.bop"), (button, value) -> bop = value));
        addDrawableChild(CyclingButtonWidget.onOffBuilder(byg).build(x, 64, w, 20,
            PeCustomizeScreen.label("compat.byg"), (button, value) -> byg = value));
        int half = (w - 8) / 2;
        addDrawableChild(ButtonWidget.builder(PeCustomizeScreen.label("save_settings"), button -> {
            save.accept(new PeBiomeCompatibility(bop, byg));
            close();
        }).dimensions(x, height - 27, half, 20).build());
        addDrawableChild(ButtonWidget.builder(ScreenTexts.CANCEL, button -> close())
            .dimensions(x + w - half, height - 27, half, 20).build());
    }

    @Override public void render(DrawContext context, int x, int y, float delta) {
        super.render(context, x, y, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xffffff);
        int w = Math.min(width - 20, 310);
        context.drawWrappedTextWithShadow(textRenderer, PeCustomizeScreen.label("compat.help"), (width - w) / 2, 92, w, 0xaaaaaa);
    }

    @Override public void close() { client.setScreen(parent); }
}
