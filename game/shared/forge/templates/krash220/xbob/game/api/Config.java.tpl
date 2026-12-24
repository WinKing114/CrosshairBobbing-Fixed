package krash220.xbob.game.api;

import java.io.File;
<% if (mc == 170) { %>
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
<% } %>
import java.util.HashMap;
<% if (mc == 170) { %>
import java.util.function.BiFunction;
import java.util.function.Supplier;
<% } %>

<% if (mc == 162) { %>
import com.mojang.blaze3d.matrix.MatrixStack;
<% } else if (mc in [170, 190, 193]) { %>
import com.mojang.blaze3d.vertex.PoseStack;
<% } %>

<% if (mc >= 170) { %>
import net.minecraft.ChatFormatting;
<% } %>
import net.minecraft.client.Minecraft;
<% if (mc == 162) { %>
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.ExtensionPoint;
<% } else if (mc == 170) { %>
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
<% } else if (mc in [190, 193]) { %>
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
<% } else { %>
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
<% } %>
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
<% if (mc == 170) { %>
import net.minecraftforge.fmlclient.ConfigGuiHandler;
<% } %>

public class Config {

    private static final ConfigStore STORE = new ConfigStore(
            () -> new File(FMLPaths.CONFIGDIR.get().toFile(), "${MOD_ID}.json"));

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

<% if (mc == 170) { %>
    @SuppressWarnings({ "unchecked", "rawtypes" })
<% } %>
    public static void registerGui() {
<% if (mc == 162) { %>
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY, () -> (mc, previous) -> new ConfigScreen(mc, previous));
<% } else if (mc == 170) { %>
        Class clazz = null;
        Supplier obj = null;
        BiFunction<Minecraft, Screen, Screen> func = (mc, previous) -> new ConfigScreen(mc, previous);

        try {
            clazz = Class.forName("net.minecraftforge.client.ConfigGuiHandler\u0024ConfigGuiFactory");

            Constructor constructor = clazz.getConstructor(BiFunction.class);
            Object instance = constructor.newInstance(func);

            obj = () -> instance;
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
            clazz = ConfigGuiHandler.ConfigGuiFactory.class;
            obj = () -> new ConfigGuiHandler.ConfigGuiFactory(func);
        }

        ModLoadingContext.get().registerExtensionPoint(clazz, obj);
<% } else { %>
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((mc, previous) -> new ConfigScreen(mc, previous)));
<% } %>
    }

    private static class ConfigScreen extends Screen {

<% if (mc == 162) { %>
        private static final ITextComponent VALUE_ENABLE = new TranslationTextComponent("${MOD_ID}.config.value.enable").withStyle(TextFormatting.GREEN);
        private static final ITextComponent VALUE_DISABLE = new TranslationTextComponent("${MOD_ID}.config.value.disable").withStyle(TextFormatting.DARK_RED);
<% } else if (mc == 170) { %>
        private static final Component VALUE_ENABLE = new TranslatableComponent("${MOD_ID}.config.value.enable").withStyle(ChatFormatting.GREEN);
        private static final Component VALUE_DISABLE = new TranslatableComponent("${MOD_ID}.config.value.disable").withStyle(ChatFormatting.DARK_RED);
<% } else { %>
        private static final Component VALUE_ENABLE = Component.translatable("${MOD_ID}.config.value.enable").withStyle(ChatFormatting.GREEN);
        private static final Component VALUE_DISABLE = Component.translatable("${MOD_ID}.config.value.disable").withStyle(ChatFormatting.DARK_RED);
<% } %>

<% if (mc == 162) { %>
        public static ITextComponent getValueText(String key) {
<% } else { %>
        public static Component getValueText(String key) {
<% } %>
            boolean bool = check(key);

<% if (mc == 162) { %>
            return new TranslationTextComponent("%s: %s", new TranslationTextComponent("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
<% } else if (mc == 170) { %>
            return new TranslatableComponent("%s: %s", new TranslatableComponent("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
<% } else { %>
            return Component.translatable("%s: %s", Component.translatable("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
<% } %>
        }

        private Minecraft mc;
        private Screen previous;

        public ConfigScreen(Minecraft mc, Screen previous) {
<% if (mc == 162) { %>
            super(new TranslationTextComponent("${MOD_ID}.config.title"));
<% } else if (mc == 170) { %>
            super(new TranslatableComponent("${MOD_ID}.config.title"));
<% } else { %>
            super(Component.translatable("${MOD_ID}.config.title"));
<% } %>

            this.mc = mc;
            this.previous = previous;
        }

        @Override
        public void onClose() {
            save();

            this.mc.setScreen(this.previous);
        }

        @Override
        protected void init() {
            int i = this.height / 6 - 12;

            for (String key : STORE.booleanKeys()) {
<% if (mc == 162) { %>
                this.addButton(new Button(this.width / 2 - 150, i, 300, 20, getValueText(key), btn -> {
<% } else if (mc in [170, 190]) { %>
                this.addRenderableWidget(new Button(this.width / 2 - 150, i, 300, 20, getValueText(key), btn -> {
<% } else { %>
                this.addRenderableWidget(Button.builder(getValueText(key), btn -> {
<% } %>
                    set(key, !check(key));

                    btn.setMessage(getValueText(key));
<% if (mc <= 190) { %>
                }));
<% } else { %>
                }).pos(this.width / 2 - 150, i).size(300, 20).build());
<% } %>

                i += 24;
            }

<% if (mc == 162) { %>
            this.addButton(new Button(this.width / 2 - 100, this.height - 27, 200, 20, DialogTexts.GUI_DONE, btn -> this.onClose()));
<% } else if (mc in [170, 190]) { %>
            this.addRenderableWidget(new Button(this.width / 2 - 100, this.height - 27, 200, 20, CommonComponents.GUI_DONE, btn -> this.onClose()));
<% } else { %>
            this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose()).pos(this.width / 2 - 100, this.height - 27).size(200, 20).build());
<% } %>
        }

        @Override
<% if (mc == 162) { %>
        public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(matrix);
            drawCenteredString(matrix, this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(matrix, mouseX, mouseY, partialTicks);
<% } else if (mc in [170, 190, 193]) { %>
        public void render(PoseStack matrix, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(matrix);
            drawCenteredString(matrix, this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(matrix, mouseX, mouseY, partialTicks);
<% } else if (mc == 200) { %>
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics);
            graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTicks);
<% } else { %>
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics, mouseX, mouseY, partialTicks);
            graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTicks);
<% } %>
        }
    }
}
