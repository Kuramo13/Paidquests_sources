package fr.kuramo.paidquests;

/** No restriction on Overworld or modded dimensions. Thresholds never depend on FTB teams. */
public final class DimensionPolicy {
    private DimensionPolicy() {}
    public static final int NETHER_AT = 40;
    public static final int END_AT = 60;
    public static int required(String dimensionId) {
        return switch (dimensionId) {
            case "minecraft:the_nether" -> NETHER_AT;
            case "minecraft:the_end" -> END_AT;
            default -> 0;
        };
    }
    public static boolean bypass(boolean operator, boolean creative) {
        return operator && creative;
    }
    public static boolean allowed(String dimensionId, int completed, boolean adminBypass) {
        int requirement = required(dimensionId);
        return requirement == 0 || adminBypass || completed >= requirement;
    }
}
