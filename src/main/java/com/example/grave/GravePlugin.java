package com.example.grave;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class GravePlugin extends JavaPlugin {

    private NamespacedKey graveKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.graveKey = new NamespacedKey(this, "is_grave");

        getServer().getPluginManager().registerEvents(new GraveListener(this), this);

        CreativeCommand creativeCommand = new CreativeCommand(this);
        if (getCommand("cgm") != null) {
            getCommand("cgm").setExecutor(creativeCommand);
        }
        if (getCommand("gravereload") != null) {
            getCommand("gravereload").setExecutor((sender, cmd, label, args) -> {
                if (!sender.hasPermission("grave.admin")) {
                    sender.sendMessage(color(getConfig().getString("messages.no-perm", "&cNo permission.")));
                    return true;
                }
                reloadConfig();
                sender.sendMessage(color("&a[Grave] Config reloaded!"));
                return true;
            });
        }

        getLogger().info("Grave plugin enabled (26.2 - 26.3).");
    }

    public NamespacedKey getGraveKey() {
        return graveKey;
    }

    public String color(String s) {
        return s.replace('&', '§');
    }
}
