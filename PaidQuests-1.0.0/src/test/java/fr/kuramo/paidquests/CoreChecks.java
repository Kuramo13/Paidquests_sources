package fr.kuramo.paidquests;

import java.util.Arrays;

public final class CoreChecks {
    public static void main(String[] args) {
        long[] values = {1000, 100, 20, 10, 5, 2, 1};
        int total = 0, withBonus = 0, actOne = 0, actTwo = 0, actThree = 0, actFour = 0, actFive = 0;
        int[] counts = {16,32,16,8,16,10,1,16,2,10,16,5,16,10,1,32,10,3,10,1,
            1,15,16,8,16,10,16,5,2,16,10,16,10,1,1,16,1,32,1,1,
            64,32,16,16,10,10,16,10,10,1,3,10,16,32,10,32,1,1,4,1,
            16,12,64,32,16,32,32,10,4,1,10,2,1,1,64,1,1,16,1,1,
            3,1,1,164,1,1,16,1,1,1,1,1,1,1,1,1,1,1,1,1};
        int[] credits = {2,3,3,2,4,6,2,5,10,4,8,5,8,10,8,6,4,15,10,5,
            15,25,10,3,12,5,8,5,15,10,30,12,35,15,10,15,20,20,25,60,
            5,10,8,15,5,5,10,15,20,5,15,40,5,10,7,100,75,50,50,50,
            15,25,10,10,10,15,15,10,30,15,60,30,75,200,25,10,15,30,50,150,
            80,80,100,150,60,60,20,15,50,50,50,60,40,5,350,80,60,65,100,25};
        for (int id = 1; id <= 100; id++) {
            var q = QuestCatalog.get(id);
            if (q.id() != id || q.count() != counts[id-1] || q.credits() != credits[id-1] || !QuestCatalog.canComplete(id - 1, id) ||
                QuestCatalog.canComplete(id, id) || QuestCatalog.canComplete(id - 1, id + 1))
                throw new AssertionError("Sequence failure at " + id);
            var coins = PayoutPlan.exact(QuestCatalog.rewardFor(q), values);
            long value = 0;
            for (int i = 0; i < values.length; i++) value += coins[i] * values[i];
            if (value != QuestCatalog.rewardFor(q)) throw new AssertionError("Bad reward");
            total += q.credits();
            withBonus += QuestCatalog.rewardFor(q);
            if (id <= 20) actOne += QuestCatalog.rewardFor(q);
            else if (id <= 40) actTwo += QuestCatalog.rewardFor(q);
            else if (id <= 60) actThree += QuestCatalog.rewardFor(q);
            else if (id <= 80) actFour += QuestCatalog.rewardFor(q);
            else actFive += QuestCatalog.rewardFor(q);
        }
        if (total != 3270 || withBonus != 5000 || actOne != 200 || actTwo != 500 || actThree != 800 || actFour != 1300 || actFive != 2200 ||
            !QuestCatalog.canComplete(20, 21) || !QuestCatalog.canComplete(40, 41) || !QuestCatalog.canComplete(60, 61) || !QuestCatalog.canComplete(80, 81) || QuestCatalog.canComplete(100, 101) ||
            !QuestCatalog.canComplete(5, 6) || QuestCatalog.rewardFor(QuestCatalog.get(20)) != 85 ||
            QuestCatalog.rewardFor(QuestCatalog.get(40)) != 210 || QuestCatalog.rewardFor(QuestCatalog.get(60)) != 350 || QuestCatalog.rewardFor(QuestCatalog.get(80)) != 650 || QuestCatalog.rewardFor(QuestCatalog.get(100)) != 725 || QuestCatalog.QUESTS.size() != 100)
            throw new AssertionError("Bad act totals, bonuses or sequence");
        if (!QuestCatalog.get(9).itemId().equals("sophisticatedbackpacks:backpack"))
            throw new AssertionError("Incorrect backpack");
        if (!BackpackPolicy.VOLATILE_CAPACITY_COMPONENTS.equals(java.util.List.of(
            "sophisticatedcore:number_of_inventory_slots",
            "sophisticatedcore:number_of_upgrade_slots")))
            throw new AssertionError("Unsafe backpack component allowlist");
        for (int n = 0; n < 20; n++) {
            if (QuestCatalog.titleUnlocked(n) || QuestCatalog.canChooseActOne(n, 0))
                throw new AssertionError("Premature act reward");
        }
        if (!QuestCatalog.titleUnlocked(20) || !QuestCatalog.canChooseActOne(20, 0) ||
            QuestCatalog.canChooseActOne(20, 1) || QuestCatalog.canChooseActOne(20, 2))
            throw new AssertionError("Choice / anti-replay failure");
        if (!QuestCatalog.get(28).itemId().equals("mcwfurnitures:oak_chair") ||
            !QuestCatalog.get(29).itemId().equals("ironfurnaces:iron_furnace") ||
            !QuestCatalog.get(37).itemId().equals("magistuarmory:stechhelm"))
            throw new AssertionError("Wrong modded item IDs");
        if (!QuestCatalog.get(24).itemId().equals("minecraft:potion") ||
            !QuestCatalog.get(34).itemId().equals("paidquests:any_music_disc"))
            throw new AssertionError("Wrong variant quest");
        if (QuestCatalog.canDeliver(20, 21, 0) || !QuestCatalog.canDeliver(20, 21, 1)
            || !QuestCatalog.canDeliver(20, 21, 2) || !QuestCatalog.canDeliver(19, 20, 0)
            || QuestCatalog.canDeliver(39, 40, 0) || !QuestCatalog.canDeliver(39, 40, 2))
            throw new AssertionError("Act one choice continuation");
        // New act catalog and exact resource IDs, independent of the NPC implementation.
        String[] netherIds = {"netherrack", "quartz", "soul_sand", "glowstone", "warped_fungus",
            "crimson_fungus", "nether_wart", "magma_cream", "blaze_rod", "brewing_stand", "potion",
            "ghast_tear", "nether_bricks", "bone_block", "chain", "gold_block", "music_disc_pigstep",
            "netherite_upgrade_smithing_template", "ancient_debris", "netherite_ingot"};
        for (int i = 0; i < netherIds.length; i++) {
            if (!QuestCatalog.get(i+41).itemId().equals("minecraft:" + netherIds[i]))
                throw new AssertionError("Wrong Act 3 resource at " + (i+41));
        }
        if (!QuestCatalog.canDeliver(40, 41, 1) || QuestCatalog.canDeliver(40, 41, 0) ||
            !QuestCatalog.canDeliver(59, 60, 2) || QuestCatalog.canDeliver(60, 60, 2) ||
            !QuestCatalog.canDeliver(60, 61, 2) || !QuestCatalog.canDeliver(80, 81, 2) ||
            !QuestCatalog.canDeliver(99, 100, 2) || QuestCatalog.canDeliver(100, 100, 2) || QuestCatalog.canDeliver(100, 101, 2))
            throw new AssertionError("Act 3 continuation / replays");
        for (int n = 0; n <= 100; n++) {
            if (QuestCatalog.needsActTwoEpilogue(n, false) != (n == 40) || QuestCatalog.needsActTwoEpilogue(n, true))
                throw new AssertionError("Act 2 story continuation " + n);
        }
        // Exact IDs of the final 40 quests, and all multi-resource requirements.
        String[] finalIds = {"ender_pearl", "ender_eye", "end_stone", "end_stone_bricks", "chorus_fruit", "popped_chorus_fruit",
            "purpur_block", "end_rod", "dragon_breath", "end_crystal", "shulker_shell", "shulker_box", "dragon_head", "elytra",
            "firework_rocket", "potion", "ender_chest", "crying_obsidian", "alexmobs:enderiophage_rocket", "dragon_egg",
            "wither_skeleton_skull", "nether_star", "beacon", "iron_block", "trident", "conduit", "honeycomb_block", "enchanted_book",
            "creeper_head", "zombie_head", "skeleton_skull", "piglin_head", "diamond_ore", "nether_quartz_ore", "netherite_block",
            "netherite_chestplate", "netherite_sword", "netherite_pickaxe", "ironfurnaces:million_furnace", "totem_of_undying"};
        for (int i = 0; i < finalIds.length; i++) {
            String expected = finalIds[i].contains(":") ? finalIds[i] : "minecraft:" + finalIds[i];
            if (!QuestCatalog.get(i+61).itemId().equals(expected)) throw new AssertionError("Wrong item at " + (i+61));
        }
        var needs = QuestRequirements.forQuest(QuestCatalog.get(93));
        if (needs.size() != 2 || needs.get(0).count() != 1 || needs.get(1).count() != 1 ||
            !needs.get(0).itemId().equals("minecraft:diamond_ore") || !needs.get(1).itemId().equals("minecraft:deepslate_diamond_ore") ||
            QuestRequirements.forQuest(QuestCatalog.get(94)).size() != 1 ||
            !QuestRequirements.acceptsShulker("minecraft:shulker_box") || QuestRequirements.acceptsShulker("minecraft:purple_shulker_box") ||
            QuestRequirements.acceptsShulker("minecraft:white_shulker_box") || QuestRequirements.acceptsShulker("mod:shulker_box") ||
            !QuestRequirements.candidateIds(QuestRequirements.forQuest(QuestCatalog.get(79)).getFirst()).equals(
                java.util.List.of("alexmobs:enderiophage_rocket", "alexsmobs:enderiophage_rocket")) ||
            !QuestRequirements.candidateIds(QuestRequirements.forQuest(QuestCatalog.get(99)).getFirst()).equals(
                java.util.List.of("ironfurnaces:million_furnace")))
            throw new AssertionError("Specific and multi-item requirements");
        for (int n = 0; n <= 100; n++) for (int end : new int[]{20,40,60,80,100,101}) {
            if (QuestRequirements.needsStory(n, end, false) != (n == end && end >= 40 && end <= 100) ||
                QuestRequirements.needsStory(n, end, true)) throw new AssertionError("Story transition " + n + "/" + end);
        }
        // A dragon egg is now a normal paid delivery; its quantity is exactly one.
        var egg = QuestRequirements.forQuest(QuestCatalog.get(80));
        var eggPlan = ResourcePlan.allocate(new int[]{3, 0}, new int[]{egg.getFirst().count()}, (r,i)->i==0);
        if (egg.size() != 1 || !egg.getFirst().itemId().equals("minecraft:dragon_egg") ||
            !eggPlan.complete() || !Arrays.equals(eggPlan.take(),new int[]{1,0}))
            throw new AssertionError("Dragon egg consumption");
        // Transaction planning: separate slots, multiple requirements, shortages never remove any items.
        int[] available = {4, 3, 0};
        var both = ResourcePlan.allocate(available, new int[]{1,1}, (r,i) -> r == i);
        if (!both.complete() || !Arrays.equals(both.take(), new int[]{1,1,0}) || !Arrays.equals(available, new int[]{4,3,0}))
            throw new AssertionError("Both diamond ores are required");
        var noDeep = ResourcePlan.allocate(available, new int[]{1,1}, (r,i) -> i == 0 && r == 0);
        var noNormal = ResourcePlan.allocate(available, new int[]{1,1}, (r,i) -> i == 1 && r == 1);
        var none = ResourcePlan.allocate(available, new int[]{1,1}, (r,i) -> false);
        if (noDeep.complete() || noNormal.complete() || none.complete() ||
            !Arrays.equals(noDeep.take(),new int[3]) || !Arrays.equals(noNormal.take(),new int[3]) || !Arrays.equals(none.take(),new int[3]) ||
            noDeep.missing().size() != 1 || noDeep.missing().getFirst().requirementIndex() != 1 ||
            noNormal.missing().size() != 1 || noNormal.missing().getFirst().requirementIndex() != 0 || none.missing().size() != 2)
            throw new AssertionError("Incomplete multi-item quest must not remove anything");
        var many = ResourcePlan.allocate(new int[]{64,64,64}, new int[]{164}, (r,i)->true);
        var split = ResourcePlan.allocate(new int[]{1,1,0}, new int[]{2}, (r,i)->true);
        var scarce = ResourcePlan.allocate(new int[]{64,64,35}, new int[]{164}, (r,i)->true);
        if (!many.complete() || !Arrays.equals(many.take(), new int[]{64,64,36}) || !split.complete() ||
            !Arrays.equals(split.take(), new int[]{1,1,0}) || scarce.complete() || !Arrays.equals(scarce.take(), new int[3]))
            throw new AssertionError("Inventory across stacks");
        // Title unlock and 0.2.2 migration; hidden stays hidden.
        if (TitleCatalog.newest(19) != null || TitleCatalog.newest(20) != TitleCatalog.ADVENTURIER ||
            TitleCatalog.newest(39) != TitleCatalog.ADVENTURIER || TitleCatalog.newest(40) != TitleCatalog.CHERCHEUR ||
            TitleCatalog.newest(59) != TitleCatalog.CHERCHEUR || TitleCatalog.newest(60) != TitleCatalog.MARCHEUR ||
            TitleCatalog.newest(79) != TitleCatalog.MARCHEUR || TitleCatalog.newest(80) != TitleCatalog.CONQUERANT ||
            TitleCatalog.newest(99) != TitleCatalog.CONQUERANT || TitleCatalog.newest(100) != TitleCatalog.HERITIER ||
            TitleCatalog.CONQUERANT.unlocked(79) || !TitleCatalog.CONQUERANT.unlocked(80) ||
            TitleCatalog.HERITIER.unlocked(99) || !TitleCatalog.HERITIER.unlocked(100) ||
            !TitleCatalog.CONQUERANT.colorName().equals("dark_purple") || !TitleCatalog.HERITIER.colorName().equals("gold") ||
            !TitleCatalog.HERITIER.displayName().startsWith("✦ ") || !TitleCatalog.HERITIER.displayName().endsWith(" ✦") ||
            TitleCatalog.migrate(79, true, 4, false) != 0 || TitleCatalog.migrate(80, true, 4, false) != 4 ||
            TitleCatalog.migrate(99, true, 5, false) != 0 || TitleCatalog.migrate(100, true, 5, false) != 5 ||
            TitleCatalog.migrate(100, true, 3, false) != 3 || TitleCatalog.migrate(100, true, 0, true) != 0 ||
            TitleCatalog.MARCHEUR.unlocked(59) || !TitleCatalog.MARCHEUR.unlocked(60) ||
            !TitleCatalog.MARCHEUR.colorName().equals("red") ||
            TitleCatalog.migrate(59, true, 3, false) != 0 || TitleCatalog.migrate(60, true, 3, false) != 3 ||
            TitleCatalog.migrate(60, true, 2, false) != 2 || TitleCatalog.migrate(60, true, 0, true) != 0 ||
            TitleCatalog.migrate(20, false, 0, true) != 1 || TitleCatalog.migrate(20, false, 0, false) != 0 ||
            TitleCatalog.migrate(20, true, 2, true) != 0 || TitleCatalog.migrate(40, true, 2, false) != 2 ||
            TitleCatalog.migrate(40, true, 1, false) != 1 || TitleCatalog.migrate(40, true, 0, true) != 0)
            throw new AssertionError("Title migration / selection");
        for (int n = 0; n <= 100; n++) {
            if (DimensionPolicy.allowed("minecraft:the_nether", n, false) != (n >= 40) ||
                DimensionPolicy.allowed("minecraft:the_end", n, false) != (n >= 60) ||
                !DimensionPolicy.allowed("minecraft:overworld", n, false) ||
                !DimensionPolicy.allowed("mymod:pvp", n, false) ||
                !DimensionPolicy.allowed("minecraft:the_nether", n, true))
                throw new AssertionError("Dimension gate at " + n);
        }
        if (DimensionPolicy.bypass(false, false) || DimensionPolicy.bypass(true, false) ||
            DimensionPolicy.bypass(false, true) || !DimensionPolicy.bypass(true, true))
            throw new AssertionError("OP must also be creative");
        // Noncanonical coin config: 6 + 4 cannot greedily create 8, but 4+4 can.
        if (!Arrays.equals(PayoutPlan.exact(8, new long[]{6, 4}), new int[]{0, 2}))
            throw new AssertionError("Noncanonical denominations");
        if (PayoutPlan.exact(3, new long[]{2, 4, 0}) != null)
            throw new AssertionError("Impossible payout should fail");
        if (!Arrays.equals(PayoutPlan.exact(5, new long[]{5, 2, 1}), new int[]{1, 0, 0}))
            throw new AssertionError("Not minimal");
        for (int v = 1; v <= 1000; v++) {
            var amount = PayoutPlan.exact(v, values);
            long sum = 0;
            for (int i = 0; i < values.length; i++) sum += amount[i] * values[i];
            if (sum != v) throw new AssertionError("Exact reward " + v);
        }
        System.out.println("OK — 100 quêtes, 5 000 crédits, 5 titres, 5 actes, transitions, livraisons multiples atomiques, seuils des dimensions, exception OP créatif, 1000 paiements exacts et sacs à dos.");
    }
}
