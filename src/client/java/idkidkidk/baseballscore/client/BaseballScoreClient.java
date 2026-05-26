package idkidkidk.baseballscore.client;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import com.mojang.brigadier.arguments.StringArgumentType;
import idkidkidk.baseballscore.BaseballApi;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class BaseballScoreClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ClientCommandRegistrationCallback.EVENT.register(((commandDispatcher, commandBuildContext) -> {
			commandDispatcher.register(
					ClientCommands.literal("open_gui")
							.then(
									ClientCommands.argument("team_name", StringArgumentType.string()).executes(
											(context)-> {
												String teamName = StringArgumentType.getString(context, "team_name");
												Minecraft client = context.getSource().getClient();
												client.execute(()->{client.setScreen(new BaseballGameScreen(Component.empty(), teamName));});
												return 1;
											}
									)
							)
			);
		}));
	}
}