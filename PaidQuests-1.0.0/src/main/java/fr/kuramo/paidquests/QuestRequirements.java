package fr.kuramo.paidquests;

import java.util.List;
import java.util.stream.Collectors;

/** Exact requirements and variant rules, separate from the individual persistent quest IDs. */
public final class QuestRequirements {
    private QuestRequirements() {}
    public record Need(String itemId, int count, String label) {}
    public static List<Need> forQuest(QuestCatalog.Quest q) {
        var first = new Need(q.itemId(), q.count(), q.label());
        return q.id() == 93 ? List.of(first,
            new Need("minecraft:deepslate_diamond_ore", 1, "minerai de diamant des abîmes")) : List.of(first);
    }
    public static String objective(QuestCatalog.Quest q) {
        return forQuest(q).stream().map(n -> n.count() + " " + n.label()).collect(Collectors.joining(" + "));
    }
    public static boolean acceptsShulker(String itemId) { return "minecraft:shulker_box".equals(itemId); }
    /** Prefer the administrator's exact ID; accept the documented alternate namespace only if absent. */
    public static List<String> candidateIds(Need need) {
        return need.itemId().equals("alexmobs:enderiophage_rocket")
            ? List.of(need.itemId(), "alexsmobs:enderiophage_rocket") : List.of(need.itemId());
    }
    public static boolean needsStory(int completed, int end, boolean seen) {
        return (end == 40 || end == 60 || end == 80 || end == 100) && completed == end && !seen;
    }
}
