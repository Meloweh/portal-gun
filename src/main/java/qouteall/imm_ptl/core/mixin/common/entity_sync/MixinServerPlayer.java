package qouteall.imm_ptl.core.mixin.common.entity_sync;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking;
import qouteall.imm_ptl.core.ducks.IEServerPlayerEntity;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player implements IEServerPlayerEntity {
    @Shadow
    public ServerGamePacketListenerImpl connection;
    @Shadow
    private Vec3 enteredNetherPosition;
    
    @Shadow
    private boolean isChangingDimension;

    @Unique
    private ResourceKey<Level> portalgun$dimensionBeforeVanillaChange;
    
    public MixinServerPlayer(Level level, BlockPos blockPos, float f, GameProfile gameProfile) {
        super(level, blockPos, f, gameProfile);
    }
    
    @Shadow protected abstract void triggerDimensionChangeTriggers(ServerLevel origin);

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;changeDimension(Lnet/minecraft/world/level/portal/DimensionTransition;)Lnet/minecraft/world/entity/Entity;", at = @At("HEAD"))
    private void portalgun$beforeVanillaDimensionChange(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        ServerPlayer player = (ServerPlayer)(Object)this;
        ResourceKey<Level> targetDimension = transition.newLevel().dimension();
        portalgun$dimensionBeforeVanillaChange = player.level().dimension();
        if (targetDimension != portalgun$dimensionBeforeVanillaChange) {
            ImmPtlChunkTracking.removePlayerFromChunkTrackersAndEntityTrackers(player);
        }
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;changeDimension(Lnet/minecraft/world/level/portal/DimensionTransition;)Lnet/minecraft/world/entity/Entity;", at = @At("RETURN"))
    private void portalgun$afterVanillaDimensionChange(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        ServerPlayer player = (ServerPlayer)(Object)this;
        if (cir.getReturnValue() != null && portalgun$dimensionBeforeVanillaChange != null && player.level().dimension() != portalgun$dimensionBeforeVanillaChange) {
            ImmPtlChunkTracking.immediatelyUpdateForPlayer(player);
        }
        portalgun$dimensionBeforeVanillaChange = null;
    }
    
    @Override
    public void ip_stopRidingWithoutTeleportRequest() {
        super.stopRiding();
    }
    
    @Override
    public void ip_startRidingWithoutTeleportRequest(Entity newVehicle) {
        super.startRiding(newVehicle, true);
    }
    
    /**
     * See {@link ServerPlayer#changeDimension(ServerLevel)}
     */
    @Override
    public void portal_worldChanged(ServerLevel fromWorld, Vec3 fromPos) {
        if (fromWorld.dimension() == Level.OVERWORLD && this.level().dimension() == Level.NETHER) {
            enteredNetherPosition = fromPos;
        }
        triggerDimensionChangeTriggers(fromWorld);
    }
}
