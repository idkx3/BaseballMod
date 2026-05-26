package idkidkidk.baseballscore;


import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaseballScore implements ModInitializer {
	public static final String MOD_ID = "baseballscore";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		CommandRegistrationCallback.EVENT.register(
				(commandDispatcher, commandBuildContext, commandSelection) -> {
			commandDispatcher.register(
					Commands.literal("win_percentage")
							.then(
									Commands.argument("team_name", StringArgumentType.string()).then(
											Commands.argument("league", StringArgumentType.string()).executes(BaseballApi::GetWinLossPercent)
											)

							)
			);

			commandDispatcher.register(
					Commands.literal("game")
							.then(
									Commands.argument("team_name", StringArgumentType.string()).executes(BaseballApi::GetGameInfo)
							)
			);
		});



	}
}