package krash220.xbob;

import krash220.xbob.game.api.Loader;
import krash220.xbob.game.api.Logger;
import krash220.xbob.game.api.Player;
import krash220.xbob.game.api.bus.GuiBus;
import krash220.xbob.game.api.bus.PlayerBus;

public class MainMod {

    private final CrosshairAnimationState animationState = new CrosshairAnimationState();
    private final CrosshairTransformPipeline pipeline = new CrosshairTransformPipeline(this.animationState);

    public MainMod() {
        Logger.info("Hello, ${MOD_NAME}!");
        Logger.info("Platform: {}, Minecraft: {}, isClient: {}", Loader.getPlatform(), Loader.getVersion(), Loader.isClient());

        GuiBus.registerRenderCrosshair(this.pipeline::preRenderCrosshair, this.pipeline::postRenderCrosshair);
        PlayerBus.registerAttack(this::onAttack);
        CrosshairConfig.init();
    }

    private void onAttack(float damage, boolean directHit, boolean critical) {
        // Only a positive ordinary direct hit can consume the local hand swing.
        boolean quickHit = directHit && !critical && damage > 0.01f;
        long nowNanos = System.nanoTime();
        this.animationState.recordAttack(damage, critical,
            quickHit ? Player.swingId(false) : 0L,
            quickHit ? Player.swingId(true) : 0L,
            nowNanos);
    }
}
