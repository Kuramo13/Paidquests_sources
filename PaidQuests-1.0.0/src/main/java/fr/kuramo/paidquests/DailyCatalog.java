package fr.kuramo.paidquests;

import java.util.ArrayList;
import java.util.List;

/** Stable table indices: append/version rather than rearrange existing offers. */
public final class DailyCatalog {
    private DailyCatalog() {}
    public enum Region {
        OVERWORLD("Overworld",0), NETHER("Nether",DimensionPolicy.NETHER_AT), END("End",DimensionPolicy.END_AT);
        private final String label;
        private final int requiredCompleted;
        Region(String label,int requiredCompleted) { this.label=label; this.requiredCompleted=requiredCompleted; }
        public String label() { return label; }
        public int requiredCompleted() { return requiredCompleted; }
        public boolean availableAtTier(int tier) { return tier>=DailyCatalog.tier(requiredCompleted); }
    }
    public enum Rule { ITEM, ENCHANTED_BOOK, FIRE_RESISTANCE_3_MIN, EMPTY_SHULKER }
    public record Offer(int id, int difficulty, String item, int count, Region region, Rule rule) {
        public String label() { return LABELS.get(item); }
        public boolean availableAtTier(int tier) { return region.availableAtTier(tier); }
    }
    public static final String[] NAMES = {"Facile", "Normale", "Difficile"};
    private static final String[] OVERWORLD_TABLES = {
        """
        oak_log:64 birch_log:64 spruce_log:64 dark_oak_log:64 acacia_log:64 jungle_log:64
        cobblestone:64 smooth_stone:32 sand:32 gravel:32 clay_ball:16 coal:16 iron_ingot:4
        wheat:24 carrot:24 potato:24 beetroot:24 sugar_cane:32 wheat_seeds:32 pumpkin:8
        melon_slice:32 bread:12 leather:6 feather:12 egg:8 white_wool:16 beef:8 porkchop:8 cod:6 salmon:6
        """,
        """
        iron_ingot:16 gold_ingot:8 copper_ingot:32 redstone:32 lapis_lazuli:24 amethyst_shard:16
        glass:64 stone_bricks:64 terracotta:32 bricks:32 dried_kelp_block:16 coal_block:4
        wheat:64 carrot:64 potato:64 cooked_beef:24 pumpkin_pie:8 golden_apple:2 gunpowder:16 bone:32
        string:24 spider_eye:12 slime_ball:8 ender_pearl:4 book:12 bookshelf:4 rail:32 piston:8 emerald:12 white_wool:64
        """,
        """
        diamond:16 iron_block:6 gold_block:3 emerald_block:4 redstone_block:8 lapis_block:8 sculk:32
        glass:128 stone_bricks:128 terracotta:64 amethyst_block:16 bricks:64 wheat:192 carrot:128 potato:128
        cooked_beef:48 pumpkin_pie:24 honey_block:4 gunpowder:32 string:64 bone:64 slime_ball:24
        ender_pearl:12 phantom_membrane:6 bookshelf:12 hopper:8 sticky_piston:16 golden_apple:8 enchanting_table:2 enchanted_book:3
        """
    };
    // Append these tables after the original 90 IDs. Stored 0.6.x offers retain
    // exactly their old item, quantity, difficulty and numeric ID.
    private static final String[] NETHER_TABLES = {
        """
        netherrack:64 basalt:64 polished_basalt:32 blackstone:64 polished_blackstone:32
        soul_sand:32 soul_soil:32 magma_block:32 glowstone_dust:32 glowstone:8 quartz:16 quartz_block:4
        crimson_stem:32 warped_stem:32 crimson_planks:32 warped_planks:32 crimson_roots:16 warped_roots:16
        nether_sprouts:16 crimson_fungus:8 warped_fungus:8 weeping_vines:16 twisting_vines:16 nether_wart:16
        nether_wart_block:16 warped_wart_block:16 shroomlight:8 nether_brick:16 gold_nugget:32 magma_cream:4
        """,
        """
        netherrack:128 basalt:128 blackstone:128 polished_blackstone_bricks:64 smooth_basalt:64 soul_sand:64
        soul_soil:64 magma_block:64 glowstone:32 quartz:64 quartz_block:16 crimson_stem:64 warped_stem:64
        shroomlight:32 nether_wart:64 nether_wart_block:64 warped_wart_block:64 nether_bricks:32 red_nether_bricks:16
        blaze_rod:8 magma_cream:12 ghast_tear:2 crying_obsidian:8 gold_block:1 spectral_arrow:16
        fire_charge:8 nether_brick_fence:16 quartz_pillar:24 gilded_blackstone:16 soul_lantern:16
        """,
        """
        polished_blackstone_bricks:256 smooth_basalt:128 red_nether_bricks:128 nether_bricks:128
        chiseled_quartz_block:64 quartz_pillar:64 glowstone:64 magma_block:128 soul_sand:128 soul_soil:128
        crimson_stem:128 warped_stem:128 shroomlight:64 nether_wart:192 nether_wart_block:128 warped_wart_block:128
        blaze_rod:24 magma_cream:24 ghast_tear:8 crying_obsidian:16 gilded_blackstone:32 ancient_debris:1 netherite_scrap:1
        smooth_quartz:64 wither_skeleton_skull:1 fire_charge:32 spectral_arrow:64 soul_lantern:32 soul_campfire:32 potion:8:FIRE_RESISTANCE_3_MIN
        """
    };
    private static final String[] END_TABLES = {
        """
        end_stone:64 end_stone_bricks:32 end_stone_brick_stairs:16 end_stone_brick_slab:32 end_stone_brick_wall:16
        chorus_fruit:16 popped_chorus_fruit:8 chorus_flower:4 purpur_block:16 purpur_pillar:8 purpur_slab:16
        purpur_stairs:8 end_rod:4 shulker_shell:1
        """,
        """
        end_stone:128 end_stone_bricks:64 end_stone_brick_stairs:48 end_stone_brick_slab:64 end_stone_brick_wall:48
        chorus_fruit:64 popped_chorus_fruit:32 chorus_flower:8 purpur_block:64 purpur_pillar:32 purpur_slab:48
        purpur_stairs:32 end_rod:16 shulker_shell:3 shulker_box:1:EMPTY_SHULKER dragon_breath:4
        """,
        """
        end_stone_bricks:256 end_stone_brick_stairs:192 end_stone_brick_slab:256 end_stone_brick_wall:192
        chorus_fruit:192 popped_chorus_fruit:128 chorus_flower:16 purpur_block:128 purpur_pillar:64 purpur_slab:128
        purpur_stairs:96 end_rod:32 shulker_shell:8 shulker_box:3:EMPTY_SHULKER dragon_breath:16
        """
    };
    private static final java.util.Map<String,String> LABELS = java.util.Map.ofEntries(
        e("oak_log","Bûches de chêne"), e("birch_log","Bûches de bouleau"), e("spruce_log","Bûches de sapin"),
        e("dark_oak_log","Bûches de chêne noir"), e("acacia_log","Bûches d'acacia"), e("jungle_log","Bûches d'acajou"),
        e("cobblestone","Pierres"), e("smooth_stone","Roche lisse"), e("sand","Sable"), e("gravel","Gravier"),
        e("clay_ball","Boules d'argile"), e("coal","Charbon"), e("iron_ingot","Lingots de fer"),
        e("wheat","Blé"), e("carrot","Carottes"), e("potato","Pommes de terre"), e("beetroot","Betteraves"),
        e("sugar_cane","Cannes à sucre"), e("wheat_seeds","Graines de blé"), e("pumpkin","Citrouilles"),
        e("melon_slice","Tranches de pastèque"), e("bread","Pains"), e("leather","Cuir"), e("feather","Plumes"),
        e("egg","Œufs"), e("white_wool","Laine blanche"), e("beef","Bœuf cru"), e("porkchop","Porc cru"),
        e("cod","Morues crues"), e("salmon","Saumons crus"), e("gold_ingot","Lingots d'or"),
        e("copper_ingot","Lingots de cuivre"), e("redstone","Poudre de redstone"), e("lapis_lazuli","Lapis-lazuli"),
        e("amethyst_shard","Éclats d'améthyste"), e("glass","Verre"), e("stone_bricks","Pierre taillée"),
        e("terracotta","Terre cuite"), e("bricks","Blocs de briques"), e("dried_kelp_block","Blocs d'algues séchées"),
        e("coal_block","Blocs de charbon"), e("cooked_beef","Steaks"), e("pumpkin_pie","Tartes à la citrouille"),
        e("golden_apple","Pommes dorées"), e("gunpowder","Poudre à canon"), e("bone","Os"), e("string","Ficelle"),
        e("spider_eye","Yeux d'araignée"), e("slime_ball","Boules de slime"), e("ender_pearl","Perles de l'Ender"),
        e("book","Livres"), e("bookshelf","Bibliothèques"), e("rail","Rails"), e("piston","Pistons"), e("emerald","Émeraudes"),
        e("diamond","Diamants"), e("iron_block","Blocs de fer"), e("gold_block","Blocs d'or"),
        e("emerald_block","Blocs d'émeraude"), e("redstone_block","Blocs de redstone"), e("lapis_block","Blocs de lapis-lazuli"),
        e("sculk","Blocs de sculk"), e("amethyst_block","Blocs d'améthyste"), e("honey_block","Blocs de miel"),
        e("phantom_membrane","Membranes de phantom"), e("hopper","Entonnoirs"), e("sticky_piston","Pistons collants"),
        e("enchanting_table","Tables d'enchantement"), e("enchanted_book","Livres enchantés"),
        e("netherrack","Netherrack"), e("basalt","Basalte"), e("polished_basalt","Basalte poli"),
        e("blackstone","Pierre noire"), e("polished_blackstone","Pierre noire polie"), e("soul_sand","Sable des âmes"),
        e("soul_soil","Terre des âmes"), e("magma_block","Blocs de magma"), e("glowstone_dust","Poudre lumineuse"),
        e("glowstone","Pierre lumineuse"), e("quartz","Quartz du Nether"), e("quartz_block","Blocs de quartz"),
        e("crimson_stem","Tiges carmin"), e("warped_stem","Tiges biscornues"), e("crimson_planks","Planches carmin"),
        e("warped_planks","Planches biscornues"), e("crimson_roots","Racines carmin"), e("warped_roots","Racines biscornues"),
        e("nether_sprouts","Germes du Nether"), e("crimson_fungus","Champignons carmin"), e("warped_fungus","Champignons biscornus"),
        e("weeping_vines","Lianes pleureuses"), e("twisting_vines","Lianes tortueuses"), e("nether_wart","Verrues du Nether"),
        e("nether_wart_block","Blocs de verrues du Nether"), e("warped_wart_block","Blocs de verrues biscornues"),
        e("shroomlight","Champilampes"), e("nether_brick","Briques du Nether individuelles"), e("gold_nugget","Pépites d'or"),
        e("magma_cream","Crèmes de magma"), e("polished_blackstone_bricks","Pierre noire taillée"), e("smooth_basalt","Basalte lisse"),
        e("nether_bricks","Blocs de briques du Nether"), e("red_nether_bricks","Briques rouges du Nether"),
        e("blaze_rod","Bâtons de Blaze"), e("ghast_tear","Larmes de Ghast"), e("crying_obsidian","Obsidienne pleureuse"),
        e("spectral_arrow","Flèches spectrales"), e("fire_charge","Boules de feu"), e("nether_brick_fence","Barrières de briques du Nether"),
        e("quartz_pillar","Piliers de quartz"), e("gilded_blackstone","Pierre noire dorée"), e("soul_lantern","Lanternes des âmes"),
        e("chiseled_quartz_block","Quartz sculpté"), e("ancient_debris","Débris antiques"), e("netherite_scrap","Fragments de Netherite"),
        e("smooth_quartz","Blocs de quartz lisse"), e("wither_skeleton_skull","Crânes de Wither squelette"),
        e("soul_campfire","Feux de camp des âmes"), e("potion","Potions de résistance au feu (3 min, buvables)"),
        e("end_stone","Pierre de l'End"), e("end_stone_bricks","Pierre taillée de l'End"),
        e("end_stone_brick_stairs","Escaliers de l'End"), e("end_stone_brick_slab","Dalles de l'End"),
        e("end_stone_brick_wall","Murets de l'End"), e("chorus_fruit","Chorus"), e("popped_chorus_fruit","Chorus éclatés"),
        e("chorus_flower","Fleurs de chorus"), e("purpur_block","Blocs de purpur"), e("purpur_pillar","Piliers de purpur"),
        e("purpur_slab","Dalles de purpur"), e("purpur_stairs","Escaliers de purpur"), e("end_rod","Barres de l'End"),
        e("shulker_shell","Carapaces de Shulker"), e("shulker_box","Boîtes de Shulker de base vides"), e("dragon_breath","Souffles de dragon"));
    private static java.util.Map.Entry<String,String> e(String id, String label) { return java.util.Map.entry(id,label); }
    public static final List<Offer> OFFERS = build();
    private static final List<List<List<Offer>>> POOLS = buildPools();
    private static List<Offer> build() {
        var result = new ArrayList<Offer>();
        append(result,Region.OVERWORLD,OVERWORLD_TABLES,new int[]{30,30,30});
        append(result,Region.NETHER,NETHER_TABLES,new int[]{30,30,30});
        append(result,Region.END,END_TABLES,new int[]{14,16,15});
        return List.copyOf(result);
    }
    private static void append(List<Offer> result,Region region,String[] tables,int[] counts) {
        for (int d=0; d<3; d++) {
            String[] entries = tables[d].strip().split("\\s+");
            if (entries.length != counts[d]) throw new IllegalStateException("Daily table size "+region+" "+d);
            for (String entry : entries) {
                String[] pair = entry.split(":");
                Rule rule = pair.length==3 ? Rule.valueOf(pair[2])
                    : pair[0].equals("enchanted_book") ? Rule.ENCHANTED_BOOK : Rule.ITEM;
                var q=new Offer(result.size(),d,pair[0],Integer.parseInt(pair[1]),region,rule);
                if(q.label()==null || q.count()<=0) throw new IllegalStateException("Invalid daily offer "+entry);
                result.add(q);
            }
        }
    }
    private static List<List<List<Offer>>> buildPools() {
        var tiers=new ArrayList<List<List<Offer>>>();
        for(int tier=1;tier<=5;tier++) {
            var difficulties=new ArrayList<List<Offer>>();
            for(int d=0;d<3;d++) {
                var entries=new ArrayList<Offer>();
                for(var q:OFFERS) if(q.difficulty()==d && q.availableAtTier(tier)) entries.add(q);
                difficulties.add(List.copyOf(entries));
            }
            tiers.add(List.copyOf(difficulties));
        }
        return List.copyOf(tiers);
    }
    public static boolean validId(int id) { return id>=0 && id<OFFERS.size(); }
    public static Offer get(int id) { return OFFERS.get(id); }
    public static List<Offer> pool(int tier,int difficulty) {
        if(tier<1 || tier>5 || difficulty<0 || difficulty>2) throw new IllegalArgumentException("Invalid daily pool");
        return POOLS.get(tier-1).get(difficulty);
    }
    public static boolean allowed(int tier,int difficulty,int id) {
        if(tier<1 || tier>5 || difficulty<0 || difficulty>2 || !validId(id)) return false;
        var q=get(id);
        return q.difficulty()==difficulty && q.availableAtTier(tier);
    }
    public static int reward(int tier, int difficulty) {
        if (tier < 1 || tier > 5 || difficulty < 0 || difficulty > 2) throw new IllegalArgumentException();
        return switch (difficulty) { case 0 -> 10 + 5*(tier-1); case 1 -> 30 + 10*(tier-1); default -> 60 + 15*(tier-1); };
    }
    public static int tier(int completed) { return Math.min(5, Math.max(0, completed)/20+1); }
}
