package fr.kuramo.paidquests;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-owned title ID. Client cache has no authority over progression. */
public record TitleSync(UUID playerId, int titleId) implements CustomPacketPayload {
    public static final Type<TitleSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PaidQuests.ID, "title_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TitleSync> STREAM_CODEC = new StreamCodec<>() {
        @Override public TitleSync decode(RegistryFriendlyByteBuf buf) {
            return new TitleSync(buf.readUUID(), buf.readVarInt());
        }
        @Override public void encode(RegistryFriendlyByteBuf buf, TitleSync value) {
            buf.writeUUID(value.playerId());
            buf.writeVarInt(value.titleId());
        }
    };
    private static final Map<UUID, Integer> CLIENT_TITLES = new HashMap<>();

    @Override public Type<TitleSync> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        // Mandatory, incompatible payload version: old clients must update too.
        event.registrar("6").playToClient(TYPE, STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (TitleCatalog.fromId(payload.titleId()) != null)
                    CLIENT_TITLES.put(payload.playerId(), payload.titleId());
                else CLIENT_TITLES.remove(payload.playerId());
            });
        });
    }

    public static int titleId(UUID id) { return CLIENT_TITLES.getOrDefault(id, 0); }
    public static void clear() { CLIENT_TITLES.clear(); }

    static void send(ServerPlayer viewer, ServerPlayer subject, int titleId) {
        PacketDistributor.sendToPlayer(viewer, new TitleSync(subject.getUUID(), titleId));
    }

    static void broadcast(ServerPlayer player, int titleId) {
        PacketDistributor.sendToAllPlayers(new TitleSync(player.getUUID(), titleId));
    }
}
