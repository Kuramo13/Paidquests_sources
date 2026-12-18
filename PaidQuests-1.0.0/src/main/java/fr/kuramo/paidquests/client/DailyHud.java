package fr.kuramo.paidquests.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.kuramo.paidquests.DailyCatalog;
import fr.kuramo.paidquests.DailySync;
import fr.kuramo.paidquests.PaidQuests;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

/** Render only local server-supplied progress, with a client-side fold/unfold key. */
@EventBusSubscriber(modid=PaidQuests.ID,value=Dist.CLIENT)
public final class DailyHud {
    private static final KeyMapping TOGGLE=new KeyMapping("key.paidquests.daily_hud",GLFW.GLFW_KEY_J,"key.categories.paidquests");
    private static final int[] COLORS={0xFF80D890,0xFFFFCF65,0xFFFF827A};
    private static boolean folded;
    private DailyHud() {}

    @EventBusSubscriber(modid=PaidQuests.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent public static void registerKey(RegisterKeyMappingsEvent event) { event.register(TOGGLE); }
        @SubscribeEvent public static void registerHud(RegisterGuiLayersEvent event) {
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(PaidQuests.ID,"daily_hud"),DailyHud::render);
        }
    }

    // Only the original physical PRESS toggles the HUD, never GLFW_REPEAT
    // or RELEASE. A fast tap between ticks still reaches this handler.
    @SubscribeEvent public static void onKey(InputEvent.Key event) {
        if(event.getAction()==GLFW.GLFW_PRESS &&
            TOGGLE.isActiveAndMatches(InputConstants.getKey(event.getKey(),event.getScanCode()))) toggle();
    }
    // Preserve rebinding to a mouse button as well as a keyboard key.
    @SubscribeEvent public static void onMouse(InputEvent.MouseButton.Post event) {
        if(event.getAction()==GLFW.GLFW_PRESS &&
            TOGGLE.isActiveAndMatches(InputConstants.Type.MOUSE.getOrCreate(event.getButton()))) toggle();
    }
    private static void toggle() {
        var mc=Minecraft.getInstance();
        if(mc.player!=null && mc.screen==null && !TOGGLE.isUnbound()) folded=!folded;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        // Drain vanilla's click queue without toggling again. OS repeat cannot
        // generate a second toggle, and the queue cannot grow while held.
        while(TOGGLE.consumeClick()) { /* intentionally ignored */ }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        DailySync.clear();
    }
    private static void render(GuiGraphics g,DeltaTracker delta) {
        var mc=Minecraft.getInstance();
        var snapshot=DailySync.client();
        if(mc.player==null || mc.options.hideGui || mc.screen!=null || snapshot.lines().isEmpty()) return;
        var font=mc.font;
        String key=TOGGLE.getTranslatedKeyMessage().getString();
        String title=folded?"Quêtes du jour ("+snapshot.lines().size()+")":"Quêtes quotidiennes";
        String hint="["+key+"]";
        // One third of the original dimensions at the previous GUI scale of 4.
        // On very small GUI scales, keep a readability floor instead.
        float scale=(float)Math.min(1.0,Math.max(1.0/3.0,1.25/mc.getWindow().getGuiScale()));
        int x=0,y=0;
        int w=Math.max(folded?156:206,font.width(title)+font.width(hint)+24);
        if(!folded) {
            w=Math.max(w,font.width("À livrer avant minuit")+14);
            for(var line:snapshot.lines()) {
                var q=DailyCatalog.get(line.offer());
                String progress=line.count()+"/"+q.count();
                String reward="+"+line.reward()+" cr.";
                // Keep the entire item name and counters visible, even with a
                // resource pack's wider font; do not truncate the objective.
                w=Math.max(w,font.width(q.label())+font.width(progress)+24);
                w=Math.max(w,font.width(DailyCatalog.NAMES[q.difficulty()])+font.width(reward)+24);
            }
        }
        int h=folded?21:34+snapshot.lines().size()*34;
        var pose=g.pose();
        pose.pushPose();
        try {
            pose.translate(3.0,3.0,0.0);
            pose.scale(scale,scale,1.0F);
            g.fill(x,y,x+w,y+h,0xD91B2028);
            g.fill(x,y,x+w,y+1,0xFF647180);
            g.fill(x,y,x+2,y+h,0xFFCFAB68);
            g.drawString(font,title,x+7,y+6,0xFFF4E8D0,false);
            g.drawString(font,hint,x+w-6-font.width(hint),y+6,0xFFB8C0CA,false);
            if(folded) return;
            g.drawString(font,"À livrer avant minuit",x+7,y+19,0xFFB8C0CA,false);
            int row=y+32;
            for(var line:snapshot.lines()) {
                var q=DailyCatalog.get(line.offer());
                int color=COLORS[q.difficulty()];
                g.drawString(font,DailyCatalog.NAMES[q.difficulty()],x+7,row,color,false);
                String reward="+"+line.reward()+" cr.";
                g.drawString(font,reward,x+w-7-font.width(reward),row,0xFFE7D6A6,false);
                String progress=line.count()+"/"+q.count();
                int progressX=x+w-7-font.width(progress);
                g.drawString(font,q.label(),x+7,row+11,0xFFF0F1F4,false);
                g.drawString(font,progress,progressX,row+11, line.count()==q.count()?0xFF80D890:0xFFC7CED7,false);
                int bar=w-14;
                g.fill(x+7,row+24,x+7+bar,row+27,0xFF3B424B);
                g.fill(x+7,row+24,x+7+(bar*line.count()/q.count()),row+27,color);
                row+=34;
            }
        } finally {
            // Flush batched text/quads before restoring the shared game GUI pose.
            try { g.flush(); } finally { pose.popPose(); }
        }
    }
}
