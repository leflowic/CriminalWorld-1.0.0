package com.cw.plugin;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.TileState;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Random;

public class GuardedChests implements Listener {
    private final CriminalWorld plugin;
    private final NamespacedKey chestKey;

    public GuardedChests(CriminalWorld plugin){
        this.plugin=plugin;
        this.chestKey = new NamespacedKey(plugin, "cw_loot");
    }

    private boolean isTaggedChest(Block b){
        if (!(b.getState() instanceof TileState ts)) return false;
        PersistentDataContainer pdc = ts.getPersistentDataContainer();
        Integer v = pdc.get(this.chestKey, PersistentDataType.INTEGER);
        return v != null && v == 1;
    }

    @EventHandler public void onOpenChest(InventoryOpenEvent e){
        if (!(e.getPlayer() instanceof Player p)) return;
        if (!(e.getInventory().getHolder() instanceof Chest chest)) return;
        Block b = chest.getBlock();
        if (isTaggedChest(b) && p.getWorld().getName().equals(plugin.getConfig().getString("criminal-world.name","criminal"))){
            // spawn 3-5 guards (zombies/pillagers) around
            Random r = new Random(b.getX()*31L ^ b.getZ()*17L ^ System.currentTimeMillis());
            int count = 3 + r.nextInt(3);
            for (int i=0;i<count;i++){
                Location s = b.getLocation().clone().add((r.nextDouble()-0.5)*8, 0, (r.nextDouble()-0.5)*8);
                s.setY(p.getWorld().getHighestBlockYAt(s)+1);
                Monster m = (Monster) p.getWorld().spawnEntity(s, r.nextBoolean()? EntityType.PILLAGER : EntityType.VINDICATOR);
                m.setCustomNameVisible(true);
                m.customName(org.bukkit.component.Component.text("Enforcer"));
                m.getEquipment().setHelmet(new ItemStack(Material.CHAINMAIL_HELMET));
            }
            p.sendMessage("§8[Criminal] §7Čini ti se da te neko gleda...");
        }
    }

    @EventHandler public void onPortalClick(PlayerInteractEvent e){
        // Ensure main portal click still works even when using off-hand
        if (e.getHand() == EquipmentSlot.OFF_HAND) return;
    }
}
