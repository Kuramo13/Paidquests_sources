package fr.kuramo.paidquests;

import com.majorbonghits.moderncompanions.core.ModItems;
import com.majorbonghits.moderncompanions.currency.CurrencyService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.markusbordihn.easynpc.api.action.ActionRegistry;
import de.markusbordihn.easynpc.entity.easynpc.EasyNPC;
import de.markusbordihn.easynpc.data.action.*;
import de.markusbordihn.easynpc.data.dialog.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.util.*;

/** All daily state and inventory transactions run on the logical server thread. */
final class DailyQuests {
    static final String NPC_TAG = "paidquests_daily";
    private static final String DATA = "paidquests_daily_v1";
    private static final Logger LOG = LoggerFactory.getLogger("paidquests");
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<UUID, DailySync> SENT = new HashMap<>();
    private record Session(UUID npc, long day, int tier, int offer) {}
    private static DailyClock clock;
    private static MinecraftServer owner;

    static void register() {
        NeoForge.EVENT_BUS.addListener(DailyQuests::started);
        NeoForge.EVENT_BUS.addListener(DailyQuests::stopped);
        NeoForge.EVENT_BUS.addListener(DailyQuests::tick);
        NeoForge.EVENT_BUS.addListener(DailyQuests::login);
        NeoForge.EVENT_BUS.addListener(DailyQuests::logout);
        NeoForge.EVENT_BUS.addListener(DailyQuests::clonePlayer);
        NeoForge.EVENT_BUS.addListener(DailyQuests::respawn);
        ActionRegistry.register(id("daily_open"), (entry,npc,p,args) -> PaidQuests.dispatch(p, () -> open(npc,p)));
        ActionRegistry.register(id("daily_select"), (entry,npc,p,args) -> {
            int difficulty = argument(args);
            if (difficulty >= 0 && difficulty < 3) PaidQuests.dispatch(p, () -> select(npc,p,difficulty));
        });
        ActionRegistry.register(id("daily_accept"), (entry,npc,p,args) -> {
            int offer = argument(args);
            if (DailyCatalog.validId(offer)) PaidQuests.dispatch(p, () -> accept(npc,p,offer));
        });
        ActionRegistry.register(id("daily_deliver"), (entry,npc,p,args) -> {
            int offer = argument(args);
            if (DailyCatalog.validId(offer)) PaidQuests.dispatch(p, () -> deliver(npc,p,offer));
        });
    }
    private static ResourceLocation id(String key) { return ResourceLocation.fromNamespaceAndPath(PaidQuests.ID,key); }
    private static int argument(List<String> args) {
        if (args.size()!=1) return -1;
        try { return Integer.parseInt(args.getFirst()); } catch (NumberFormatException ex) { return -1; }
    }
    private static DailyClock clock(MinecraftServer server) {
        if (clock == null || owner != server) {
            SESSIONS.clear(); SENT.clear();
            owner=server; clock=new DailyClock(server);
        }
        return clock;
    }
    private static void started(ServerStartedEvent e) { clock(e.getServer()); }
    private static void stopped(ServerStoppedEvent e) { SESSIONS.clear(); SENT.clear(); clock=null; owner=null; }
    private static void clonePlayer(PlayerEvent.Clone e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getOriginal().getPersistentData().contains(DATA)) {
            p.getPersistentData().put(DATA,e.getOriginal().getPersistentData().getCompound(DATA).copy());
        }
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer()!=null) {
            SESSIONS.remove(p.getUUID()); SENT.remove(p.getUUID()); sync(p,true);
        }
    }
    private static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        SESSIONS.remove(e.getEntity().getUUID()); SENT.remove(e.getEntity().getUUID());
    }
    private static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer()!=null) {
            SESSIONS.remove(p.getUUID()); sync(p,true);
        }
    }
    private static void tick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer()!=null && p.tickCount%20==0) sync(p,false);
    }

    private static DailyState read(ServerPlayer p) {
        if (!p.getPersistentData().contains(DATA)) return null;
        var tag=p.getPersistentData().getCompound(DATA);
        // Missing or damaged fields fail closed instead of creating a fresh paid day.
        for (String key : List.of("day","tier","easy","normal","hard","accepted","claimed"))
            if (!tag.contains(key)) throw new IllegalArgumentException("Missing daily field "+key);
        return new DailyState(tag.getLong("day"),tag.getInt("tier"),tag.getInt("easy"),tag.getInt("normal"),
            tag.getInt("hard"),tag.getInt("accepted"),tag.getInt("claimed"));
    }
    private static void save(ServerPlayer p, DailyState s) {
        var tag=new CompoundTag();
        tag.putLong("day",s.day()); tag.putInt("tier",s.tier()); tag.putInt("easy",s.easy());
        tag.putInt("normal",s.normal()); tag.putInt("hard",s.hard()); tag.putInt("accepted",s.accepted()); tag.putInt("claimed",s.claimed());
        p.getPersistentData().put(DATA,tag);
    }
    private static DailyState current(ServerPlayer p, boolean create) {
        var c=clock(p.getServer());
        if (c.locked()) return null;
        long day=c.day();
        DailyState s;
        try { s=read(p); } catch (IllegalArgumentException ex) { return null; }
        if (s!=null && s.day()>day) return null; // clock rollback: never replay
        if (s==null && !create) return null;
        if (s==null || s.day()<day) {
            SESSIONS.remove(p.getUUID());
            s=DailyState.draw(p.getUUID(),day,PaidQuests.completed(p)); save(p,s);
        }
        return s;
    }
    private static boolean valid(EasyNPC<?> npc, ServerPlayer p) {
        if (npc==null || p==null || p.getServer()==null || !p.isAlive() || p.isSpectator()) return false;
        var entity=npc.getEntity();
        return entity!=null && entity.isAlive() && entity.level()==p.level() && Level.OVERWORLD.equals(p.level().dimension())
            && entity.getPersistentData().getBoolean(NPC_TAG) && p.distanceToSqr(entity)<=25.0;
    }
    private static void say(ServerPlayer p,String text) { p.sendSystemMessage(Component.literal("Quêtes quotidiennes : "+text)); }
    private static void unavailable(ServerPlayer p) { say(p,"Les missions ne sont pas disponibles. Contacte un administrateur."); }
    private static String menu(int tier) { return "pqd_menu_"+tier; }
    private static String label(int offer) { return "pqd_"+offer; }
    private static boolean openDialog(EasyNPC<?> npc,ServerPlayer p,String key) {
        var dialogs=npc.getEasyNPCDialogData();
        if (dialogs==null) return false;
        var uuid=dialogs.getDialogId(key);
        if (uuid==null) { say(p,"Le PNJ doit être configuré avec /paidquests daily setup."); return false; }
        dialogs.openDialog(p,uuid); return true;
    }
    private static void open(EasyNPC<?> npc,ServerPlayer p) {
        if (!valid(npc,p)) return;
        var s=current(p,true);
        if (s==null) { unavailable(p); return; }
        SESSIONS.put(p.getUUID(),new Session(npc.getEntity().getUUID(),s.day(),s.tier(),-1));
        if (!openDialog(npc,p,menu(s.tier()))) SESSIONS.remove(p.getUUID());
    }
    private static boolean session(EasyNPC<?> npc,ServerPlayer p,DailyState s,int offer) {
        if (s==null) { unavailable(p); return false; }
        var session=SESSIONS.get(p.getUUID());
        if (session==null || session.day()!=s.day() || session.tier()!=s.tier() ||
            session.offer()!=offer || !session.npc().equals(npc.getEntity().getUUID())) {
            say(p,"Ce dialogue n'est plus valable. Reviens me parler."); return false;
        }
        return true;
    }
    private static void select(EasyNPC<?> npc,ServerPlayer p,int d) {
        if (!valid(npc,p)) return;
        var s=current(p,false);
        if (!session(npc,p,s,-1)) return;
        if (s.claimed(d)) { say(p,"Mission "+DailyCatalog.NAMES[d].toLowerCase(Locale.ROOT)+" déjà validée aujourd'hui."); return; }
        int offer=s.offer(d);
        SESSIONS.put(p.getUUID(),new Session(npc.getEntity().getUUID(),s.day(),s.tier(),offer));
        if (!openDialog(npc,p,label(offer))) SESSIONS.remove(p.getUUID());
        else say(p,DailyCatalog.NAMES[d]+" : "+DailyCatalog.reward(s.tier(),d)+" crédits. "+(s.active(d)?"Mission en cours.":"Mission à accepter."));
    }
    private static void accept(EasyNPC<?> npc,ServerPlayer p,int id) {
        if (!valid(npc,p)) return;
        if (p.isCreative()) { say(p,"Accepte la mission en mode Survie."); return; }
        var s=current(p,false);
        if (!session(npc,p,s,id) || !s.matches(clock(p.getServer()).day(),id)) return;
        int d=DailyCatalog.get(id).difficulty();
        if (s.claimed(d)) { say(p,"Mission déjà validée aujourd'hui."); return; }
        if (s.accepted(d)) { say(p,"Cette mission est déjà en cours."); return; }
        save(p,s.accept(d)); sync(p,true);
        say(p,"Mission acceptée ! Retrouve ton objectif en haut à gauche de l'écran.");
    }
    private static boolean eligible(ItemStack stack, DailyCatalog.Offer q) {
        if (stack.isEmpty() || !BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("minecraft",q.item()))) return false;
        return switch(q.rule()) {
            case ITEM -> true;
            case ENCHANTED_BOOK -> !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
            // The registered item check above rejects coloured shulkers and other potion forms.
            case EMPTY_SHULKER -> PaidQuests.emptyContainer(stack);
            case FIRE_RESISTANCE_3_MIN -> {
                var potion=stack.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY);
                yield potion.is(Potions.FIRE_RESISTANCE) && potion.customEffects().isEmpty();
            }
        };
    }
    private static int count(ServerPlayer p,DailyCatalog.Offer q) {
        int n=0;
        for (var stack:p.getInventory().items) if (eligible(stack,q)) n+=stack.getCount();
        return Math.min(q.count(),n);
    }
    private static void sync(ServerPlayer p, boolean force) {
        var s=current(p,false);
        DailySync packet=DailySync.EMPTY;
        if (s!=null) {
            var lines=new ArrayList<DailySync.Line>();
            for(int d=0;d<3;d++) if(s.active(d)) {
                var q=DailyCatalog.get(s.offer(d));
                lines.add(new DailySync.Line(q.id(),count(p,q),DailyCatalog.reward(s.tier(),d)));
            }
            // Actual next Paris midnight. The test offset changes the offer date, not the physical clock.
            long expiry=LocalDate.ofEpochDay(DailyState.realDay(Instant.now())+1).atStartOfDay(DailyState.ZONE).toInstant().toEpochMilli();
            packet=new DailySync(s.day(),expiry,lines);
        }
        if(force || !packet.equals(SENT.get(p.getUUID()))) {
            DailySync.send(p,packet); SENT.put(p.getUUID(),packet);
        }
    }
    private static void deliver(EasyNPC<?> npc,ServerPlayer p,int id) {
        if (!valid(npc,p)) return;
        if (p.isCreative()) { say(p,"La livraison doit se faire en Survie."); return; }
        var s=current(p,false);
        if (!session(npc,p,s,id) || !s.matches(clock(p.getServer()).day(),id)) return;
        int d=DailyCatalog.get(id).difficulty();
        if (!s.active(d)) { say(p,s.claimed(d)?"Mission déjà validée aujourd'hui.":"Accepte d'abord cette mission."); return; }
        var q=DailyCatalog.get(id);
        var inv=p.getInventory();
        var original=new ArrayList<ItemStack>();
        var staged=new ArrayList<ItemStack>();
        for(var stack:inv.items) { original.add(stack.copy()); staged.add(stack.copy()); }
        int left=q.count();
        for(var stack:staged) {
            if(left==0) break;
            if(eligible(stack,q)) { int taken=Math.min(left,stack.getCount()); stack.shrink(taken); left-=taken; }
        }
        if(left>0) { say(p,"Il manque "+left+" "+q.label()+". Rien n'a été retiré."); return; }
        if(!CurrencyService.enabled()) { say(p,"La monnaie est désactivée. Livraison annulée."); return; }
        List<ItemStack> coins=List.of(new ItemStack(ModItems.GOLD_STACK.get()),new ItemStack(ModItems.STACK.get()),
            new ItemStack(ModItems.DOLLAR.get()),new ItemStack(ModItems.GOLD.get()),new ItemStack(ModItems.SILVER.get()),
            new ItemStack(ModItems.COPPER.get()),new ItemStack(ModItems.TIN.get()));
        int reward=DailyCatalog.reward(s.tier(),d);
        int[] amounts=PayoutPlan.exact(reward,coins.stream().mapToLong(CurrencyService::unitValue).toArray());
        if(amounts==null) { say(p,"Récompense impossible à verser exactement. Rien n'a été retiré."); return; }
        for(int i=0;i<amounts.length;i++) if(!PaidQuests.insert(staged,coins.get(i),amounts[i])) {
            say(p,"Libère de la place dans ton inventaire. Rien n'a été retiré."); return;
        }
        // Check the date again immediately before commit, including a real midnight.
        if (s.day()!=clock(p.getServer()).day()) { say(p,"Une nouvelle journée a commencé. Rien n'a été retiré."); sync(p,true); return; }
        try {
            for(int i=0;i<staged.size();i++) inv.setItem(i,staged.get(i));
            save(p,s.claim(d)); inv.setChanged();
        } catch(RuntimeException ex) {
            for(int i=0;i<original.size();i++) inv.setItem(i,original.get(i));
            save(p,s); inv.setChanged();
            LOG.error("Daily delivery rolled back for {}",p.getUUID(),ex);
            say(p,"Livraison annulée. Les ressources et la progression ont été restaurées."); return;
        }
        p.containerMenu.broadcastChanges(); p.inventoryMenu.broadcastChanges();
        sync(p,true);
        say(p,"Mission "+DailyCatalog.NAMES[d].toLowerCase(Locale.ROOT)+" validée ! +"+reward+" crédits.");
        LOG.info("Player {} daily {} day {} for {} credits",p.getUUID(),id,s.day(),reward);
    }

    private static DialogButtonEntry action(String text,String label,String command) {
        var actions=new ActionDataSet();
        actions.add(new ActionDataEntry(ActionDataType.CUSTOM,"paidquests:"+command));
        return new DialogButtonEntry(text,label,DialogButtonType.ACTION,actions);
    }
    static LiteralArgumentBuilder<CommandSourceStack> commands() {
        return Commands.literal("daily")
            .then(Commands.literal("status").executes(ctx -> {
                var p=ctx.getSource().getPlayerOrException();
                var s=current(p,false);
                if(s==null) { say(p,"Parle au PNJ pour découvrir les missions du jour (ou vérifie la configuration du serveur)."); return 0; }
                say(p,"Acte "+s.tier()+" — "+LocalDate.ofEpochDay(clock(p.getServer()).displayDay(s.day()))+" — renouvellement à minuit (Paris).");
                for(int d=0;d<3;d++) {
                    var q=DailyCatalog.get(s.offer(d));
                    say(p,DailyCatalog.NAMES[d]+" ["+q.region().label()+"] : "+q.count()+" "+q.label()+" | "+DailyCatalog.reward(s.tier(),d)+" crédits | "+
                        (s.claimed(d)?"validée":s.active(d)?count(p,q)+"/"+q.count():"à accepter"));
                }
                return 1;
            }))
            .then(Commands.literal("setup").requires(src -> src.hasPermission(2))
                .then(Commands.argument("pnj",EntityArgument.entity()).executes(ctx -> {
                    var p=ctx.getSource().getPlayerOrException();
                    var entity=EntityArgument.getEntity(ctx,"pnj");
                    if(!(entity instanceof EasyNPC<?> npc) || entity.level()!=p.level() || p.distanceToSqr(entity)>25.0 ||
                        !Level.OVERWORLD.equals(p.level().dimension())) {
                        ctx.getSource().sendFailure(Component.literal("Choisis un Easy NPC dans l'Overworld à moins de 5 blocs.")); return 0;
                    }
                    if(entity.getPersistentData().getBoolean("paidquests_aldric") || entity.getPersistentData().getBoolean("paidclaims_merchant")) {
                        ctx.getSource().sendFailure(Component.literal("Ce PNJ est réservé à Aldric ou à PaidClaims.")); return 0;
                    }
                    var dialogs=npc.getEasyNPCDialogData();
                    var events=npc.getEasyNPCActionEventData();
                    if(dialogs==null || events==null) return 0;
                    for(var q:DailyCatalog.OFFERS) if(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft",q.item()))==Items.AIR) {
                        ctx.getSource().sendFailure(Component.literal("Objet quotidien absent : "+q.item())); return 0;
                    }
                    var data=new DialogDataSet(DialogType.CUSTOM);
                    // Five menus show exact tier rewards. One shared template per offer,
                    // not one per act, so 225 offers need only 230 total dialogs.
                    // Easy NPC 7.22.2 serializes buttons in Set iteration order and reloads
                    // into a LinkedHashSet. Preserve insertion order; Set.of is unordered.
                    for(int tier=1;tier<=5;tier++) {
                        data.addDialog(new DialogDataEntry(menu(tier),"Missions du jour",
                            "J'ai trois missions pour toi aujourd'hui. Choisis une difficulté.\n\n"+
                            "Facile : "+DailyCatalog.reward(tier,0)+" crédits\nNormale : "+DailyCatalog.reward(tier,1)+" crédits\nDifficile : "+DailyCatalog.reward(tier,2)+" crédits\n\nLivraison avant minuit.",
                            new LinkedHashSet<>(List.of(action("Facile","pqd_easy_"+tier,"daily_select 0"),action("Normale","pqd_normal_"+tier,"daily_select 1"),
                                action("Difficile","pqd_hard_"+tier,"daily_select 2"),new DialogButtonEntry("À plus tard",DialogButtonType.CLOSE)))));
                    }
                    for(var q:DailyCatalog.OFFERS) {
                            String key=label(q.id());
                            data.addDialog(new DialogDataEntry(key,"Mission — "+DailyCatalog.NAMES[q.difficulty()]+" / "+q.region().label(),
                                "J'aurais besoin de "+q.count()+" "+q.label().toLowerCase(Locale.ROOT)+".\n\n"+
                                "Récompense selon ton acte (menu des missions).\nAccepte puis apporte-moi les ressources avant minuit.",
                                new LinkedHashSet<>(List.of(action("Accepter",key+"_accept","daily_accept "+q.id()),
                                    action("Livrer",key+"_deliver","daily_deliver "+q.id()),
                                    new DialogButtonEntry("Revenir plus tard",DialogButtonType.CLOSE)))));
                    }
                    var interaction=new ActionDataSet();
                    interaction.add(new ActionDataEntry(ActionDataType.CUSTOM,"paidquests:daily_open"));
                    var eventSet=new ActionEventSet();
                    eventSet.setActionEvent(ActionEventType.ON_INTERACTION,interaction);
                    dialogs.setDialogDataSet(data); events.setActionEventSet(eventSet);
                    entity.getPersistentData().putBoolean(NPC_TAG,true);
                    SESSIONS.clear(); // old button sessions are invalid after setup
                    ctx.getSource().sendSuccess(() -> Component.literal("PNJ quotidien configuré : "+DailyCatalog.OFFERS.size()+" missions, 3 par joueur et par jour."),false);
                    return 1;
                })))
            .then(Commands.literal("admin").requires(src -> src.hasPermission(2))
                .then(Commands.literal("nextday").executes(ctx -> {
                    var src=ctx.getSource(); var c=clock(src.getServer());
                    if(!testAllowed(src)) return 0;
                    try {
                        long day=c.nextDay();
                        SESSIONS.clear();
                        for(var p:src.getServer().getPlayerList().getPlayers()) sync(p,true);
                        src.sendSuccess(() -> Component.literal("Journée de test suivante : "+LocalDate.ofEpochDay(day)+". Toutes les missions précédentes ont expiré."),true);
                        return 1;
                    } catch(java.io.IOException ex) {
                        LOG.error("Could not save daily test clock",ex);
                        src.sendFailure(Component.literal("Impossible d'enregistrer la journée de test.")); return 0;
                    }
                }))
                .then(Commands.literal("realtime").executes(ctx -> {
                    var src=ctx.getSource(); var c=clock(src.getServer());
                    if(!testAllowed(src)) return 0;
                    try {
                        long date=c.realtime();
                        // Logical day and all existing sessions/player states remain
                        // unchanged. No reroll, no payment, no expiration.
                        src.sendSuccess(() -> Component.literal("Date quotidienne réelle : "+LocalDate.ofEpochDay(date)+
                            ". Missions, acceptations et validations conservées."),true);
                        return 1;
                    } catch(java.io.IOException ex) {
                        LOG.error("Could not save real-time daily display",ex);
                        src.sendFailure(Component.literal("Impossible d'enregistrer la date réelle. Aucune mission modifiée.")); return 0;
                    }
                })));
    }
    private static boolean testAllowed(CommandSourceStack src) {
        var c=clock(src.getServer());
        if(c.enabled && !c.locked()) return true;
        src.sendFailure(Component.literal("Mode test désactivé : config/paidquests-test.properties (enabled=true), puis redémarrage du serveur de test."));
        return false;
    }
    static LiteralArgumentBuilder<CommandSourceStack> adminCommands() {
        return Commands.literal("admin").requires(src -> src.hasPermission(2))
            .then(Commands.literal("story")
                .then(Commands.literal("reset").then(Commands.argument("joueur",EntityArgument.player()).executes(ctx ->
                    story(ctx.getSource(),EntityArgument.getPlayer(ctx,"joueur"),0))))
                .then(Commands.literal("set").then(Commands.argument("joueur",EntityArgument.player())
                    .then(Commands.argument("terminees",IntegerArgumentType.integer(0,100)).executes(ctx ->
                        story(ctx.getSource(),EntityArgument.getPlayer(ctx,"joueur"),IntegerArgumentType.getInteger(ctx,"terminees")))))));
    }
    private static int story(CommandSourceStack src,ServerPlayer p,int n) {
        if(!testAllowed(src)) return 0;
        PaidQuests.setStoryForTest(p,n);
        src.sendSuccess(() -> Component.literal(p.getName().getString()+" : "+n+"/100 quêtes principales terminées (aucun crédit versé). Les missions quotidiennes du jour conservent leur acte."),true);
        return 1;
    }
}
