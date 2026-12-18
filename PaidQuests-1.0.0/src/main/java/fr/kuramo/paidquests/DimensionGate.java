package fr.kuramo.paidquests;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Prevent entry before ordinary portals/teleports change the player's world. */
public final class DimensionGate {
    private DimensionGate() {}

    private static boolean adminBypass(ServerPlayer player) {
        return DimensionPolicy.bypass(player.hasPermissions(2), player.isCreative());
    }

    public static boolean allowed(ServerPlayer player, ResourceKey<Level> target) {
        return DimensionPolicy.allowed(target.location().toString(), PaidQuests.completed(player), adminBypass(player));
    }

    private static String reason(ResourceKey<Level> target) {
        return Level.NETHER.equals(target) ? "Le Nether se débloque après la quête 40."
            : "L'End se débloque après la quête 60.";
    }

    // Shared by the NeoForge event and the direct teleport overloads.
    public static boolean check(ServerPlayer player, ResourceKey<Level> target) {
        if (allowed(player, target)) return true;
        player.displayClientMessage(Component.literal(reason(target)), true);
        return false;
    }

    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !check(player, event.getDimension()))
            event.setCanceled(true);
    }

    /** Fallback for logins, respawn anchors, removed permissions and mods bypassing normal teleport APIs.
     * Use Minecraft's adjusted shared spawn transition instead of fixed coordinates.
     * Never attempt to redirect an already dead player or trap an eligible player.
     */
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
            || player.getServer() == null || player.tickCount % 20 != 0) return;
        var current = player.level().dimension();
        if (allowed(player, current)) return;
        player.displayClientMessage(Component.literal(reason(current) + " Retour au spawn de l'Overworld."), true);
        player.changeDimension(new DimensionTransition(player.getServer().overworld(), player,
            DimensionTransition.DO_NOTHING));
    }
}
