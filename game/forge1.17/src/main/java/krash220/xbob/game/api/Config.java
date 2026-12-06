package krash220.xbob.game.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fmlclient.ConfigGuiHandler;

public class Config {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Boolean> DEFAULT = new LinkedHashMap<>();
    private static final Map<String, Boolean> CONFIG = new LinkedHashMap<>();
    private static final Map<String, Float> FLOAT_DEFAULT = new LinkedHashMap<>();
    private static final Map<String, Float> FLOAT_MIN = new LinkedHashMap<>();
    private static final Map<String, Float> FLOAT_MAX = new LinkedHashMap<>();
    private static final Map<String, Float> FLOAT_CONFIG = new LinkedHashMap<>();

    public static void load() {
        File config = new File(FMLPaths.CONFIGDIR.get().toFile(), "${MOD_ID}.json");

        if (!config.exists()) {
            save();
            return;
        }

        boolean needsSave = false;

        try (FileInputStream fis = new FileInputStream(config)) {
            Object parsed = GSON.fromJson(new InputStreamReader(fis, StandardCharsets.UTF_8), Object.class);

            if (parsed instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) parsed;
                int loadedKeys = 0;

                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Object key = entry.getKey();
                    Object value = entry.getValue();

                    if (!(key instanceof String)) {
                        continue;
                    }

                    String k = (String) key;
                    if (value instanceof Boolean && DEFAULT.containsKey(k)) {
                        CONFIG.put(k, (Boolean) value);
                        loadedKeys++;
                    } else if (value instanceof Number && FLOAT_DEFAULT.containsKey(k)) {
                        float raw = ((Number) value).floatValue();
                        if (!Float.isNaN(raw) && !Float.isInfinite(raw)) {
                            float clamped = clampFloat(k, raw);
                            FLOAT_CONFIG.put(k, clamped);
                            if (Math.abs(clamped - raw) > 1.0e-6f) {
                                needsSave = true;
                            }
                            loadedKeys++;
                        } else {
                            needsSave = true;
                        }
                    }
                }

                if (loadedKeys < DEFAULT.size() + FLOAT_DEFAULT.size()) {
                    needsSave = true;
                }
            } else {
                needsSave = true;
            }
        } catch (IOException | RuntimeException e) {
            // 配置损坏或字段类型不匹配：回退默认值并重写，避免启动时崩溃
            CONFIG.clear();
            CONFIG.putAll(DEFAULT);
            FLOAT_CONFIG.clear();
            FLOAT_CONFIG.putAll(FLOAT_DEFAULT);
            save();
            return;
        }

        if (needsSave) {
            save();
        }
    }

    public static void save() {
        Map<String, Object> combined = new LinkedHashMap<>();
        for (Map.Entry<String, Boolean> entry : DEFAULT.entrySet()) {
            Boolean val = CONFIG.get(entry.getKey());
            combined.put(entry.getKey(), val != null ? val : entry.getValue());
        }
        for (Map.Entry<String, Float> entry : FLOAT_DEFAULT.entrySet()) {
            Float val = FLOAT_CONFIG.get(entry.getKey());
            combined.put(entry.getKey(), val != null ? val : entry.getValue());
        }

        String cfg = GSON.toJson(combined);

        try (FileOutputStream fis = new FileOutputStream(new File(FMLPaths.CONFIGDIR.get().toFile(), "${MOD_ID}.json"))) {
            fis.write(cfg.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {}
    }

    public static void define(String key, Boolean defaultValue) {
        DEFAULT.put(key, defaultValue);
        CONFIG.put(key, defaultValue);
    }

    public static void set(String key, Boolean value) {
        CONFIG.put(key, value);
    }

    public static boolean check(String key) {
        Boolean val = CONFIG.get(key);

        if (val != null) {
            return val.booleanValue();
        }

        Boolean def = DEFAULT.get(key);

        return def != null && def.booleanValue();
    }

    public static void defineFloat(String key, float defaultValue, float minValue, float maxValue) {
        float lo = Math.min(minValue, maxValue);
        float hi = Math.max(minValue, maxValue);
        float clamped = Math.max(lo, Math.min(hi, defaultValue));
        FLOAT_MIN.put(key, lo);
        FLOAT_MAX.put(key, hi);
        FLOAT_DEFAULT.put(key, clamped);
        FLOAT_CONFIG.put(key, clamped);
    }

    public static void setFloat(String key, float value) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return;
        }
        FLOAT_CONFIG.put(key, clampFloat(key, value));
    }

    public static float getFloat(String key) {
        Float val = FLOAT_CONFIG.get(key);

        if (val != null) {
            return val.floatValue();
        }

        Float def = FLOAT_DEFAULT.get(key);

        return def != null ? def.floatValue() : 0.0f;
    }

    private static float clampFloat(String key, float value) {
        Float lo = FLOAT_MIN.get(key);
        Float hi = FLOAT_MAX.get(key);
        float result = value;
        if (lo != null && result < lo.floatValue()) {
            result = lo.floatValue();
        }
        if (hi != null && result > hi.floatValue()) {
            result = hi.floatValue();
        }
        return result;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void registerGui() {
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
    }

    private static class ConfigScreen extends Screen {

        private static final Component VALUE_ENABLE = new TranslatableComponent("${MOD_ID}.config.value.enable").withStyle(ChatFormatting.GREEN);
        private static final Component VALUE_DISABLE = new TranslatableComponent("${MOD_ID}.config.value.disable").withStyle(ChatFormatting.DARK_RED);

        public static Component getValueText(String key) {
            boolean bool = check(key);

            return new TranslatableComponent("%s: %s", new TranslatableComponent("${MOD_ID}.config." + key), bool ? VALUE_ENABLE : VALUE_DISABLE);
        }

        private Minecraft mc;
        private Screen previous;

        public ConfigScreen(Minecraft mc, Screen previous) {
            super(new TranslatableComponent("${MOD_ID}.config.title"));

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

            for (String key : DEFAULT.keySet()) {
                this.addRenderableWidget(new Button(this.width / 2 - 150, i, 300, 20, getValueText(key), btn -> {
                    set(key, !check(key));

                    btn.setMessage(getValueText(key));
                }));

                i += 24;
            }

            this.addRenderableWidget(new Button(this.width / 2 - 100, this.height - 27, 200, 20, CommonComponents.GUI_DONE, btn -> this.onClose()));
        }

        @Override
        public void render(PoseStack matrix, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(matrix);
            drawCenteredString(matrix, this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            super.render(matrix, mouseX, mouseY, partialTicks);
        }
    }
}
