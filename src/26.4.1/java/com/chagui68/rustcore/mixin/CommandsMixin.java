package com.chagui68.rustcore.mixin;

import com.chagui68.rustcore.RustCore;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
abstract class CommandsMixin {
	/** Since 26.4 the game no longer keeps the dispatcher after this. */
	@Inject(method = "registerVanillaCommands", at = @At("TAIL"))
	private static void rustcore$register(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection side,
			CommandBuildContext context, CallbackInfo ci) {
		// Since 26.4 the game refuses to load a world when a command has any other kind of condition.
		RustCore.register(dispatcher, Commands.hasPermission(
				side == Commands.CommandSelection.INTEGRATED ? CommandPermissionLevels.LEVEL_ALL : CommandPermissionLevels.LEVEL_GAMEMASTERS));
	}
}
