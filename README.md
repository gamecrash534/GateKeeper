# GateKeeper
A plugin adding a basic whitelist system to velocity, with Bedrock player and LuckPerms Group whitelisting support.

---
### Commands and Permissions:
---
> [!IMPORTANT]
> If you want to add a bedrock player to the whitelist by their username and not UUID, please prefix the name with your configured bedrock player prefix (default: `.`) first.
> Example: `Tim203` -> `.Tim203`

`/vwhitelist` (aliases: `/velocitywhitelist`, `/gatekeeper`)
- `add <username or uuid>` : Adds a new player to the whitelist
- `remove <username or uuid>` : Removes the specified player from the whitelist
- `on` : Enables the whitelist
- `off` : Disables the whitelist
- `list` : Lists all players currently on the whitelist
- `addgroup <group name> [-f]` : Adds a LuckPerms group to the whitelist. If `-f` is used, it will not do a group existence check.
- `removegroup <group name>` : Removes a LuckPerms group from the whitelist
- `listgroups` : Lists all currently whitelisted LuckPerms groups
- `clear` : Clears the entire whitelist

Permissions are given based on the commands:

`whitelist`: base command node
- `whitelist.add`       for the add-command
- `whitelist.clear`     for the clear-command
- `whitelist.list`      for the list-command
- `whitelist.off`       for the off-command
- `whitelist.on`        for the on-command
- `whitelist.addgroup`  for the addgroup-command
- `whitelist.removegroup` for the removegroup-command
- `ẁhitelist.listgroups` for the listgroups-command
- `whitelist.remove`    for the remove-command
---
### config.yml

The default configuration file can be found [here](https://github.com/gamecrash534/GateKeeper/blob/master/src/main/resources/config.yml).
It contains the prefix and messages that may be displayed, aswell as a boolean to
control whether the whitelist is enabled.