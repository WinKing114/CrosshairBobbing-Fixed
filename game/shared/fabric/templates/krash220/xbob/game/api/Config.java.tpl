package krash220.xbob.game.api;

import java.io.File;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import krash220.xbob.loader.utils.FabricQuiltUtils;
import net.minecraft.client.MinecraftClient;
<% if (mc >= 200) { %>
import net.minecraft.client.gui.DrawContext;
<% } %>
import net.minecraft.client.gui.screen.Screen;
<% if (mc <= 170) { %>
import net.minecraft.client.gui.screen.ScreenTexts;
<% } %>
import net.minecraft.client.gui.widget.ButtonWidget;
<% if (mc <= 170) { %>
import net.minecraft.client.util.math.MatrixStack;
<% } else if (mc in [190, 193]) { %>
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.ScreenTexts;
<% } else { %>
import net.minecraft.screen.ScreenTexts;
<% } %>
import net.minecraft.text.Text;
<% if (mc <= 170) { %>
import net.minecraft.text.TranslatableText;
<% } %>
import net.minecraft.util.Formatting;

public class Config {

    private static final ConfigStore STORE = new ConfigStore(
            () -> new File(FabricQuiltUtils.getConfigDir(), "${MOD_ID}.json"));

    public static void load() {
        STORE.load();
    }

    public static void save() {
        STORE.save();
    }

    public static void define(String key, Boolean defaultValue) {
        STORE.define(key, defaultValue);
    }

    public static void set(String key, Boolean value) {
        STORE.set(key, value);
    }

    public static boolean check(String key) {
        return STORE.check(key);
    }

    public static void defineFloat(String key, float defaultValue, float minValue, float maxValue) {
        STORE.defineFloat(key, defaultValue, minValue, maxValue);
    }

    public static void setFloat(String key, float value) {
        STORE.setFloat(key, value);
    }

    public static float getFloat(String key) {
        return STORE.getFloat(key);
    }

    public static void registerGui() {}

    public static class ModMenu implements ModMenuApi {

        @Override
        public ConfigScreenFactory<?> getModConfigScreenFactory() {
            return previous -> new ConfigScreen(previous);
        }
    }

    private static class ConfigScreen extends Screen {

<% if (mc <= 170) { %>
        private static final Text VALUE_ENABLE = new TranslatableText("${MOD_ID}.config.value.enable").formatted(Formatting.GREEN);
        private static final Text VALUE_DISABLE = new TranslatableText("${MOD_ID}.config.value.disable").formatted(Formatting.DARK_RED);
<% } else { %>
        private static final Text VALUE_ENABLE = Text.translatable("${MOD_ID}.config.value.enable").formatted(Formatting.GREEN);
        private static final Text VALUE_DISABLE = Text.translatable("${MOD_ID}.config.value.disable").formatted(Formatting.DARK_RED);
<% } %>

        public static Text getValueText(String key) {
            boolean bool = check(key);

<% if (mc <= 170) { %>
            return new TranslatableText("%s: %s", new TranslatableText("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
<% } else { %>
            return Text.translatable("%s: %s", Text.translatable("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
<% } %>
        }

        private Screen previous;

        public ConfigScreen(Screen previous) {
<% if (mc <= 170) { %>
            super(new TranslatableText("${MOD_ID}.config.title"));
<% } else { %>
            super(Text.translatable("${MOD_ID}.config.title"));
<% } %>

            this.previous = previous;
        }

        @Override
<% if (mc <= 170) { %>
        public void onClose() {
<% } else { %>
        public void close() {
<% } %>
            save();

<% if (mc == 162) { %>
            MinecraftClient.getInstance().openScreen(this.previous);
<% } else { %>
            MinecraftClient.getInstance().setScreen(this.previous);
<% } %>
        }

        @Override
        protected void init() {
            int i = this.height / 6 - 12;

            for (String key : STORE.booleanKeys()) {
<% if (mc == 162) { %>
                this.addButton(new ButtonWidget(this.width / 2 - 150, i, 300, 20, getValueText(key), btn -> {
<% } else if (mc in [170, 190]) { %>
                this.addDrawableChild(new ButtonWidget(this.width / 2 - 150, i, 300, 20, getValueText(key), btn -> {
<% } else { %>
                this.addDrawableChild(ButtonWidget.builder(getValueText(key), btn -> {
<% } %>
                    set(key, !check(key));

                    btn.setMessage(getValueText(key));
<% if (mc <= 190) { %>
                }));
<% } else { %>
                }).dimensions(this.width / 2 - 150, i, 300, 20).build());
<% } %>

                i += 24;
            }

<% if (mc == 162) { %>
            this.addButton(new ButtonWidget(this.width / 2 - 100, this.height - 27, 200, 20, ScreenTexts.DONE, btn -> this.onClose()));
<% } else if (mc == 170) { %>
            this.addDrawableChild(new ButtonWidget(this.width / 2 - 100, this.height - 27, 200, 20, ScreenTexts.DONE, btn -> this.onClose()));
<% } else if (mc == 190) { %>
            this.addDrawableChild(new ButtonWidget(this.width / 2 - 100, this.height - 27, 200, 20, ScreenTexts.DONE, btn -> this.close()));
<% } else { %>
            this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, btn -> this.close()).dimensions(this.width / 2 - 100, this.height - 27, 200, 20).build());
<% } %>
        }

        @Override
<% if (mc <= 193) { %>
        public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
            this.renderBackground(matrices);
            drawCenteredText(matrices, textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(matrices, mouseX, mouseY, delta);
<% } else if (mc == 200) { %>
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context);
            context.drawCenteredTextWithShadow(textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(context, mouseX, mouseY, delta);
<% } else { %>
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(context, mouseX, mouseY, delta);
<% } %>
        }
    }
}
