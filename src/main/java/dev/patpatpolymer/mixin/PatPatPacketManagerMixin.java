package dev.patpatpolymer.mixin;

import dev.patpatpolymer.PatPolymerMod;
import net.lopymine.patpat.packet.PatPacket;
import net.lopymine.patpat.packet.c2s.HelloPatPatServerC2SPacket;
import net.lopymine.patpat.server.packet.PatPatServerPacketManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * PatPat's server handler forwards pats only to chunk viewers as PatPat packets and
 * dereferences PLAYER_VERSIONS for each viewer (NPE for vanilla viewers). We:
 *  - HEAD: run our own broadcast for vanilla viewers (VE + sound), PatPat clients untouched.
 *  - Redirect getPatPacket/send: skip vanilla viewers in the original loop.
 */
@Mixin(value = PatPatServerPacketManager.class, remap = false)
public abstract class PatPatPacketManagerMixin {

    @Inject(method = "handleHelloPacket", at = @At("RETURN"), remap = false)
    private static void patpatpolymer$recordHello(ServerPlayer player, HelloPatPatServerC2SPacket packet, CallbackInfo ci) {
        if (packet.getVersion() != null && !packet.getVersion().isInvalid()) {
            PatPolymerMod.recordPatPatHello(player);
        }
    }

    @Inject(method = "handlePacket", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/Entity;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"), remap = false)
    private static void patpatpolymer$vanillaViewers(ServerPlayer sender, PatPacket<ServerLevel, ?> packet, CallbackInfo ci) {
        try {
            if (!(sender.level() instanceof ServerLevel level)) return;
            Entity e = packet.getPattedEntity(level);
            if (!(e instanceof LivingEntity living) || living.isInvisible()) return;
            // our pat() also sends PatPat packets to PatPat clients: avoid double by only
            // calling it when at least one vanilla viewer is near; PatPat-client delivery
            // is deduped by noting the original handler will also send... so only spawn VE here.
            PatPolymerMod.spawnVanillaHandOnly(sender, living);
        } catch (Throwable t) {
            PatPolymerMod.LOGGER.warn("[patpatpolymer] vanilla-viewer broadcast failed", t);
        }
    }

    @Redirect(method = "handlePacket", at = @At(value = "INVOKE",
        target = "Lnet/lopymine/patpat/server/packet/PatPatServerPacketManager;getPatPacket(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Lnet/lopymine/patpat/packet/PatPacket;"), remap = false)
    private static PatPacket getPatPacketGuard(Entity patted, Entity viewer) {
        if (viewer instanceof ServerPlayer sp && !PatPolymerMod.isPatPatClient(sp)) return null;
        return PatPatServerPacketManager.getPatPacket(patted, viewer);
    }

    @Redirect(method = "handlePacket", at = @At(value = "INVOKE",
        target = "Lnet/lopymine/patpat/entrypoint/loader/server/IServerModLoader;sendPacketToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/lopymine/patpat/packet/BasePatPatPacket;)V"), remap = false)
    private static void sendGuard(net.lopymine.patpat.entrypoint.loader.server.IServerModLoader instance,
                                  ServerPlayer player, net.lopymine.patpat.packet.BasePatPatPacket packet) {
        if (packet == null) return;
        if (!PatPolymerMod.isPatPatClient(player)) return;
        instance.sendPacketToPlayer(player, packet);
    }
}
