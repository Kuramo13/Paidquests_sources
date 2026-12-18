package fr.kuramo.paidquests.mixin;

import fr.kuramo.paidquests.DimensionGate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.RelativeMovement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Set;

/** Covers direct cross-dimensional teleports even when a mod doesn't use changeDimension. */
@Mixin(value = ServerPlayer.class, remap = false)
public abstract class ServerPlayerMixin {
    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void paidquests$beforeTeleport(ServerLevel level, double x, double y, double z,
            Set<RelativeMovement> flags, float yaw, float pitch, CallbackInfoReturnable<Boolean> ci) {
        if (!DimensionGate.check((ServerPlayer)(Object)this, level.dimension())) ci.setReturnValue(false);
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void paidquests$beforeTeleportDirect(ServerLevel level, double x, double y, double z,
            float yaw, float pitch, CallbackInfo ci) {
        if (!DimensionGate.check((ServerPlayer)(Object)this, level.dimension())) ci.cancel();
    }
}
