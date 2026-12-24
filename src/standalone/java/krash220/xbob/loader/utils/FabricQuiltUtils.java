package krash220.xbob.loader.utils;

import java.io.File;
import krash220.xbob.MainMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/** Standalone cores are on the classpath already. Only the public Loader API is needed. */
public final class FabricQuiltUtils implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new MainMod();
    }

    public static String getPlatform() {
        return FabricLoader.getInstance().isModLoaded("quilt_loader") ? "Quilt" : "Fabric";
    }

    public static String getVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata()
                .getVersion().getFriendlyString();
    }

    public static EnvType getEnvironmentType() {
        return FabricLoader.getInstance().getEnvironmentType();
    }

    public static File getConfigDir() {
        return FabricLoader.getInstance().getConfigDir().toFile();
    }
}
