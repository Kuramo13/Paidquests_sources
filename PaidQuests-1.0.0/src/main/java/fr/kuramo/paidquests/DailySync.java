package fr.kuramo.paidquests;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.ArrayList;
import java.util.List;

/** Only the server sends private snapshots. No client-to-server quest or reward packet. */
public record DailySync(long day, long expiresAtMillis, List<Line> lines) implements CustomPacketPayload {
    public record Line(int offer, int count, int reward) {}
    public static final Type<DailySync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PaidQuests.ID,"daily_sync"));
    public static final DailySync EMPTY = new DailySync(0,0,List.of());
    private static DailySync client = EMPTY;
    public DailySync { lines = List.copyOf(lines); }
    public static final StreamCodec<RegistryFriendlyByteBuf, DailySync> CODEC = new StreamCodec<>() {
        @Override public DailySync decode(RegistryFriendlyByteBuf buf) {
            long day = buf.readLong(), expiry = buf.readLong();
            int size = buf.readVarInt();
            if (size < 0 || size > 3) throw new IllegalArgumentException("Invalid daily snapshot");
            var list = new ArrayList<Line>(size);
            for (int i=0;i<size;i++) {
                int id = buf.readVarInt(), count = buf.readVarInt(), reward=buf.readVarInt();
                if (!DailyCatalog.validId(id) || count < 0 || count > DailyCatalog.get(id).count() || reward < 0 || reward > 120)
                    throw new IllegalArgumentException("Invalid daily line");
                list.add(new Line(id,count,reward));
            }
            return new DailySync(day,expiry,list);
        }
        @Override public void encode(RegistryFriendlyByteBuf buf, DailySync value) {
            buf.writeLong(value.day()); buf.writeLong(value.expiresAtMillis());
            buf.writeVarInt(value.lines().size());
            for (var line : value.lines()) {
                buf.writeVarInt(line.offer()); buf.writeVarInt(line.count()); buf.writeVarInt(line.reward());
            }
        }
    };
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("6").playToClient(TYPE,CODEC,(payload, context) -> { context.enqueueWork(() -> { client = payload; }); });
    }
    public static DailySync client() { return client; }
    public static void clear() { client = EMPTY; }
    static void send(ServerPlayer p, DailySync payload) { PacketDistributor.sendToPlayer(p,payload); }
    @Override public Type<DailySync> type() { return TYPE; }
}
