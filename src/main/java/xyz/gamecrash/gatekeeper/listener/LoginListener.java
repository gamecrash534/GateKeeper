package xyz.gamecrash.gatekeeper.listener;

import java.util.UUID;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.proxy.Player;
import lombok.Setter;
import xyz.gamecrash.gatekeeper.GateKeeper;
import xyz.gamecrash.gatekeeper.storage.Database;
import xyz.gamecrash.gatekeeper.util.LuckPermsIntegration;
import xyz.gamecrash.gatekeeper.util.MessageUtil;

public class LoginListener {
    private final GateKeeper plugin;
    private final Database db;
    @Setter private boolean isEnabled;

    public LoginListener(GateKeeper plugin) {
        this.plugin = plugin;
        this.db = plugin.getDatabase();
        this.isEnabled = plugin.getConfigManager().isWhitelistEnabled();
    }

    @Subscribe
    public void onLogin(LoginEvent e) {
        if (!isEnabled) return;

        Player player = e.getPlayer();

        if (!db.isWhitelisted(player.getUniqueId()) && !LuckPermsIntegration.isInGroup(player.getUniqueId(), db.getWhitelistedGroups())) {
            e.setResult(ResultedEvent.ComponentResult.denied(
                    MessageUtil.fromConfigKey("messages", "disconnect-reason")
                ));
            plugin.getLogger().info("Player {} tried to join but is not whitelisted. UUID: {}", player.getUsername(), player.getUniqueId());
        } else if (db.isWhitelisted(player.getUniqueId())) updateUsername(player);
    }

    // raw pre all filters, so we can check the username and UUID before any other plugin does
    @Subscribe(priority = Short.MAX_VALUE)
    public EventTask onPreLogin(PreLoginEvent e) {
        if (!isEnabled || !e.getResult().isAllowed())
            return null;

        String name = e.getUsername();
        UUID claimed = e.getUniqueId(); // may be null or fake
        if (db.isNameWhitelisted(name) || (claimed != null && db.isWhitelisted(claimed)))
            return null;

        return EventTask.async(() -> {
            if (!LuckPermsIntegration.isNameInGroup(name, db.getWhitelistedGroups())) {
                e.setResult(PreLoginEvent.PreLoginComponentResult.denied(
                        MessageUtil.fromConfigKey("messages", "disconnect-reason")));
            }
        });
    }

    private void updateUsername(Player player) {
        String currentUsername = player.getUsername();
        String storedUsername = db.getWhitelistUsername(player.getUniqueId());

        if (storedUsername == null || !storedUsername.equals(currentUsername)) {
            db.addToWhitelist(player.getUniqueId(), currentUsername);
            plugin.getLogger().info("Updated username for UUID {}: {} -> {}",
                    player.getUniqueId(), storedUsername, currentUsername);
        }
    }
}
