package xyz.gamecrash.gatekeeper.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import xyz.gamecrash.gatekeeper.GateKeeper;
import xyz.gamecrash.gatekeeper.storage.Database;
import xyz.gamecrash.gatekeeper.util.MessageUtil;
import xyz.gamecrash.gatekeeper.util.UuidUtils;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class RemoveCommand {
    private static final GateKeeper plugin = GateKeeper.getInstance();
    private static final Database db = plugin.getDatabase();

    public static LiteralCommandNode<CommandSource> build() {
        return BrigadierCommand.literalArgumentBuilder("remove")
                .requires(source -> source.hasPermission("whitelist.remove"))
                .executes(ctx -> {
                    ctx.getSource().sendMessage(MessageUtil.prefixedMessage("messages.usage.remove"));
                    return 1;
                })
                .then(
                        BrigadierCommand.requiredArgumentBuilder("username", StringArgumentType.greedyString())
                                .executes(RemoveCommand::execute)
                                .suggests(RemoveCommand::suggest))
                .build();
    }

    private static int execute(CommandContext<CommandSource> ctx) {
        String argument = StringArgumentType.getString(ctx, "username");

        if (argument.startsWith("\"") && argument.endsWith("\""))
            argument = argument.substring(1, argument.length() - 1);

        if (db.removeByName(argument)) {
            ctx.getSource().sendMessage(MessageUtil.prefixedMessage("messages.info.removed-from-whitelist", argument));
            return 1;
        }

        UUID uuid = UuidUtils.returnPlayerUUID(argument);
        if (uuid == null) {
            ctx.getSource().sendMessage(MessageUtil.prefixedMessage("messages.errors.player-not-found", argument));
            return 1;
        }

        if (!db.isWhitelisted(uuid)) {
            ctx.getSource().sendMessage(MessageUtil.prefixedMessage("messages.errors.not-whitelisted", argument));
            return 1;
        }

        db.removeFromWhitelist(uuid);

        ctx.getSource().sendMessage(MessageUtil.prefixedMessage("messages.info.removed-from-whitelist", argument));

        return 1;
    }

    private static CompletableFuture<Suggestions> suggest(CommandContext<CommandSource> ctx,
            SuggestionsBuilder builder) {
        db.getWhitelistUsernames().stream()
                .filter(s -> s.toLowerCase().startsWith(builder.getRemainingLowerCase()))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }
}
