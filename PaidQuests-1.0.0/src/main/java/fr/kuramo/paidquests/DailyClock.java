package fr.kuramo.paidquests;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.Properties;
import org.slf4j.LoggerFactory;

/** Test controls are opt-in, per server installation; test calendar is per world and durable. */
final class DailyClock {
    private final Path worldFile;
    final boolean enabled;
    private DailyCalendar calendar=DailyCalendar.REAL;
    private boolean locked;
    DailyClock(MinecraftServer server) {
        worldFile = server.getWorldPath(LevelResource.ROOT).resolve("paidquests-daily-test.properties");
        boolean test = false;
        try {
            Path config = Path.of("config", "paidquests-test.properties");
            Files.createDirectories(config.getParent());
            if (!Files.exists(config)) Files.writeString(config, "# Only on a BACKUP / TEST server. Restart after changing.\nenabled=false\n", StandardOpenOption.CREATE_NEW);
            var p = new Properties();
            try (var in = Files.newInputStream(config)) { p.load(in); }
            test = "true".equalsIgnoreCase(p.getProperty("enabled", "false").strip());
            calendar=DailyCalendar.load(worldFile);
            // Once the administrator explicitly corrects the display date, the
            // nonzero logical offset is safe with test mode disabled: it keeps
            // every saved day key and prevents replay. An uncorrected simulated
            // display still locks daily quests when disabling test mode.
            if (!test && calendar.simulatedDisplay()) locked = true;
        } catch (Exception ex) {
            test = false;
            locked = true;
            LoggerFactory.getLogger("paidquests").error("Daily clock could not be loaded; daily quests locked", ex);
        }
        enabled = test;
    }
    long day() { return calendar.day(Instant.now()); }
    long displayDay(long logicalDay) { return calendar.displayDay(logicalDay); }
    boolean locked() { return locked; }
    long nextDay() throws IOException {
        if (!enabled || locked || calendar.offset() >= DailyCalendar.MAX_OFFSET) throw new IOException("Test clock unavailable");
        var next=calendar.nextDay();
        next.save(worldFile);
        calendar=next;
        return displayDay(day());
    }
    long realtime() throws IOException {
        if (!enabled || locked) throw new IOException("Test clock unavailable");
        // Correct only the display. Do not rewind the actual persisted day key
        // used by accepted/claimed masks, sessions, player data and draws.
        var next=calendar.realtime();
        if(!next.equals(calendar)) {
            next.save(worldFile);
            calendar=next;
        }
        return displayDay(day());
    }
}
