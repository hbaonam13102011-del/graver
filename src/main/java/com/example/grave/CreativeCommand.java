package com.example.grave;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class CreativeCommand implements CommandExecutor {

    private final GravePlugin plugin;

    public CreativeCommand(GravePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (args.length < 1) {
            sender.sendMessage(plugin.color("&eUsage: /cgm <password> [player]"));
            return true;
        }

        String configPass = plugin.getConfig().getString("creative-password", "");
        if (!args[0].equals(configPass)) {
            sender.sendMessage(plugin.color(plugin.getConfig().getString("messages.wrong-password", "&cIncorrect password!")));
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(plugin.color("&cPlayer not found: " + args[1]));
                return true;
            }
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            sender.sendMessage(plugin.color("&cFrom Console, use: /cgm <password> <player>"));
            return true;
        }

        boolean toggle = plugin.getConfig().getBoolean("toggle-survival", true);
        if (toggle && target.getGameMode() == GameMode.CREATIVE) {
            target.setGameMode(GameMode.SURVIVAL);
            target.sendMessage(plugin.color(plugin.getConfig().getString("messages.cgm-off", "&eSwitched to SURVIVAL mode.")));
        } else {
            target.setGameMode(GameMode.CREATIVE);
            target.sendMessage(plugin.color(plugin.getConfig().getString("messages.cgm-on", "&aSwitched to CREATIVE mode.")));
        }

        if (!sender.equals(target)) {
            sender.sendMessage(plugin.color("&a[Grave] Changed gamemode for " + target.getName() + " -> " + target.getGameMode()));
        }
        return true;
    }
}
