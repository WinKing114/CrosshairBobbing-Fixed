package krash220.xbob.game.api.bus;

public class PlayerBus {

    @FunctionalInterface
    public interface AttackHandler {
        void onAttack(float damage, boolean directHit, boolean critical);
    }

    public static void registerAttack(AttackHandler attack) {throw new UnsupportedOperationException();}
}
