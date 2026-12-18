package fr.kuramo.paidquests.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.kuramo.paidquests.TitleCatalog;
import fr.kuramo.paidquests.TitleSync;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Add a separate line only when vanilla is rendering the player's actual name.
 * Do not change the player's team, name, scoreboard, chat or tab list.
 * Match the vanilla nameplate's camera-aligned plane and two render passes.
 * Keep the title hidden when vanilla does not render the player's name.
 */
@Mixin(value = EntityRenderer.class, remap = false)
public abstract class EntityRendererMixin {
    @Inject(method = "renderNameTag", at = @At("HEAD"), remap = false)
    private void paidquests$renderTitle(Entity entity, Component name, PoseStack pose,
                                       MultiBufferSource buffers, int light, float partialTick, CallbackInfo ci) {
        if (!(entity instanceof Player player) || !name.equals(player.getDisplayName())) return;
        var title = TitleCatalog.fromId(TitleSync.titleId(player.getUUID()));
        if (title == null) return;
        var minecraft = Minecraft.getInstance();
        var dispatcher = minecraft.getEntityRenderDispatcher();
        if (!ClientHooks.isNameplateInRenderDistance(player, dispatcher.distanceToSqr(player))) return;
        var anchor = player.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, player.getViewYRot(partialTick));
        if (anchor == null) return;
        var text = Component.literal(title.displayName()).withStyle(ChatFormatting.getByName(title.colorName()));
        Font font = minecraft.font;
        pose.pushPose();
        try {
            // Exactly the same world attachment, billboard orientation and scale as
            // the vanilla 1.21.1 name. Offset the title in the FONT/billboard plane,
            // not along world Y: even from above or below the line spacing is fixed.
            pose.translate(anchor.x, anchor.y + 0.5D, anchor.z);
            pose.mulPose(dispatcher.cameraOrientation());
            pose.scale(0.025F, -0.025F, 0.025F);
            final float x = -font.width(text) / 2.0F;
            // Vanilla moves the special deadmau5 name ten pixels upwards.
            final float nameY = "deadmau5".equals(name.getString()) ? -10.0F : 0.0F;
            final float titleY = nameY - 12.0F;
            final int background = (int)(minecraft.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
            final boolean normalName = !player.isDiscrete();
            var matrix = pose.last().pose();
            // The first pass matches vanilla's faint nameplate pass. The second
            // renders the visible glyphs normally, with NO second background.
            // This avoids drawing only a depth-tested foreground that can be
            // partially occluded at steep viewing angles.
            font.drawInBatch(text, x, titleY, 0x20FFFFFF, false,
                matrix, buffers, normalName ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
                background, light);
            if (normalName) {
                font.drawInBatch(text, x, titleY, 0xFFFFFFFF, false,
                    matrix, buffers, Font.DisplayMode.NORMAL, 0, light);
            }
        } finally {
            pose.popPose();
        }
    }
}
