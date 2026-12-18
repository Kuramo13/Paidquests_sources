package fr.kuramo.paidquests;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;

public final class DailyChecks {
    private static void require(boolean condition,String message) { if(!condition) throw new AssertionError(message); }
    private static void reject(Runnable op) {
        try { op.run(); } catch(IllegalStateException|IllegalArgumentException ex) { return; }
        throw new AssertionError("Invalid daily transition allowed");
    }
    private static void checkOffer(DailyCatalog.Region region,int d,String item,int count,DailyCatalog.Rule rule) {
        long matches=DailyCatalog.OFFERS.stream().filter(q->q.region()==region && q.difficulty()==d &&
            q.item().equals(item) && q.count()==count && q.rule()==rule).count();
        require(matches==1,"Expected offer "+region+" "+d+" "+item+" "+count+" "+rule);
    }
    public static void main(String[] args) throws Exception {
        require(DailyCatalog.OFFERS.size()==225,"225 offers");
        var regions=DailyCatalog.Region.values();
        int[][] expectedCounts={{30,30,30},{30,30,30},{14,16,15}};
        int id=0;
        var endItems=Set.of("end_stone","end_stone_bricks","end_stone_brick_stairs","end_stone_brick_slab","end_stone_brick_wall",
            "chorus_fruit","popped_chorus_fruit","chorus_flower","purpur_block","purpur_pillar","purpur_slab",
            "purpur_stairs","end_rod","shulker_shell","shulker_box","dragon_breath");
        for(int r=0;r<regions.length;r++) for(int d=0;d<3;d++) {
            var distinct=new HashSet<String>();
            for(int j=0;j<expectedCounts[r][d];j++) {
                var q=DailyCatalog.get(id);
                require(q.id()==id++ && q.region()==regions[r] && q.difficulty()==d && q.count()>0 && q.label()!=null &&
                    distinct.add(q.item()),"Catalog "+q);
                if(r==2) require(endItems.contains(q.item()),"End exclusive ingredient "+q.item());
            }
            require(distinct.size()==expectedCounts[r][d],"Correct group size");
        }
        // Digest of original v0.6.1 QUOTIDIENNES.csv tuples (id|difficulty|item|count).
        // Even swapping two identical-looking old objectives would break saved IDs.
        var old=new StringBuilder();
        for(int i=0;i<90;i++) {
            var q=DailyCatalog.get(i);
            old.append(q.id()).append('|').append(q.difficulty()).append('|').append(q.item()).append('|').append(q.count()).append('\n');
        }
        var hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(old.toString().getBytes(StandardCharsets.UTF_8)));
        require(hash.equals("b3fd95fa8346d7955e7598748532444be2a786efa35387d699228871f21fd3e8"),"Legacy IDs unchanged");
        var hard=DailyCatalog.OFFERS.subList(60,90);
        for(var expected:Map.of("diamond",16,"gold_block",3,"sculk",32,"enchanted_book",3).entrySet())
            require(hard.stream().anyMatch(q->q.item().equals(expected.getKey()) && q.count()==expected.getValue()),"Hard "+expected);
        require(hard.stream().noneMatch(q->q.item().equals("obsidian")),"No Overworld hard obsidian");
        checkOffer(DailyCatalog.Region.NETHER,2,"ancient_debris",1,DailyCatalog.Rule.ITEM);
        checkOffer(DailyCatalog.Region.NETHER,2,"netherite_scrap",1,DailyCatalog.Rule.ITEM);
        checkOffer(DailyCatalog.Region.NETHER,2,"smooth_quartz",64,DailyCatalog.Rule.ITEM);
        checkOffer(DailyCatalog.Region.NETHER,2,"potion",8,DailyCatalog.Rule.FIRE_RESISTANCE_3_MIN);
        require(DailyCatalog.OFFERS.stream().noneMatch(q->q.item().equals("netherite_ingot")),"No Netherite ingot");
        checkOffer(DailyCatalog.Region.END,1,"shulker_box",1,DailyCatalog.Rule.EMPTY_SHULKER);
        checkOffer(DailyCatalog.Region.END,2,"shulker_box",3,DailyCatalog.Rule.EMPTY_SHULKER);
        checkOffer(DailyCatalog.Region.END,1,"dragon_breath",4,DailyCatalog.Rule.ITEM);
        checkOffer(DailyCatalog.Region.END,2,"dragon_breath",16,DailyCatalog.Rule.ITEM);
        require(!DailyCatalog.validId(-1) && !DailyCatalog.validId(225),"ID range");
        int[][] counts={{30,30,30},{30,30,30},{60,60,60},{74,76,75},{74,76,75}};
        int[] combinationsExpected={27000,27000,216000,421800,421800};
        for(int tier=1;tier<=5;tier++) {
            int sum=0, product=1;
            for(int d=0;d<3;d++) {
                int reward=DailyCatalog.reward(tier,d);
                sum+=reward;
                long[] values={1000,100,20,10,5,2,1};
                int[] coins=PayoutPlan.exact(reward,values); long value=0;
                for(int i=0;i<values.length;i++) value+=values[i]*coins[i];
                require(value==reward,"Exact coin payment");
                var pool=DailyCatalog.pool(tier,d);
                require(pool.size()==counts[tier-1][d],"Pool size "+tier+"/"+d);
                product*=pool.size();
                for(var q:pool) {
                    require(q.difficulty()==d && q.region().requiredCompleted()<=(tier-1)*20 &&
                        DailyCatalog.allowed(tier,d,q.id()),"Locked dimension in pool");
                }
            }
            require(sum==100+(tier-1)*30,"Daily tier total");
            require(product==combinationsExpected[tier-1],"Combinations "+tier);
        }
        for(int n=0;n<=100;n++) require(DailyCatalog.tier(n)==Math.min(5,n/20+1),"Act "+n);
        var player=UUID.fromString("12345678-4321-1234-9876-123456789abc");
        long day=LocalDate.of(2026,12,18).toEpochDay();
        var s=DailyState.draw(player,day,19);
        require(s.equals(DailyState.draw(player,day,19)),"Deterministic offer");
        require(s.tier()==1 && s.accepted()==0 && s.claimed()==0,"Initial state");
        require(!s.matches(day+1,s.easy()),"Expired day");
        require(!s.matches(day,(s.easy()+1)%30),"Unassigned offer");
        reject(()->s.claim(0)); reject(()->s.accept(32));
        var accepted=s.accept(0).accept(2);
        require(accepted.active(0)&&accepted.active(2)&&!accepted.active(1),"Independent accept");
        var paid=accepted.claim(0);
        require(paid.claimed(0)&&!paid.active(0)&&paid.active(2),"Individual claim");
        reject(()->paid.claim(0)); reject(()->paid.accept(0)); reject(()->paid.claim(1));
        var next=DailyState.draw(player,day+1,20);
        require(next.tier()==2 && next.accepted()==0 && next.claimed()==0,"Next day clear and tier refresh");
        require(!paid.matches(day+1,paid.easy()),"Old accepted day blocked");
        // Preserve previously saved higher-act Overworld-only selections and masks.
        var legacy=new DailyState(day,5,0,30,60,7,3);
        require(legacy.claimed(0)&&legacy.claimed(1)&&legacy.active(2)&&legacy.matches(day,60),"Legacy save retained");
        // Explicit new IDs, including beyond the old packet/catalog limit; matching
        // uses the offer's difficulty, not the old arithmetic ID/30.
        var newDay=new DailyState(day,4,180,194,224,0,0);
        require(newDay.matches(day,180)&&newDay.matches(day,194)&&newDay.matches(day,224),"New IDs matched");
        require(!newDay.matches(day,225)&&!newDay.matches(day,90)&&!newDay.matches(day+1,224),"Unassigned/expired IDs");
        require(newDay.accept(2).claim(2).claimed(2),"End claim");
        reject(()->new DailyState(day,2,90,30,60,0,0));
        reject(()->new DailyState(day,3,180,120,150,0,0));
        reject(()->new DailyState(day,4,194,120,150,0,0));
        reject(()->new DailyState(day,4,0,30,225,0,0));
        reject(()->new DailyState(day,4,0,30,60,0,1));
        // At every boundary all and only unlocked offers can be sampled. Verify
        // every ID in each pool appears across 4,000 deterministic player draws.
        for(int completed:new int[]{0,19,20,39,40,59,60,79,80,100}) {
            int tier=DailyCatalog.tier(completed);
            var seen=List.of(new HashSet<Integer>(),new HashSet<Integer>(),new HashSet<Integer>());
            for(int p=0;p<4000;p++) {
                var uuid=new UUID(p,p*331L);
                var daily=DailyState.draw(uuid,day,completed);
                for(int d=0;d<3;d++) {
                    int offer=daily.offer(d);
                    require(DailyCatalog.allowed(tier,d,offer),"Invalid draw "+daily);
                    seen.get(d).add(offer);
                }
                if(completed<40) {
                    // Same seed and exact old pool order: old Overworld-only draws remain stable.
                    var random=new SplittableRandom(uuid.getMostSignificantBits() ^
                        Long.rotateLeft(uuid.getLeastSignificantBits(),31) ^ day*0x9E3779B97F4A7C15L);
                    require(daily.easy()==random.nextInt(30) && daily.normal()==30+random.nextInt(30) &&
                        daily.hard()==60+random.nextInt(30),"Legacy deterministic draw");
                }
            }
            for(int d=0;d<3;d++) require(seen.get(d).size()==counts[tier-1][d],"Every unlocked offer reachable "+completed+"/"+d);
        }
        var combinations=new HashSet<String>();
        for(int p=0;p<10000;p++){
            var daily=DailyState.draw(new UUID(p,p*331L),day,100);
            combinations.add(daily.easy()+":"+daily.normal()+":"+daily.hard());
        }
        require(combinations.size()>9500,"Diverse independent player draws");
        require(DailyState.realDay(Instant.parse("2026-12-17T22:59:59Z"))==day-1,"Winter before midnight");
        require(DailyState.realDay(Instant.parse("2026-12-17T23:00:00Z"))==day,"Winter midnight");
        long summer=LocalDate.of(2026,7,10).toEpochDay();
        require(DailyState.realDay(Instant.parse("2026-07-09T21:59:59Z"))==summer-1 && DailyState.realDay(Instant.parse("2026-07-09T22:00:00Z"))==summer,"Summer midnight DST");
        // A real-time return changes presentation only. The persisted day key,
        // accepted/claimed flags, offers and sessions must never be rewound.
        var now=Instant.parse("2026-12-18T10:00:00Z");
        var dir=java.nio.file.Files.createTempDirectory("paidquests-calendar-check-");
        var file=dir.resolve("paidquests-daily-test.properties");
        try {
            require(DailyCalendar.load(file).equals(DailyCalendar.REAL),"Fresh calendar");
            java.nio.file.Files.writeString(file,"offset=5\n");
            var simulated=DailyCalendar.load(file);
            require(simulated.offset()==5 && simulated.displayOffset()==5 && simulated.simulatedDisplay(),"0.7.0 calendar migration");
            require(LocalDate.ofEpochDay(simulated.displayDay(simulated.day(now))).equals(LocalDate.of(2026,12,23)),"Simulated date");
            var existing=DailyState.draw(player,simulated.day(now),100).accept(0).accept(1).claim(0);
            var priorOffline=DailyState.draw(player,simulated.day(now)-1,40);
            var corrected=simulated.realtime();
            corrected.save(file);
            var reloaded=DailyCalendar.load(file);
            require(corrected.equals(reloaded) && !reloaded.simulatedDisplay(),"Persistent real date and unlock");
            require(reloaded.day(now)==existing.day() && reloaded.day(now)==simulated.day(now),"Logical day unchanged");
            require(LocalDate.ofEpochDay(reloaded.displayDay(reloaded.day(now))).equals(LocalDate.of(2026,12,18)),"Real date");
            require(existing.matches(reloaded.day(now),existing.easy()) && existing.claimed(0) && existing.active(1),"Existing accepted and paid state unchanged");
            reject(()->existing.claim(0));
            require(priorOffline.day()<reloaded.day(now),"Offline expiry unchanged");
            require(reloaded.realtime().equals(reloaded),"Correcting twice is idempotent");
            var advanced=reloaded.nextDay();
            require(advanced.day(now)==existing.day()+1 && advanced.displayDay(advanced.day(now))==DailyState.realDay(now)+1,"Advance after correcting");
            require(advanced.realtime().day(now)==advanced.day(now),"Repeat correct without rewind");
            require(advanced.realtime().displayDay(advanced.day(now))==DailyState.realDay(now),"Repeat display correction");
            var midnight=Instant.parse("2026-12-18T23:00:00Z");
            require(reloaded.day(midnight)==existing.day()+1 && reloaded.displayDay(reloaded.day(midnight))==DailyState.realDay(midnight),"Normal Paris midnight after correction");
            require(!existing.matches(reloaded.day(midnight),existing.easy()),"Normal expiry after correction");
            reject(()->new DailyCalendar(2,3));
            reject(()->new DailyCalendar(-1,0));
            reject(()->new DailyCalendar(5,-1));
            reject(()->new DailyCalendar(DailyCalendar.MAX_OFFSET,0).nextDay());
        } finally {
            java.nio.file.Files.deleteIfExists(file);
            java.nio.file.Files.deleteIfExists(dir);
        }
        System.out.println("OK — 225 quotidiennes, 27 000 / 216 000 / 421 800 combinaisons, 90 anciens IDs conservés, seuils 40/60, 15 paiements exacts, variantes, acceptation et anti-rejeu logique, minuit Paris, date réelle sans rollback des missions ni des paiements.");
    }
}
