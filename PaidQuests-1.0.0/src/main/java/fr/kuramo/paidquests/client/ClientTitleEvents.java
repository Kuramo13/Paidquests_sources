package fr.kuramo.paidquests.client;

import fr.kuramo.paidquests.PaidQuests;
import fr.kuramo.paidquests.TitleSync;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = PaidQuests.ID, value = Dist.CLIENT)
public final class ClientTitleEvents {
    private ClientTitleEvents() {}
    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        TitleSync.clear();
    }
}
