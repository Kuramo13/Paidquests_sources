package fr.kuramo.paidquests;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.Properties;

/**
 * Logical day IDs never rewind when the test calendar display is corrected.
 * Old one-offset files map both offsets to their historic value. The logical
 * offset is retained permanently so saved/paid offers remain on the same day.
 */
public record DailyCalendar(long offset,long displayOffset) {
    public static final long MAX_OFFSET=365000;
    public static final DailyCalendar REAL=new DailyCalendar(0,0);
    public DailyCalendar {
        if(offset<0 || offset>MAX_OFFSET || displayOffset<0 || displayOffset>offset)
            throw new IllegalArgumentException("Invalid daily calendar");
    }
    public long day(Instant now) { return DailyState.realDay(now)+offset; }
    public long displayDay(long logicalDay) { return Math.subtractExact(logicalDay,offset-displayOffset); }
    public boolean simulatedDisplay() { return displayOffset!=0; }
    public DailyCalendar nextDay() {
        if(offset>=MAX_OFFSET) throw new IllegalStateException("Test clock offset limit");
        return new DailyCalendar(offset+1,displayOffset+1);
    }
    public DailyCalendar realtime() { return new DailyCalendar(offset,0); }

    public static DailyCalendar load(Path path) throws IOException {
        if(!Files.exists(path)) return REAL;
        var state=new Properties();
        try(var in=Files.newInputStream(path)) { state.load(in); }
        long offset=Long.parseLong(state.getProperty("offset","0"));
        // Versions 0.6.x–0.7.0 only wrote offset.
        long displayOffset=Long.parseLong(state.getProperty("displayOffset",Long.toString(offset)));
        return new DailyCalendar(offset,displayOffset);
    }
    public void save(Path path) throws IOException {
        Path tmp=Files.createTempFile(path.toAbsolutePath().getParent(),"paidquests-clock-",".tmp");
        try {
            Files.writeString(tmp,"offset="+offset+"\ndisplayOffset="+displayOffset+"\n");
            try { Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch(AtomicMoveNotSupportedException ex) { Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
