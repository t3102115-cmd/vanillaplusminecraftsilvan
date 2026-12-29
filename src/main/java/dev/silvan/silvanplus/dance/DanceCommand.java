package dev.silvan.silvanplus.dance;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** /dance &lt;name&gt; [me|pets|everyone] and /dance stop. Open to all players. */
public final class DanceCommand {
	private DanceCommand() {
	}

	public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		var root = Commands.literal("dance").then(Commands.literal("stop").executes(context -> {
			DanceManager.stopAll(context.getSource().getPlayerOrException());
			return 1;
		}));
		for (Dance dance : Dance.values()) {
			var node = Commands.literal(dance.getSerializedName()).executes(context -> start(context.getSource(), dance, DanceManager.Who.EVERYONE));
			for (DanceManager.Who who : DanceManager.Who.values()) {
				node.then(Commands.literal(who.name().toLowerCase(Locale.ROOT)).executes(context -> start(context.getSource(), dance, who)));
			}

			root.then(node);
		}

		dispatcher.register(root);
	}

	private static int start(final CommandSourceStack source, final Dance dance, final DanceManager.Who who) throws CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		int dancers = DanceManager.start(player, dance, who);
		if (dancers == 0) {
			source.sendFailure(Component.translatable("message.silvanplus.nobody"));
		}

		return dancers;
	}
}
