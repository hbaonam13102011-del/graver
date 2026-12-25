package com.example.grave;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.data.type.Chest.Type;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class GraveListener implements Listener {

    private final GravePlugin plugin;

    public GraveListener(GravePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        List<ItemStack> drops = new ArrayList<>();
        for (ItemStack item : event.getDrops()) {
            if (item != null && !item.getType().isAir()) {
                drops.add(item.clone());
            }
        }
        if (drops.isEmpty()) {
            return;
        }

        Location safeLoc = findSafeLocation(player.getLocation());
        if (safeLoc == null) {
            return;
        }

        event.getDrops().clear();

        Block block = safeLoc.getBlock();
        block.setType(Material.CHEST, false);
        Chest chest = (Chest) block.getState();
        chest.getPersistentDataContainer().set(plugin.getGraveKey(), PersistentDataType.BYTE, (byte) 1);
        chest.update();

        // Create a double chest if more than 27 stacks
        if (drops.size() > 27) {
            Block side = block.getRelative(BlockFace.EAST);
            if (side.getType().isAir() || side.isReplaceable()) {
                side.setType(Material.CHEST, false);
                Chest sideChest = (Chest) side.getState();
                sideChest.getPersistentDataContainer().set(plugin.getGraveKey(), PersistentDataType.BYTE, (byte) 1);

                org.bukkit.block.data.type.Chest mainData = (org.bukkit.block.data.type.Chest) block.getBlockData();
                org.bukkit.block.data.type.Chest sideData = (org.bukkit.block.data.type.Chest) side.getBlockData();
                mainData.setType(Type.LEFT);
                sideData.setType(Type.RIGHT);
                mainData.setFacing(BlockFace.NORTH);
                sideData.setFacing(BlockFace.NORTH);
                block.setBlockData(mainData, false);
                side.setBlockData(sideData, false);
                sideChest.update();
            }
        }

        Inventory inv = ((Chest) block.getState()).getInventory();
        for (ItemStack item : drops) {
            var leftover = inv.addItem(item);
            leftover.values().forEach(rem -> safeLoc.getWorld().dropItemNaturally(safeLoc, rem));
        }

        // Send coordinates only to the player who died
        String msg = plugin.getConfig().getString(
                "messages.death-location",
                "&c[Grave] &fYou died! Your items are stored at: &eX: %x%, Y: %y%, Z: %z% &7(%world%)"
        );
        msg = msg.replace("%x%", String.valueOf(safeLoc.getBlockX()))
                 .replace("%y%", String.valueOf(safeLoc.getBlockY()))
                 .replace("%z%", String.valueOf(safeLoc.getBlockZ()))
                 .replace("%world%", safeLoc.getWorld().getName());
        player.sendMessage(plugin.color(msg));
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof Chest chest)) {
            return;
        }
        if (!chest.getPersistentDataContainer().has(plugin.getGraveKey(), PersistentDataType.BYTE)) {
            return;
        }

        if (event.getInventory().isEmpty()) {
            Block block = chest.getBlock();
            if (block.getBlockData() instanceof org.bukkit.block.data.type.Chest data && data.getType() != Type.SINGLE) {
                for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
                    Block rel = block.getRelative(face);
                    if (rel.getState() instanceof Chest relChest
                            && relChest.getPersistentDataContainer().has(plugin.getGraveKey(), PersistentDataType.BYTE)) {
                        rel.setType(Material.AIR, false);
                    }
                }
            }
            block.setType(Material.AIR, false);
            if (event.getPlayer() instanceof Player p) {
                p.sendMessage(plugin.color(plugin.getConfig().getString("messages.grave-cleared", "&aAll items taken, the grave has been removed.")));
            }
        }
    }

    private Location findSafeLocation(Location origin) {
        World world = origin.getWorld();
        if (world == null) return null;

        int x = origin.getBlockX();
        int z = origin.getBlockZ();
        int y = Math.max(world.getMinHeight() + 1, Math.min(origin.getBlockY(), world.getMaxHeight() - 2));

        Location loc = new Location(world, x, y, z);
        if (loc.getBlock().getType().isAir() || loc.getBlock().isReplaceable()) {
            return loc;
        }

        for (int i = 1; i <= 5; i++) {
            Location up = loc.clone().add(0, i, 0);
            if (up.getBlockY() < world.getMaxHeight() - 1 && (up.getBlock().getType().isAir() || up.getBlock().isReplaceable())) {
                return up;
            }
        }
        return loc;
    }
}
