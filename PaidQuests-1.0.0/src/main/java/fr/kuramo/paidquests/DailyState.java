package fr.kuramo.paidquests;

import java.time.*;
import java.util.SplittableRandom;
import java.util.UUID;

/** Immutable server-side state; accepted/claimed bit masks are independent per difficulty. */
public record DailyState(long day, int tier, int easy, int normal, int hard, int accepted, int claimed) {
    public static final ZoneId ZONE = ZoneId.of("Europe/Paris");
    public DailyState {
        // Old stored IDs 0..89 remain valid for any compatible act. New IDs
        // are checked against the exact difficulty and the frozen act of the day.
        if (tier < 1 || tier > 5 || !DailyCatalog.allowed(tier,0,easy) ||
            !DailyCatalog.allowed(tier,1,normal) || !DailyCatalog.allowed(tier,2,hard)
            || (accepted & ~7) != 0 || (claimed & ~accepted) != 0) throw new IllegalArgumentException("Invalid daily state");
    }
    public static long realDay(Instant now) { return now.atZone(ZONE).toLocalDate().toEpochDay(); }
    public static DailyState draw(UUID player, long day, int completed) {
        int tier=DailyCatalog.tier(completed);
        var random = new SplittableRandom(player.getMostSignificantBits() ^ Long.rotateLeft(player.getLeastSignificantBits(), 31)
            ^ (day * 0x9E3779B97F4A7C15L));
        return new DailyState(day,tier,choose(random,tier,0),choose(random,tier,1),choose(random,tier,2),0,0);
    }
    private static int choose(SplittableRandom random,int tier,int d) {
        var pool=DailyCatalog.pool(tier,d);
        return pool.get(random.nextInt(pool.size())).id();
    }
    public int offer(int difficulty) { return switch(difficulty) { case 0 -> easy; case 1 -> normal; case 2 -> hard; default -> throw new IllegalArgumentException(); }; }
    private static int bit(int d) {
        if(d<0 || d>2) throw new IllegalArgumentException("Invalid daily difficulty");
        return 1<<d;
    }
    public boolean accepted(int d) { return (accepted & bit(d)) != 0; }
    public boolean claimed(int d) { return (claimed & bit(d)) != 0; }
    public boolean active(int d) { return accepted(d) && !claimed(d); }
    public boolean matches(long currentDay, int id) {
        return day == currentDay && DailyCatalog.validId(id) && offer(DailyCatalog.get(id).difficulty()) == id;
    }
    public DailyState accept(int d) {
        if (claimed(d)) throw new IllegalStateException("Already claimed");
        return new DailyState(day, tier, easy, normal, hard, accepted | bit(d), claimed);
    }
    public DailyState claim(int d) {
        if (!active(d)) throw new IllegalStateException("Not active");
        return new DailyState(day, tier, easy, normal, hard, accepted, claimed | bit(d));
    }
}
