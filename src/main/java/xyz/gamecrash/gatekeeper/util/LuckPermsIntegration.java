package xyz.gamecrash.gatekeeper.util;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import xyz.gamecrash.gatekeeper.GateKeeper;

import java.util.Set;
import java.util.UUID;

public class LuckPermsIntegration {
    private static @Nullable LuckPerms api;
    private final Logger logger;

    public LuckPermsIntegration() {
        this.logger = GateKeeper.getInstance().getLogger();
        api = getApi();
    }

    public static Set<Group> getGroups() {
        if (api == null) return Set.of();
        return api.getGroupManager().getLoadedGroups();
    }

    public static boolean groupExists(String group) {
        if (api == null) return false;
        return api.getGroupManager().getGroup(group) != null;
    }

    public static boolean isInGroup(UUID uuid, Set<String> groups) {
        if (api == null || groups.isEmpty()) return false;
        User user = api.getUserManager().getUser(uuid);
        if (user == null) return false;

        for (Group group : user.getInheritedGroups(user.getQueryOptions())) {
            if (groups.contains(group.getName())) return true;
        }
        return false;
    }

    public static boolean present() {
        return api != null;
    }

    private @Nullable LuckPerms getApi() {
        try {
            logger.info("Enabling LuckPerms integration");
            return LuckPermsProvider.get();
        } catch (IllegalStateException | NoClassDefFoundError e) {
            logger.info("LuckPerms not present, skipping");
            return null;
        }
    }

    public static boolean isNameInGroup(String name, Set<String> groups) {
        if (api == null || groups.isEmpty())
            return false;
        UUID uuid = api.getUserManager().lookupUniqueId(name).join();
        if (uuid == null)
            return false;
        User user = api.getUserManager().loadUser(uuid).join();

        return user.getInheritedGroups(user.getQueryOptions()).stream()
                .anyMatch(group -> groups.contains(group.getName()));
    }
}
