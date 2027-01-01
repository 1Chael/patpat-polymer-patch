package dev.patpatpolymer;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.math.Transformation;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.virtualentity.api.attachment.EntityAttachment;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.lopymine.patpat.server.ratelimit.PatPatServerListManager;
import net.lopymine.patpat.server.ratelimit.PatPatServerRateLimitManager;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PatPolymerMod implements ModInitializer {
    public static final String MOD_ID = "patpatpolymer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final int FRAMES = 5;
    static float handSize(float height, float width) {
        return Math.clamp(PatSettings.handMultiplier * Math.max(height, width),
            PatSettings.minHandSize, PatSettings.maxHandSize);
    }

    public static Holder<SoundEvent> PAT_SOUND;
    private static final Set<UUID> OPT_OUT = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> PATPAT_HELLOS = ConcurrentHashMap.newKeySet();
    static final List<ActivePat> ACTIVE = Collections.synchronizedList(new ArrayList<>());

    public static boolean isOptedOut(ServerPlayer p) {
        return OPT_OUT.contains(p.getUUID());
    }

    public static boolean isPatPatClient(ServerPlayer p) {
        return PATPAT_HELLOS.contains(p.getUUID());
    }

    public static void recordPatPatHello(ServerPlayer player) {
        PATPAT_HELLOS.add(player.getUUID());
    }

    public static boolean reloadSettings() {
        if (!PatSettings.load()) return false;
        synchronized (ACTIVE) {
            for (ActivePat pat : ACTIVE) pat.nextBeat = pat.age + PatSettings.beatInterval;
        }
        return true;
    }

    static final class ActivePat {
        final PatHandHolder holder;
        final LivingEntity target;
        final ServerLevel level;
        final Double originalScale;
        final boolean includePatPatClients;
        int age;
        int idleTicks;
        int lastBeat;
        int nextBeat = PatSettings.firstBeat;
        int frame;
        ServerPlayer patter;

        ActivePat(PatHandHolder holder, LivingEntity target, ServerLevel level,
                  Double originalScale, boolean includePatPatClients, ServerPlayer patter) {
            this.holder = holder;
            this.target = target;
            this.level = level;
            this.originalScale = originalScale;
            this.includePatPatClients = includePatPatClients;
            this.patter = patter;
        }
    }

    @Override public void onInitialize() {
        PatSettings.load();
        // Use a direct Holder so ClientboundSoundPacket sends the inline identifier
        // "patpatpolymer:pat" directly to vanilla clients (no registry entry needed).
        PAT_SOUND = Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "pat")));
        PolymerResourcePackUtils.addModAssets(MOD_ID);
        PolymerResourcePackUtils.addModAssets("patpat");
        PolymerResourcePackUtils.markAsRequired();

        UseEntityCallback.EVENT.register((player, level, handIndex, entity, hit) -> {
            if (handIndex != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
            if (!sp.isShiftKeyDown()) return InteractionResult.PASS;
            if (!sp.getMainHandItem().isEmpty()) return InteractionResult.PASS;
            if (!(entity instanceof LivingEntity living) || entity.isSpectator() || entity.isInvisible()) return InteractionResult.PASS;
            // Clash guards: sneak+right-click has vanilla jobs on these; leave them alone.
            if (living instanceof AbstractHorse) return InteractionResult.PASS;           // horse inventory / mount
            if (living instanceof Animal a && a.isPassenger()) return InteractionResult.PASS;
            if (OPT_OUT.contains(sp.getUUID())) return InteractionResult.PASS;
            if (refreshPat(sp, living)) return InteractionResult.SUCCESS;
            if (!canPat(sp)) return InteractionResult.FAIL;
            pat(sp, living);
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> tickActive(server.getTickCount()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> cleanupAll());
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PATPAT_HELLOS.remove(handler.getPlayer().getUUID()));

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) ->
            dispatcher.register(Commands.literal("patpatv")
                .then(Commands.literal("toggle").executes(ctx -> toggle(ctx)))
                .then(Commands.literal("status").executes(ctx -> {
                    var s = ctx.getSource().getPlayer();
                    if (s != null) s.sendSystemMessage(Component.literal("[patpatv] vanilla pats " + (OPT_OUT.contains(s.getUUID()) ? "OFF" : "ON")));
                    return 1;
                }))));
        LOGGER.info("[patpatpolymer] initialized (vanilla sneak + right-click to pat)");
    }

    private int toggle(CommandContext<net.minecraft.commands.CommandSourceStack> ctx) {
        var s = ctx.getSource().getPlayer();
        if (s == null) return 0;
        if (!OPT_OUT.add(s.getUUID())) { OPT_OUT.remove(s.getUUID()); s.sendSystemMessage(Component.literal("[patpatv] vanilla pats ON")); }
        else s.sendSystemMessage(Component.literal("[patpatv] vanilla pats OFF"));
        return 1;
    }

    /** Reuse PatPat's own server rules so there is exactly one ruleset. */
    public static boolean canPat(ServerPlayer p) {
        try { return PatPatServerListManager.canPat(p) && PatPatServerRateLimitManager.canPat(p); }
        catch (Throwable t) { LOGGER.warn("[patpatpolymer] PatPat rules unavailable, allowing pat", t); return true; }
    }

    static ItemStack frameStack(int frame) {
        ItemStack st = new ItemStack(Items.PAPER);
        st.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(MOD_ID, "pat_" + frame));
        return st;
    }

    /** Broadcast a server-triggered pat using the resource pack for every viewer. */
    public static void pat(ServerPlayer patter, LivingEntity target) {
        spawnHand(patter, target, true);
    }

    /** For PatPat-client-initiated pats: VE+sound for vanilla viewers only (original handler serves PatPat clients). */
    public static void spawnVanillaHandOnly(ServerPlayer patter, LivingEntity target) {
        spawnHand(patter, target, false);
    }

    // Only the initiating player can extend an existing pat.
    private static boolean refreshPat(ServerPlayer patter, LivingEntity target) {
        synchronized (ACTIVE) {
            for (ActivePat pat : ACTIVE) {
                if (pat.target == target && pat.patter == patter) {
                    pat.idleTicks = 0;
                    return true;
                }
            }
        }
        return false;
    }

    private static void spawnHand(ServerPlayer patter, LivingEntity target, boolean includePatPatClients) {
        if (refreshPat(patter, target)) return;
        synchronized (ACTIVE) {
            for (ActivePat pat : ACTIVE) if (pat.target == target) return;
        }
        ServerLevel level = (ServerLevel) target.level();
        PatHandHolder holder = null;
        Double originalScale = null;
        try {
            float height = target.getBbHeight();
            float size = handSize(height, target.getBbWidth());
            ItemDisplayElement el = new ItemDisplayElement(frameStack(0));
            el.setBillboardMode(Display.BillboardConstraints.VERTICAL);
            el.setInterpolationDuration(2);
            el.setTeleportDuration(3);
            el.setTransformation(new Transformation(
                new Vector3f(0f, height + size * 0.5f - PatSettings.handInset, 0f),
                new Quaternionf(), new Vector3f(size, size, size), new Quaternionf()
            ));
            holder = new PatHandHolder(el, target, level, includePatPatClients, size);
            holder.addElement(el);
            EntityAttachment.ofTicking(holder, target);
            if (!(target instanceof Player)) {
                var scale = target.getAttribute(Attributes.SCALE);
                if (scale != null) originalScale = scale.getBaseValue();
            }
            ActivePat pat = new ActivePat(holder, target, level, originalScale, includePatPatClients, patter);
            synchronized (ACTIVE) { ACTIVE.add(pat); }
            if (target instanceof ServerPlayer player && (includePatPatClients || !isPatPatClient(player)) && !isOptedOut(player)) {
                holder.startWatching(player);
            }
            playPatSound(pat);
            swingPatter(pat);
            if (originalScale != null) {
                setScale(target, originalScale * (1 - PatSettings.maxShrink));
            }
            LOGGER.debug("[patpatpolymer] started pat on {}", target.getName().getString());
        } catch (RuntimeException e) {
            LOGGER.warn("[patpatpolymer] pat spawn failed for {}", target.getName().getString(), e);
            if (holder != null) {
                PatHandHolder failed = holder;
                failed.destroy();
                synchronized (ACTIVE) { ACTIVE.removeIf(pat -> pat.holder == failed); }
            }
            if (originalScale != null) restoreScale(target, originalScale);
        }
    }

    private static void playPatSound(ActivePat pat) {
        LivingEntity target = pat.target;
        for (ServerPlayer viewer : pat.level.players()) {
            if (viewer.distanceToSqr(target) > 32 * 32 || isOptedOut(viewer)
                    || (!pat.includePatPatClients && isPatPatClient(viewer))) continue;
            viewer.connection.send(new ClientboundSoundPacket(PAT_SOUND, SoundSource.PLAYERS,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                1.0f, 1.0f, pat.level.getRandom().nextLong()));
        }
    }

    private static void swingPatter(ActivePat pat) {
        // Native PatPat clients manage their own swing for native pats.
        if (!pat.includePatPatClients) return;
        var packet = new ClientboundAnimatePacket(pat.patter, ClientboundAnimatePacket.SWING_MAIN_HAND);
        for (ServerPlayer viewer : pat.level.players()) {
            if (viewer.distanceToSqr(pat.patter) <= 32 * 32) viewer.connection.send(packet);
        }
    }

    private static void setScale(LivingEntity living, double value) {
        var scale = living.getAttribute(Attributes.SCALE);
        if (scale == null || scale.getBaseValue() == value) return;
        scale.setBaseValue(value);
        // Normal entity tracking can sample the same phase of a fast cycle repeatedly.
        if (living.level() instanceof ServerLevel level && !living.isRemoved()) {
            level.getChunkSource().sendToTrackingPlayersAndSelf(living,
                new ClientboundUpdateAttributesPacket(living.getId(), List.of(scale)));
        }
    }

    static void restoreScale(LivingEntity living, double origBase) {
        try {
            setScale(living, origBase);
        } catch (Throwable t) { LOGGER.warn("[patpatpolymer] scale restore failed for {}", living.getName().getString(), t); }
    }

    private static void finishPat(ActivePat pat) {
        try {
            pat.holder.destroy();
        } finally {
            if (pat.originalScale != null) restoreScale(pat.target, pat.originalScale);
        }
    }

    static void cleanupAll() {
        PATPAT_HELLOS.clear();
        synchronized (ACTIVE) {
            for (ActivePat pat : ACTIVE) finishPat(pat);
            ACTIVE.clear();
        }
    }

    static void tickActive(int tick) {
        synchronized (ACTIVE) {
            var iterator = ACTIVE.iterator();
            while (iterator.hasNext()) {
                ActivePat pat = iterator.next();
                pat.age++;
                pat.idleTicks++;
                if (pat.idleTicks >= PatSettings.holdTimeout || !pat.target.isAlive()
                        || pat.target.isRemoved() || pat.target.level() != pat.level
                        || pat.patter.isRemoved() || pat.patter.level() != pat.level
                        || (pat.includePatPatClients && !pat.patter.isShiftKeyDown())) {
                    finishPat(pat);
                    iterator.remove();
                    continue;
                }
                if (pat.age >= pat.nextBeat) {
                    pat.lastBeat = pat.age;
                    pat.nextBeat = pat.age + PatSettings.beatInterval;
                    pat.frame = (pat.frame + PatSettings.frameStep) % FRAMES;
                    pat.holder.setFrame(pat.frame);
                    playPatSound(pat);
                    swingPatter(pat);
                }
                if (pat.originalScale != null) {
                    double phase = 2 * Math.PI * (pat.age % PatSettings.shrinkCycle) / PatSettings.shrinkCycle;
                    double shrink = (1 + Math.cos(phase)) * PatSettings.maxShrink / 2;
                    setScale(pat.target, pat.originalScale * (1 - shrink));
                }
            }
        }
    }
}
