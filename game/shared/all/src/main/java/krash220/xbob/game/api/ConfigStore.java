package krash220.xbob.game.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/** Shared config semantics; each core supplies its own config path and GUI. */
final class ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, Boolean> defaults = new LinkedHashMap<>();
    private final Map<String, Boolean> config = new LinkedHashMap<>();
    private final Map<String, Float> floatDefaults = new LinkedHashMap<>();
    private final Map<String, Float> floatMin = new LinkedHashMap<>();
    private final Map<String, Float> floatMax = new LinkedHashMap<>();
    private final Map<String, Float> floatConfig = new LinkedHashMap<>();
    private final Supplier<File> configFile;

    ConfigStore(Supplier<File> configFile) {
        this.configFile = configFile;
    }

    void load() {
        File file = configFile.get();
        if (!file.exists()) {
            save();
            return;
        }

        boolean needsSave = false;
        try (FileInputStream fis = new FileInputStream(file)) {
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
                    if (value instanceof Boolean && defaults.containsKey(k)) {
                        config.put(k, (Boolean) value);
                        loadedKeys++;
                    } else if (value instanceof Number && floatDefaults.containsKey(k)) {
                        float raw = ((Number) value).floatValue();
                        if (!Float.isNaN(raw) && !Float.isInfinite(raw)) {
                            float clamped = clampFloat(k, raw);
                            floatConfig.put(k, clamped);
                            if (Math.abs(clamped - raw) > 1.0e-6f) {
                                needsSave = true;
                            }
                            loadedKeys++;
                        } else {
                            needsSave = true;
                        }
                    }
                }
                if (loadedKeys < defaults.size() + floatDefaults.size()) {
                    needsSave = true;
                }
            } else {
                needsSave = true;
            }
        } catch (IOException | RuntimeException e) {
            // 配置损坏或字段类型不匹配：回退默认值并重写，避免启动时崩溃
            config.clear();
            config.putAll(defaults);
            floatConfig.clear();
            floatConfig.putAll(floatDefaults);
            save();
            return;
        }
        if (needsSave) {
            save();
        }
    }

    void save() {
        Map<String, Object> combined = new LinkedHashMap<>();
        for (Map.Entry<String, Boolean> entry : defaults.entrySet()) {
            Boolean val = config.get(entry.getKey());
            combined.put(entry.getKey(), val != null ? val : entry.getValue());
        }
        for (Map.Entry<String, Float> entry : floatDefaults.entrySet()) {
            Float val = floatConfig.get(entry.getKey());
            combined.put(entry.getKey(), val != null ? val : entry.getValue());
        }
        String cfg = GSON.toJson(combined);
        File target = configFile.get();
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileOutputStream stream = new FileOutputStream(target)) {
            stream.write(cfg.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {}
    }

    Set<String> booleanKeys() {
        return defaults.keySet();
    }

    void define(String key, Boolean defaultValue) {
        defaults.put(key, defaultValue);
        config.put(key, defaultValue);
    }

    void set(String key, Boolean value) {
        config.put(key, value);
    }

    boolean check(String key) {
        Boolean val = config.get(key);
        if (val != null) {
            return val.booleanValue();
        }
        Boolean def = defaults.get(key);
        return def != null && def.booleanValue();
    }

    void defineFloat(String key, float defaultValue, float minValue, float maxValue) {
        float lo = Math.min(minValue, maxValue);
        float hi = Math.max(minValue, maxValue);
        float clamped = Math.max(lo, Math.min(hi, defaultValue));
        floatMin.put(key, lo);
        floatMax.put(key, hi);
        floatDefaults.put(key, clamped);
        floatConfig.put(key, clamped);
    }

    void setFloat(String key, float value) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return;
        }
        floatConfig.put(key, clampFloat(key, value));
    }

    float getFloat(String key) {
        Float val = floatConfig.get(key);
        if (val != null) {
            return val.floatValue();
        }
        Float def = floatDefaults.get(key);
        return def != null ? def.floatValue() : 0.0f;
    }

    private float clampFloat(String key, float value) {
        Float lo = floatMin.get(key);
        Float hi = floatMax.get(key);
        float result = value;
        if (lo != null && result < lo.floatValue()) {
            result = lo.floatValue();
        }
        if (hi != null && result > hi.floatValue()) {
            result = hi.floatValue();
        }
        return result;
    }
}
