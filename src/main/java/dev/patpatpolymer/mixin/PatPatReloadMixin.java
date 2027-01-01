package dev.patpatpolymer.mixin;

import com.mojang.brigadier.context.CommandContext;
import dev.patpatpolymer.PatPolymerMod;
import net.lopymine.patpat.server.command.reload.PatPatServerConfigReloadCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extend PatPat's existing reload command without replacing its behavior. */
@Mixin(value = PatPatServerConfigReloadCommand.class, remap = false)
public abstract class PatPatReloadMixin {
    @Inject(method = "reload", at = @At("RETURN"), remap = false)
    private static void patpatpolymer$reload(CommandContext<CommandSourceStack> ctx, CallbackInfoReturnable<Integer> cir) {
        boolean loaded = PatPolymerMod.reloadSettings();
        ctx.getSource().sendSuccess(() -> Component.literal(loaded
            ? "[patpatpolymer] Settings reloaded."
            : "[patpatpolymer] Could not reload settings. Check the server log."), false);
    }
}
