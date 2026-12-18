package fr.kuramo.paidquests;

import com.majorbonghits.moderncompanions.core.ModItems;
import com.majorbonghits.moderncompanions.currency.CurrencyService;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.bus.api.EventPriority;
import de.markusbordihn.easynpc.api.action.ActionRegistry;
import de.markusbordihn.easynpc.entity.easynpc.EasyNPC;
import de.markusbordihn.easynpc.data.action.*;
import de.markusbordihn.easynpc.data.dialog.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Mod(PaidQuests.ID)
public final class PaidQuests {
    public static final String ID = "paidquests";
    private static final Logger LOG = LoggerFactory.getLogger(ID);
    private static final String NPC_TAG = "paidquests_aldric";
    private static final String PROGRESS = "paidquests_completed";
    private static final String ACT_TWO_END_DIALOG = "pq_act2_end";
    private static final String ACT_THREE_END_DIALOG = "pq_act3_end";
    private static final String ACT_FOUR_END_DIALOG = "pq_act4_end";
    private static final String ACT_FIVE_END_DIALOG = "pq_act5_end";
    private static final String POST_GAME_DIALOG = "pq_post_game";
    private static final String ACT_TWO_EPILOGUE_SEEN = "paidquests_act2_epilogue_seen";
    private static final String ACT_THREE_EPILOGUE_SEEN = "paidquests_act3_epilogue_seen";
    private static final String ACT_FOUR_EPILOGUE_SEEN = "paidquests_act4_epilogue_seen";
    private static final String ACT_FIVE_EPILOGUE_SEEN = "paidquests_act5_epilogue_seen";
    private static final String CHOICE_DIALOG = "pq_act1_choice";
    private static final String ACT_ONE_CHOICE = "paidquests_act1_choice";
    private static final String LEGACY_EQUIPPED_TITLE = "paidquests_title_act1_equipped";
    private static final String EQUIPPED_TITLE_ID = "paidquests_equipped_title_id";
    private static final String ACT_FOUR_END_LORE =
        "Tu as vaincu le gardien du Néant... Je peine encore à y croire. Ces reliques racontent une histoire bien différente de celle que j'imaginais. Les Anciens avaient conquis les dimensions, maîtrisé leurs ressources et repoussé les limites de leur propre existence. Pourtant, malgré toute leur puissance, leur civilisation s'est éteinte. Je comprends désormais leur erreur. Ils recherchaient toujours davantage de pouvoir, sans jamais prendre le temps de préserver ce qu'ils avaient découvert. Nous ne devons pas répéter leurs erreurs. Il nous reste une dernière tâche.";
    private static final String ACT_FIVE_END_LORE =
        "C'est donc ici que s'achève notre voyage... Je me souviens encore du jour où je t'ai demandé quelques bûches de chêne. Jamais je n'aurais imaginé que cette rencontre nous conduirait aussi loin. Tu as traversé les océans, exploré les profondeurs, affronté les flammes du Nether et vaincu le gardien du Néant. Grâce à toi, les découvertes des Anciens ne tomberont plus dans l'oubli. Mes compagnons pourront enfin reposer en paix, et mon travail sera transmis aux générations futures. Tu n'es plus le simple voyageur que j'ai rencontré autrefois. Tu es désormais une légende de ce monde. Merci, mon ami. Que tes prochaines aventures soient encore plus grandes que celle que nous venons de vivre.";
    private static final String POST_GAME_LORE =
        "Ah, mon vieil ami ! Quel plaisir de te revoir. Ma collection est complète et mes recherches sont enfin terminées. Je n'ai plus rien à te demander, mais sache que tu seras toujours le bienvenu auprès de mon campement. Il reste encore tant de choses à découvrir dans ce monde. Va, écris ta propre histoire.";
    private static final String ACT_THREE_END_LORE =
        "De la Netherite... Après toutes ces années, je tiens enfin ce métal entre mes mains. Mes compagnons auraient été fiers de toi. Mais mes recherches ont révélé quelque chose de plus troublant. Le Nether n'était qu'une étape dans le voyage des Anciens. Ils cherchaient à atteindre un monde situé au-delà de tout ce que nous connaissons. Un royaume suspendu dans le vide, sans soleil ni horizon. L'End. Je crois que nous approchons enfin de la vérité.";
    private static final String ACT_TWO_END_LORE =
        "Incroyable... Ces éclats d'écho et cette étrange boussole confirment mes soupçons. Les Anciens n'ont pas simplement disparu. Ils ont cherché à quitter ce monde. Leurs recherches les ont conduits vers une dimension de feu, un royaume où les lois de notre monde ne semblent plus s'appliquer. Le Nether. J'y ai déjà pénétré autrefois, mais je n'ai jamais osé m'aventurer suffisamment loin. Peut-être réussiras-tu là où j'ai échoué.";
    private static final String ACT_ONE_END_LORE =
        "Regarde tout ce que nous avons accompli ! Grâce à toi, je dispose enfin du matériel nécessaire pour reprendre mes recherches. Mais ce monde renferme bien plus que du bois, de la pierre et quelques minerais. Avant mon accident, j'avais découvert des traces d'une civilisation ancienne. Des bâtisseurs capables de voyager entre les dimensions. Il est temps de reprendre leur piste. Repose-toi, mon ami, notre aventure ne fait que commencer.";


    public PaidQuests(IEventBus modBus) {
        modBus.addListener(TitleSync::register);
        modBus.addListener(DailySync::register);
        DailyQuests.register();
        ActionRegistry.register(ResourceLocation.fromNamespaceAndPath(ID, "open"), (entry, npc, player, args) -> {
            dispatch(player, () -> openCurrent(npc, player));
        });
        // Preserve the historic Act 2 action ID for existing NPC data.
        ActionRegistry.register(ResourceLocation.fromNamespaceAndPath(ID, "act2_continue"), (entry, npc, player, args) -> {
            dispatch(player, () -> acknowledgeStory(npc, player, QuestCatalog.ACT_TWO_END));
        });
        ActionRegistry.register(ResourceLocation.fromNamespaceAndPath(ID, "continue_story"), (entry, npc, player, args) -> {
            if (args.size() != 1) return;
            final int end;
            try { end = Integer.parseInt(args.getFirst()); }
            catch (NumberFormatException ignored) { return; }
            dispatch(player, () -> acknowledgeStory(npc, player, end));
        });
        ActionRegistry.register(ResourceLocation.fromNamespaceAndPath(ID, "deliver"), (entry, npc, player, args) -> {
            if (args.size() != 1) return;
            final int requested;
            try { requested = Integer.parseInt(args.getFirst()); }
            catch (NumberFormatException ignored) { return; }
            dispatch(player, () -> deliver(npc, player, requested));
        });
        ActionRegistry.register(ResourceLocation.fromNamespaceAndPath(ID, "choose"), (entry, npc, player, args) -> {
            if (args.size() != 1) return;
            final int choice;
            try { choice = Integer.parseInt(args.getFirst()); }
            catch (NumberFormatException ignored) { return; }
            dispatch(player, () -> chooseActOneReward(npc, player, choice));
        });
        NeoForge.EVENT_BUS.addListener(PaidQuests::commands);
        NeoForge.EVENT_BUS.addListener(PaidQuests::onClone);
        NeoForge.EVENT_BUS.addListener(PaidQuests::onLogin);
        NeoForge.EVENT_BUS.addListener(PaidQuests::onLogout);
        NeoForge.EVENT_BUS.addListener(PaidQuests::onRespawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PaidQuests::onTabListName);
        NeoForge.EVENT_BUS.addListener(DimensionGate::onTravel);
        NeoForge.EVENT_BUS.addListener(DimensionGate::onTick);
        LOG.info("PaidQuests 1.0.0: 100 story quests and 225 daily offers in three dimensions.");
    }

    static void dispatch(ServerPlayer p, Runnable operation) {
        if (p == null || p.getServer() == null) return;
        var server = p.getServer();
        if (server.isSameThread()) operation.run();
        else server.execute(() -> {
            if (server.getPlayerList().getPlayer(p.getUUID()) == p) operation.run();
        });
    }

    static int completed(ServerPlayer p) {
        return p.getPersistentData().getInt(PROGRESS);
    }

    /** Progress is serialized with the player's inventory in the same player save.
        Copy on respawn as well as End-return clones, not on team changes. */
    private static void onClone(PlayerEvent.Clone event) {
        var oldPlayer = event.getOriginal();
        var newPlayer = event.getEntity();
        if (newPlayer instanceof ServerPlayer player) {
            player.getPersistentData().putInt(PROGRESS, oldPlayer.getPersistentData().getInt(PROGRESS));
            player.getPersistentData().putInt(ACT_ONE_CHOICE, oldPlayer.getPersistentData().getInt(ACT_ONE_CHOICE));
            for (String flag : List.of(ACT_TWO_EPILOGUE_SEEN, ACT_THREE_EPILOGUE_SEEN,
                ACT_FOUR_EPILOGUE_SEEN, ACT_FIVE_EPILOGUE_SEEN)) {
                player.getPersistentData().putBoolean(flag, oldPlayer.getPersistentData().getBoolean(flag));
            }
            player.getPersistentData().putBoolean(LEGACY_EQUIPPED_TITLE, oldPlayer.getPersistentData().getBoolean(LEGACY_EQUIPPED_TITLE));
            if (oldPlayer.getPersistentData().contains(EQUIPPED_TITLE_ID))
                player.getPersistentData().putInt(EQUIPPED_TITLE_ID, oldPlayer.getPersistentData().getInt(EQUIPPED_TITLE_ID));
        }
    }

    /** Called only by OP commands on an explicitly enabled test server. No payouts. */
    static void setStoryForTest(ServerPlayer p, int n) {
        if (n < 0 || n > 100) throw new IllegalArgumentException("story progress");
        var data = p.getPersistentData();
        int oldTitle = equipped(p);
        data.putInt(PROGRESS, n);
        data.putInt(ACT_ONE_CHOICE, n >= 20 ? 1 : 0);
        for (int end : new int[]{40,60,80,100}) data.putBoolean(storyFlag(end), n >= end);
        var title = TitleCatalog.fromId(oldTitle);
        int id = title != null && title.unlocked(n) ? oldTitle : 0;
        data.putInt(EQUIPPED_TITLE_ID,id);
        data.putBoolean(LEGACY_EQUIPPED_TITLE,id == 1);
        p.refreshTabListName();
        TitleSync.broadcast(p,id);
    }

    private static int equipped(ServerPlayer p) {
        var data = p.getPersistentData();
        return TitleCatalog.migrate(completed(p), data.contains(EQUIPPED_TITLE_ID),
            data.getInt(EQUIPPED_TITLE_ID), data.getBoolean(LEGACY_EQUIPPED_TITLE));
    }

    private static Component titlePrefix(TitleCatalog title) {
        return Component.literal("[" + title.displayName() + "] ")
            .withStyle(ChatFormatting.getByName(title.colorName()));
    }

    private static void onTabListName(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var title = TitleCatalog.fromId(equipped(player));
        if (title == null) return;
        // Keep an existing custom tab name if another mod provided one.
        Component base = event.getDisplayName();
        if (base == null) base = PlayerTeam.formatNameForTeam(player.getTeam(), player.getName());
        event.setDisplayName(Component.empty().append(titlePrefix(title)).append(base.copy()));
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getServer() == null) return;
        player.refreshTabListName();
        TitleSync.broadcast(player, equipped(player));
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.getServer() == null) return;
        p.refreshTabListName();
        // A newly connected client needs states for all online players. Other clients
        // need only the newcomer. No client can request arbitrary title ownership.
        for (ServerPlayer other : p.getServer().getPlayerList().getPlayers()) {
            TitleSync.send(p, other, equipped(other));
            if (other != p) TitleSync.send(other, p, equipped(p));
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.getServer() == null) return;
        for (ServerPlayer other : p.getServer().getPlayerList().getPlayers()) {
            if (other != p) TitleSync.send(other, p, 0);
        }
    }

    private static boolean validNpc(EasyNPC<?> npc, ServerPlayer p) {
        if (p == null || npc == null || p.getServer() == null) return false;
        var entity = npc.getEntity();
        return entity != null && entity.isAlive() && entity.level() == p.level()
            && Level.OVERWORLD.equals(p.level().dimension())
            && entity.getPersistentData().getBoolean(NPC_TAG)
            && p.isAlive() && !p.isSpectator() && p.distanceToSqr(entity) <= 25.0;
    }

    private static void say(ServerPlayer p, String message) {
        p.sendSystemMessage(Component.literal("Aldric : " + message));
    }

    private static String label(int questId) { return "pq_" + questId; }

    private static void openCurrent(EasyNPC<?> npc, ServerPlayer p) {
        if (!validNpc(npc, p)) return;
        int n = completed(p);
        if (n < 0 || n > QuestCatalog.QUESTS.size()) {
            say(p, "Progression incompatible avec cette version. Contacte un administrateur.");
            return;
        }
        var dialogs = npc.getEasyNPCDialogData();
        if (dialogs == null) return;
        String flag = storyFlag(n);
        String key;
        if (QuestCatalog.canChooseActOne(n, p.getPersistentData().getInt(ACT_ONE_CHOICE))) key = CHOICE_DIALOG;
        else if (flag != null && QuestRequirements.needsStory(n, n, p.getPersistentData().getBoolean(flag))) {
            key = switch (n) {
                case QuestCatalog.ACT_TWO_END -> ACT_TWO_END_DIALOG;
                case QuestCatalog.ACT_THREE_END -> ACT_THREE_END_DIALOG;
                case QuestCatalog.ACT_FOUR_END -> ACT_FOUR_END_DIALOG;
                case QuestCatalog.ACT_FIVE_END -> ACT_FIVE_END_DIALOG;
                default -> throw new IllegalStateException("Unknown story endpoint");
            };
        } else key = n == QuestCatalog.QUESTS.size() ? POST_GAME_DIALOG : label(n + 1);
        UUID dialog = dialogs.getDialogId(key);
        if (dialog == null) {
            say(p, "Mes quêtes doivent être reconfigurées par un administrateur.");
            return;
        }
        dialogs.openDialog(p, dialog);
    }

    private static String storyFlag(int end) {
        return switch (end) {
            case QuestCatalog.ACT_TWO_END -> ACT_TWO_EPILOGUE_SEEN;
            case QuestCatalog.ACT_THREE_END -> ACT_THREE_EPILOGUE_SEEN;
            case QuestCatalog.ACT_FOUR_END -> ACT_FOUR_EPILOGUE_SEEN;
            case QuestCatalog.ACT_FIVE_END -> ACT_FIVE_EPILOGUE_SEEN;
            default -> null;
        };
    }

    /** Story acknowledgement only: no reward, title, access or quest is granted here. */
    private static void acknowledgeStory(EasyNPC<?> npc, ServerPlayer p, int end) {
        String flag = storyFlag(end);
        if (flag == null || !validNpc(npc, p) || !QuestRequirements.needsStory(completed(p), end,
            p.getPersistentData().getBoolean(flag))) return;
        p.getPersistentData().putBoolean(flag, true);
        say(p, switch (end) {
            case QuestCatalog.ACT_TWO_END -> "Parle-moi à nouveau pour découvrir les Offrandes Infernales.";
            case QuestCatalog.ACT_THREE_END -> "Parle-moi à nouveau pour découvrir les Reliques du Néant.";
            case QuestCatalog.ACT_FOUR_END -> "Parle-moi à nouveau pour préparer notre Collection Légendaire.";
            default -> "Merci, mon ami. Tu seras toujours le bienvenu auprès de mon campement.";
        });
    }

    /** Do not destroy stored contents or hidden/unrolled loot along with an item. */
    static boolean emptyContainer(ItemStack stack) {
        return !stack.has(DataComponents.CONTAINER_LOOT) && !stack.has(DataComponents.BLOCK_ENTITY_DATA)
            && stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().findAny().isEmpty();
    }

    private static boolean eligibleStack(int quest, Item item, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (quest == 34) return stack.has(DataComponents.JUKEBOX_PLAYABLE);
        if (quest == 72) return QuestRequirements.acceptsShulker(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
            && emptyContainer(stack);
        if (!stack.is(item)) return false;
        if (quest == 9) return BackpackGuard.isUnusedBaseBackpack(stack);
        if (quest == 24 || quest == 51 || quest == 76) {
            var potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (!potion.customEffects().isEmpty()) return false;
            return switch (quest) {
                case 24 -> potion.is(Potions.WATER);
                case 51 -> potion.is(Potions.FIRE_RESISTANCE);
                default -> potion.is(Potions.SLOW_FALLING);
            };
        }
        if (quest == 75) {
            var fireworks = stack.get(DataComponents.FIREWORKS);
            return fireworks != null && fireworks.flightDuration() == 3;
        }
        if (quest == 88) return !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
        // Iron Furnaces 4.3.2 changes CUSTOM_NAME in ItemMillionFurnace.appendHoverText.
        // Ignore only that cosmetic component, on copies: every other component is
        // still compared with the pristine registered item, and containers must be empty.
        if (quest == 99) {
            if (!emptyContainer(stack)) return false;
            ItemStack candidate = stack.copy();
            ItemStack pristine = new ItemStack(item);
            candidate.remove(DataComponents.CUSTOM_NAME);
            pristine.remove(DataComponents.CUSTOM_NAME);
            return ItemStack.isSameItemSameComponents(candidate, pristine);
        }
        return true;
    }

    /** Resolve exactly one registered item, preferring the ID supplied by the administrator. */
    private static Item resolveItem(QuestRequirements.Need need) {
        for (String id : QuestRequirements.candidateIds(need)) {
            var key = ResourceLocation.tryParse(id);
            if (key == null) continue;
            var item = BuiltInRegistries.ITEM.get(key);
            if (item != Items.AIR) return item;
        }
        return Items.AIR;
    }

    private static void deliver(EasyNPC<?> npc, ServerPlayer p, int requested) {
        if (!validNpc(npc, p)) return;
        if (p.isCreative()) {
            say(p, "La livraison doit être effectuée en mode Survie.");
            return;
        }
        int previous = completed(p);
        if (!QuestCatalog.canDeliver(previous, requested, p.getPersistentData().getInt(ACT_ONE_CHOICE))) {
            say(p, "Cette quête n'est plus disponible ou n'est pas encore débloquée.");
            return;
        }
        var q = QuestCatalog.get(requested);
        var needs = QuestRequirements.forQuest(q);
        List<Item> requiredItems = new ArrayList<>();
        for (var need : needs) {
            var item = requested == 34 ? Items.AIR : resolveItem(need);
            if (requested != 34 && item == Items.AIR) {
                say(p, "L'objet demandé n'est pas configuré ou disponible. Contacte un administrateur. Rien n'a été retiré.");
                return;
            }
            requiredItems.add(item);
        }
        var inventory = p.getInventory();
        // Only main inventory + hotbar: no armour, offhand, containers, curios or backpacks.
        List<ItemStack> original = new ArrayList<>();
        List<ItemStack> staged = new ArrayList<>();
        for (ItemStack stack : inventory.items) {
            original.add(stack.copy());
            staged.add(stack.copy());
        }
        int[] counts = staged.stream().mapToInt(ItemStack::getCount).toArray();
        int[] requiredCounts = needs.stream().mapToInt(QuestRequirements.Need::count).toArray();
        var plan = ResourcePlan.allocate(counts, requiredCounts,
            (requirement, slot) -> eligibleStack(requested, requiredItems.get(requirement), staged.get(slot)));
        if (!plan.complete()) {
            var missing = new ArrayList<String>();
            for (var shortage : plan.missing()) {
                missing.add(shortage.count() + " " + needs.get(shortage.requirementIndex()).label());
            }
            say(p, "Il manque " + String.join(" et ", missing) + ". Rien n'a été retiré.");
            return;
        }
        for (int i = 0; i < staged.size(); i++) if (plan.take()[i] > 0) staged.get(i).shrink(plan.take()[i]);
        if (!CurrencyService.enabled()) {
            say(p, "La monnaie est désactivée. Livraison annulée.");
            return;
        }
        // Physical money only. Read actual values from the installed mod/config.
        List<ItemStack> coins = List.of(new ItemStack(ModItems.GOLD_STACK.get()),
            new ItemStack(ModItems.STACK.get()), new ItemStack(ModItems.DOLLAR.get()),
            new ItemStack(ModItems.GOLD.get()), new ItemStack(ModItems.SILVER.get()),
            new ItemStack(ModItems.COPPER.get()), new ItemStack(ModItems.TIN.get()));
        long[] values = coins.stream().mapToLong(CurrencyService::unitValue).toArray();
        int reward = QuestCatalog.rewardFor(q);
        int[] amounts = PayoutPlan.exact(reward, values);
        if (amounts == null) {
            say(p, "Le serveur ne permet pas de rendre exactement cette récompense. Rien n'a été retiré.");
            LOG.warn("Cannot represent reward {} with configured Modern Companions denominations.", reward);
            return;
        }
        for (int i = 0; i < amounts.length; i++) {
            if (!insert(staged, coins.get(i), amounts[i])) {
                say(p, "Libère de la place dans ton inventaire avant de livrer les ressources. Rien n'a été retiré.");
                return;
            }
        }
        // Commit goods removal + reward + quest progress on the server thread.
        // No dropping coins, no card requirement, no commands that credit arbitrary amounts.
        try {
            for (int i = 0; i < staged.size(); i++) inventory.setItem(i, staged.get(i));
            p.getPersistentData().putInt(PROGRESS, requested);
            inventory.setChanged();
        } catch (RuntimeException ex) {
            for (int i = 0; i < original.size(); i++) inventory.setItem(i, original.get(i));
            p.getPersistentData().putInt(PROGRESS, previous);
            inventory.setChanged();
            LOG.error("Quest transaction rolled back for {}", p.getUUID(), ex);
            say(p, "La livraison a échoué. Les ressources et la progression ont été restaurées.");
            return;
        }
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        LOG.info("Player {} completed quest {} for {} physical credits.", p.getUUID(), requested, reward);
        say(p, q.thanks());
        say(p, "Quête " + requested + " validée ! +" + q.credits() + " crédits.");
        if (requested == QuestCatalog.ACT_ONE_END) {
            say(p, "Acte 1 terminé ! +" + QuestCatalog.ACT_ONE_BONUS + " crédits bonus.");
            say(p, "Titre débloqué : " + QuestCatalog.ACT_ONE_TITLE + ". Utilise /paidquests title equip pour l'afficher.");
            say(p, "Reviens me parler pour choisir ta récompense finale.");
        } else if (requested == QuestCatalog.ACT_TWO_END) {
            say(p, "Acte 2 terminé ! +" + QuestCatalog.ACT_TWO_BONUS + " crédits bonus.");
            say(p, "Titre débloqué : " + QuestCatalog.ACT_TWO_TITLE + ".");
            say(p, "Tu as désormais accès au Nether de façon permanente ! Reviens me parler pour la fin de l'acte.");
        } else if (requested == QuestCatalog.ACT_THREE_END) {
            say(p, "Acte 3 terminé ! +" + QuestCatalog.ACT_THREE_BONUS + " crédits bonus.");
            say(p, "Titre débloqué : " + QuestCatalog.ACT_THREE_TITLE + ".");
            say(p, "Tu as désormais accès à l'End de façon permanente ! Reviens me parler pour la fin de l'acte.");
        } else if (requested == QuestCatalog.ACT_FOUR_END) {
            say(p, "Acte 4 terminé ! +" + QuestCatalog.ACT_FOUR_BONUS + " crédits bonus.");
            say(p, "Titre débloqué : " + QuestCatalog.ACT_FOUR_TITLE + ". Reviens me parler, mon ami.");
        } else if (requested == QuestCatalog.ACT_FIVE_END) {
            say(p, "Acte 5 terminé ! +" + QuestCatalog.ACT_FIVE_BONUS + " crédits bonus.");
            say(p, "Titre débloqué : " + QuestCatalog.ACT_FIVE_TITLE + ".");
            say(p, "Nos 100 quêtes sont terminées. Reviens me parler une dernière fois de notre aventure.");
        } else {
            say(p, "Parle-moi à nouveau pour découvrir la prochaine quête.");
        }
    }

    private static void chooseActOneReward(EasyNPC<?> npc, ServerPlayer p, int choice) {
        if (!validNpc(npc, p) || p.isCreative()) return;
        var data = p.getPersistentData();
        if (!QuestCatalog.canChooseActOne(completed(p), data.getInt(ACT_ONE_CHOICE)) || (choice != 1 && choice != 2)) {
            say(p, "Cette récompense n'est plus disponible ou l'acte n'est pas terminé.");
            return;
        }
        var inventory = p.getInventory();
        List<ItemStack> original = new ArrayList<>();
        List<ItemStack> staged = new ArrayList<>();
        for (ItemStack stack : inventory.items) {
            original.add(stack.copy());
            staged.add(stack.copy());
        }
        ItemStack food = new ItemStack(choice == 1 ? Items.COOKED_BEEF : Items.GOLDEN_APPLE);
        int count = choice == 1 ? 30 : 3;
        if (!insert(staged, food, count)) {
            say(p, "Libère de la place dans ton inventaire. Ton choix reste disponible.");
            return;
        }
        try {
            for (int i = 0; i < staged.size(); i++) inventory.setItem(i, staged.get(i));
            data.putInt(ACT_ONE_CHOICE, choice);
            inventory.setChanged();
        } catch (RuntimeException ex) {
            for (int i = 0; i < original.size(); i++) inventory.setItem(i, original.get(i));
            data.putInt(ACT_ONE_CHOICE, 0);
            inventory.setChanged();
            LOG.error("Act 1 choice rolled back for {}", p.getUUID(), ex);
            say(p, "La récompense n'a pas été remise. Tu peux réessayer.");
            return;
        }
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        LOG.info("Player {} claimed Act 1 choice {}.", p.getUUID(), choice);
        say(p, "Voici " + (choice == 1 ? "30 steaks" : "3 pommes dorées") + ". Que la route te soit favorable !");
    }

    private static int setTitle(ServerPlayer player, TitleCatalog title) {
        if (title != null && !title.unlocked(completed(player))) {
            player.sendSystemMessage(Component.literal("Tu n'as pas encore débloqué ce titre."));
            return 0;
        }
        int id = title == null ? 0 : title.id();
        player.getPersistentData().putInt(EQUIPPED_TITLE_ID, id);
        // Keep the old flag consistent too, but the ID is authoritative.
        player.getPersistentData().putBoolean(LEGACY_EQUIPPED_TITLE, id == 1);
        TitleSync.broadcast(player, equipped(player));
        player.refreshTabListName();
        player.sendSystemMessage(Component.literal(title == null ? "Titre masqué." : "Titre équipé : " + title.displayName()));
        return 1;
    }

    private static int equipNewest(ServerPlayer player) {
        TitleCatalog title = TitleCatalog.newest(completed(player));
        if (title == null) {
            player.sendSystemMessage(Component.literal("Termine l'acte 1 pour débloquer ton premier titre."));
            return 0;
        }
        return setTitle(player, title);
    }

    /** Stage merges first, then empty slots, never editing the live inventory. */
    static boolean insert(List<ItemStack> slots, ItemStack coin, int left) {
        for (ItemStack stack : slots) {
            if (left == 0) return true;
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, coin)) {
                int amount = Math.min(left, Math.max(0, stack.getMaxStackSize() - stack.getCount()));
                stack.grow(amount);
                left -= amount;
            }
        }
        for (int i = 0; i < slots.size() && left > 0; i++) {
            if (slots.get(i).isEmpty()) {
                int amount = Math.min(left, coin.getMaxStackSize());
                slots.set(i, coin.copyWithCount(amount));
                left -= amount;
            }
        }
        return left == 0;
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("paidquests")
            .then(DailyQuests.commands())
            .then(DailyQuests.adminCommands())
            .then(Commands.literal("status").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                int n = completed(p);
                ctx.getSource().sendSuccess(() -> Component.literal("Aldric : " + n + "/100 quêtes terminées (" + QuestCatalog.QUESTS.size() + " disponibles)."), false);
                ctx.getSource().sendSuccess(() -> Component.literal("Nether : " + (n >= DimensionPolicy.NETHER_AT ? "débloqué" : "verrouillé jusqu'à la quête 40")
                    + " | End : " + (n >= DimensionPolicy.END_AT ? "débloqué" : "verrouillé jusqu'à la quête 60") + "."), false);
                if (QuestCatalog.titleUnlocked(n)) {
                    String choice = p.getPersistentData().getInt(ACT_ONE_CHOICE) == 0 ? "à récupérer chez Aldric" : "récupérée";
                    ctx.getSource().sendSuccess(() -> Component.literal("Acte 1 terminé. Récompense au choix : " + choice + "."), false);
                }
                var title = TitleCatalog.fromId(equipped(p));
                ctx.getSource().sendSuccess(() -> Component.literal("Titre affiché : " + (title == null ? "aucun" : title.displayName()) + "."), false);
                return 1;
            }))
            .then(Commands.literal("title")
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    for (TitleCatalog title : TitleCatalog.values()) {
                        String state = !title.unlocked(completed(p)) ? "verrouillé"
                            : equipped(p) == title.id() ? "équipé" : "débloqué";
                        p.sendSystemMessage(Component.literal(title.displayName() + " — " + state
                            + " (/paidquests title equip " + title.commandName() + ")"));
                    }
                    p.sendSystemMessage(Component.literal("/paidquests title hide pour masquer le titre."));
                    return 1;
                })
                .then(Commands.literal("equip")
                    .executes(ctx -> equipNewest(ctx.getSource().getPlayerOrException()))
                    .then(Commands.literal("aventurier").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), TitleCatalog.ADVENTURIER)))
                    .then(Commands.literal("chercheur").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), TitleCatalog.CHERCHEUR)))
                    .then(Commands.literal("marcheur").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), TitleCatalog.MARCHEUR)))
                    .then(Commands.literal("conquerant").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), TitleCatalog.CONQUERANT)))
                    .then(Commands.literal("heritier").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), TitleCatalog.HERITIER))))
                .then(Commands.literal("hide").executes(ctx -> setTitle(ctx.getSource().getPlayerOrException(), null))))
            .then(Commands.literal("setup").requires(src -> src.hasPermission(2))
                .then(Commands.argument("pnj", EntityArgument.entity()).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var entity = EntityArgument.getEntity(ctx, "pnj");
                    if (!(entity instanceof EasyNPC<?> npc) || p.distanceToSqr(entity) > 25.0
                        || !Level.OVERWORLD.equals(p.level().dimension())) {
                        ctx.getSource().sendFailure(Component.literal("PNJ Easy NPC introuvable, trop éloigné ou hors Overworld."));
                        return 0;
                    }
                    if (entity.getPersistentData().getBoolean(DailyQuests.NPC_TAG)) {
                        ctx.getSource().sendFailure(Component.literal("Ce PNJ est réservé aux missions quotidiennes."));
                        return 0;
                    }
                    if (entity.getPersistentData().getBoolean("paidclaims_merchant")) {
                        ctx.getSource().sendFailure(Component.literal("Ce PNJ est réservé au marchand PaidClaims. Crée un autre PNJ."));
                        return 0;
                    }
                    var dialogs = npc.getEasyNPCDialogData();
                    var events = npc.getEasyNPCActionEventData();
                    if (dialogs == null || events == null) return 0;
                    // Validate all exact item IDs before replacing the NPC's dataset.
                    // The Q34 sentinel is the sole exception: any jukebox-playable item qualifies.
                    for (var q : QuestCatalog.QUESTS) {
                        if (q.id() == 34) continue;
                        for (var need : QuestRequirements.forQuest(q)) {
                            var item = resolveItem(need);
                            if (item == Items.AIR) {
                                ctx.getSource().sendFailure(Component.literal("Objet manquant pour la quête " + q.id()
                                    + " : " + String.join(" ou ", QuestRequirements.candidateIds(need)) + ". Vérifie le mod installé."));
                                return 0;
                            }
                            if (q.id() == 79) {
                                String resolved = BuiltInRegistries.ITEM.getKey(item).toString();
                                ctx.getSource().sendSuccess(() -> Component.literal("Quête 79 : objet détecté " + resolved), false);
                            }
                        }
                    }
                    var dataset = new DialogDataSet(DialogType.CUSTOM);
                    for (var q : QuestCatalog.QUESTS) {
                        var action = new ActionDataSet();
                        action.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:deliver " + q.id()));
                        var deliver = new DialogButtonEntry("Livrer les ressources",
                            "pq_livrer_" + q.id(), DialogButtonType.ACTION, action);
                        var close = new DialogButtonEntry("Revenir plus tard", DialogButtonType.CLOSE);
                        String text = q.title() + "\n\n" + q.lore() + "\n\nObjectif : " + QuestRequirements.objective(q) +
                            "\nRécompense : " + q.credits() + " crédits." +
                            (q.id() == QuestCatalog.ACT_ONE_END ? "\nBonus de fin d'acte : 80 crédits, titre et récompense au choix."
                            : q.id() == QuestCatalog.ACT_TWO_END ? "\nBonus de fin d'acte : 150 crédits, titre et accès permanent au Nether."
                            : q.id() == QuestCatalog.ACT_THREE_END ? "\nBonus de fin d'acte : 300 crédits, titre et accès permanent à l'End."
                            : q.id() == QuestCatalog.ACT_FOUR_END ? "\nBonus de fin d'acte : 500 crédits et un titre."
                            : q.id() == QuestCatalog.ACT_FIVE_END ? "\nBonus de fin d'acte : 700 crédits et le dernier titre." : "");
                        dataset.addDialog(new DialogDataEntry(label(q.id()), "Aldric — " + q.id() + "/100", text, Set.of(deliver, close)));
                    }
                    var steaks = new ActionDataSet();
                    steaks.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:choose 1"));
                    var apples = new ActionDataSet();
                    apples.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:choose 2"));
                    dataset.addDialog(new DialogDataEntry(CHOICE_DIALOG, "Aldric — Fin de l'acte 1",
                        ACT_ONE_END_LORE + "\n\nTu as débloqué le titre " + QuestCatalog.ACT_ONE_TITLE +
                        ". Choisis l'une des deux récompenses :",
                        Set.of(new DialogButtonEntry("30 steaks", "pq_choice_steaks", DialogButtonType.ACTION, steaks),
                            new DialogButtonEntry("3 pommes dorées", "pq_choice_apples", DialogButtonType.ACTION, apples),
                            new DialogButtonEntry("Revenir plus tard", DialogButtonType.CLOSE))));
                    var continueActTwo = new ActionDataSet();
                    continueActTwo.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:act2_continue"));
                    dataset.addDialog(new DialogDataEntry(ACT_TWO_END_DIALOG, "Aldric — Fin de l'acte 2",
                        ACT_TWO_END_LORE + "\n\nTitre débloqué : " + QuestCatalog.ACT_TWO_TITLE +
                        ". Le Nether t'est désormais accessible.",
                        Set.of(new DialogButtonEntry("Continuer l'aventure", "pq_act2_continue", DialogButtonType.ACTION, continueActTwo),
                            new DialogButtonEntry("Revenir plus tard", DialogButtonType.CLOSE))));
                    for (int end : new int[]{QuestCatalog.ACT_THREE_END, QuestCatalog.ACT_FOUR_END, QuestCatalog.ACT_FIVE_END}) {
                        var next = new ActionDataSet();
                        next.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:continue_story " + end));
                        String key = end == QuestCatalog.ACT_THREE_END ? ACT_THREE_END_DIALOG
                            : end == QuestCatalog.ACT_FOUR_END ? ACT_FOUR_END_DIALOG : ACT_FIVE_END_DIALOG;
                        String text = end == QuestCatalog.ACT_THREE_END ? ACT_THREE_END_LORE + "\n\nTitre débloqué : "
                            + QuestCatalog.ACT_THREE_TITLE + ". L'End t'est désormais accessible."
                            : end == QuestCatalog.ACT_FOUR_END ? ACT_FOUR_END_LORE + "\n\nTitre débloqué : "
                            + QuestCatalog.ACT_FOUR_TITLE + "."
                            : ACT_FIVE_END_LORE + "\n\nTitre débloqué : " + QuestCatalog.ACT_FIVE_TITLE + ".";
                        dataset.addDialog(new DialogDataEntry(key, "Aldric — Fin de l'acte " + end / 20, text,
                            Set.of(new DialogButtonEntry(end == QuestCatalog.ACT_FIVE_END ? "Merci, Aldric" : "Continuer l'aventure",
                                "pq_story_" + end, DialogButtonType.ACTION, next),
                                new DialogButtonEntry("Revenir plus tard", DialogButtonType.CLOSE))));
                    }
                    dataset.addDialog(new DialogDataEntry(POST_GAME_DIALOG, "Aldric", POST_GAME_LORE,
                        Set.of(new DialogButtonEntry("À bientôt, Aldric", DialogButtonType.CLOSE))));
                    var interaction = new ActionDataSet();
                    interaction.add(new ActionDataEntry(ActionDataType.CUSTOM, "paidquests:open"));
                    var eventSet = new ActionEventSet();
                    eventSet.setActionEvent(ActionEventType.ON_INTERACTION, interaction);
                    dialogs.setDialogDataSet(dataset);
                    events.setActionEventSet(eventSet);
                    entity.getPersistentData().putBoolean(NPC_TAG, true);
                    ctx.getSource().sendSuccess(() -> Component.literal("Aldric configuré : 100 quêtes des actes 1 à 5. Progression des joueurs inchangée."), false);
                    return 1;
                }))));
    }
}
