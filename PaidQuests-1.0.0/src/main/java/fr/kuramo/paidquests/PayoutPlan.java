package fr.kuramo.paidquests;

import java.util.Arrays;

/** Exact unbounded coin change; never rounds, and supports custom denominations. */
public final class PayoutPlan {
    private PayoutPlan() {}
    public static int[] exact(int credits, long[] values) {
        if (credits < 0 || credits > 10000) throw new IllegalArgumentException("Invalid reward");
        int[] best = new int[credits + 1], choice = new int[credits + 1];
        Arrays.fill(best, credits + 1);
        Arrays.fill(choice, -1);
        best[0] = 0;
        for (int a = 1; a <= credits; a++) {
            for (int i = 0; i < values.length; i++) {
                long v = values[i];
                if (v <= 0 || v > a) continue;
                if (best[a - (int)v] + 1 < best[a]) {
                    best[a] = best[a - (int)v] + 1;
                    choice[a] = i;
                }
            }
        }
        if (best[credits] > credits) return null;
        int[] result = new int[values.length];
        for (int a = credits; a > 0;) {
            int idx = choice[a];
            result[idx]++;
            a -= (int)values[idx];
        }
        return result;
    }
}
