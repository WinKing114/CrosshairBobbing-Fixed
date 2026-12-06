package krash220.xbob.game.api;

public class Player {

    public static float spinProgress(float partialTicks) {throw new UnsupportedOperationException();}

    public static float sneakProgress(float partialTicks) {throw new UnsupportedOperationException();}

    public static float swingProgress(float partialTicks) {throw new UnsupportedOperationException();}

    /** Local swing stamp (player id and start tick), or 0 when there is no eligible swing. */
    public static long swingId(boolean forAttackInput) {throw new UnsupportedOperationException();}

    public static float usingItemProgress(float partialTicks) {throw new UnsupportedOperationException();}

    public static float getItemShake(float partialTicks) {throw new UnsupportedOperationException();}

    public static ItemType getUsingType() {throw new UnsupportedOperationException();}

    public static float changeItemProgress(float partialTicks) {throw new UnsupportedOperationException();}

    /** Monotonic counter incremented when the player's eligible main-hand slot or item changes. */
    public static long itemSwitchId() {throw new UnsupportedOperationException();}

    public enum ItemType {
        NONE,
        EATING,
        BOW,
        SPEAR,
        CROSSBOW
    }
}
