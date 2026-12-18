package fr.kuramo.paidquests;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/** Compute an all-or-nothing resource removal plan without mutating inventory or input arrays. */
public final class ResourcePlan {
    private ResourcePlan() {}
    public record Shortage(int requirementIndex, int count) {}
    public record Result(int[] take, List<Shortage> missing) {
        public boolean complete() { return missing.isEmpty(); }
    }

    /** Requirements are distinct by item (or the sole variant requirement for a quest). */
    public static Result allocate(int[] available, int[] required, BiPredicate<Integer, Integer> matches) {
        int[] remaining = available.clone();
        var missing = new ArrayList<Shortage>();
        for (int r = 0; r < required.length; r++) {
            int need = required[r];
            for (int slot = 0; slot < remaining.length && need > 0; slot++) {
                if (remaining[slot] <= 0 || !matches.test(r, slot)) continue;
                int take = Math.min(need, remaining[slot]);
                remaining[slot] -= take;
                need -= take;
            }
            if (need > 0) missing.add(new Shortage(r, need));
        }
        int[] take = new int[available.length];
        if (missing.isEmpty()) for (int i = 0; i < take.length; i++) take[i] = available[i] - remaining[i];
        return new Result(take, List.copyOf(missing));
    }
}
