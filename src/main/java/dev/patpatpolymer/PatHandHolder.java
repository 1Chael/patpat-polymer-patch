package dev.patpatpolymer;

import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.math.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Holder attached to the patted entity via {@code EntityAttachment.ofTicking}.
 * - Filters out PatPat clients and opted-out vanilla viewers in {@link #startWatching(ServerGamePacketListenerImpl)}.
 * - Swaps animation frames in {@link #onTick()} (never call {@link #tick()} manually).
 */
public class PatHandHolder extends ElementHolder {
    private final ItemDisplayElement el;
    private final LivingEntity target;
    private final ServerLevel level;
    private final boolean includePatPatClients;
    private float size;
    private float lastHeight;
    private float lastInset;
    private boolean destroyed = false;

    public PatHandHolder(ItemDisplayElement el, LivingEntity target, ServerLevel level, boolean includePatPatClients, float size) {
        this.el = el;
        this.target = target;
        this.level = level;
        this.includePatPatClients = includePatPatClients;
        this.size = size;
        this.lastHeight = target.getBbHeight();
        this.lastInset = PatSettings.handInset;
    }

    @Override
    protected void onTick() {
        super.onTick();
        if (destroyed) return;
        float height = target.getBbHeight();
        float nextSize = PatPolymerMod.handSize(height, target.getBbWidth());
        if (Math.abs(height - lastHeight) > 0.001f || Math.abs(nextSize - size) > 0.001f
                || lastInset != PatSettings.handInset) {
            size = nextSize;
            el.setTransformation(new Transformation(
                new Vector3f(0f, height + size * 0.5f - PatSettings.handInset, 0f),
                new Quaternionf(), new Vector3f(size, size, size), new Quaternionf()
            ));
            lastHeight = height;
            lastInset = PatSettings.handInset;
        }
    }

    public void setFrame(int frame) {
        el.setItem(PatPolymerMod.frameStack(frame));
        // Flush this display's metadata on the same server tick as the sound.
        el.tick();
    }

    @Override
    public boolean startWatching(ServerGamePacketListenerImpl listener) {
        ServerPlayer sp = listener.getPlayer();
        boolean isPatPat = sp != null && PatPolymerMod.isPatPatClient(sp);
        boolean optedOut = sp != null && PatPolymerMod.isOptedOut(sp);
        if ((isPatPat && !includePatPatClients) || optedOut) {
            return false;
        }
        return super.startWatching(listener);
    }

    @Override
    public boolean stopWatching(ServerGamePacketListenerImpl listener) {
        // Keep a vanilla player target watching their own pat hand even though
        // EntityAttachment's seenBy check does not include the player itself.
        if (!destroyed && (includePatPatClients || !PatPolymerMod.isPatPatClient(listener.getPlayer()))
                && !PatPolymerMod.isOptedOut(listener.getPlayer()) && listener.getPlayer() == target
                && target.isAlive() && !target.isRemoved() && target.level() == level) {
            return false;
        }
        return super.stopWatching(listener);
    }

    @Override
    public void destroy() {
        destroyed = true;
        super.destroy();
    }

}
