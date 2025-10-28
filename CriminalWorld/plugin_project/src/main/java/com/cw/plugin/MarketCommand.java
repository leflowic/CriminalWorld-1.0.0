package com.cw.plugin;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class MarketCommand implements CommandExecutor, Listener {
    private final CriminalWorld plugin;
    private final NamespacedKey credKey;

    public MarketCommand(CriminalWorld plugin){
        this.plugin=plugin;
        this.credKey = new NamespacedKey(plugin, "streetcred");
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Samo igrači."); return true; }
        openMarket(p);
        return true;
    }

    public void openMarket(Player p){
        Inventory inv = Bukkit.createInventory(p, 9*3, Component.text("Black Market"));
        // build entries from config
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("market.items");
        int slot = 10;
        for (String id : sec.getKeys(false)) {
            int price = sec.getInt(id);
            ItemStack icon = iconFor(id);
            if (icon==null) continue;
            ItemMeta m = icon.getItemMeta();
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("Price: "+price+" SC"));
            m.lore(lore);
            icon.setItemMeta(m);
            inv.setItem(slot, icon);
            slot++;
            if (slot % 9 == 8) slot += 2;
            if (slot >= inv.getSize()) break;
        }
        p.openInventory(inv);
    }

    private ItemStack iconFor(String id){
        return switch (id) {
            case "lockpick" -> CWItems.lockpick();
            case "molotov" -> CWItems.molotov();
            case "black_phone" -> CWItems.blackPhone();
            case "fake_id" -> CWItems.fakeId();
            case "dirty_money" -> CWItems.dirtyMoney();
            case "crowbar" -> CWItems.crowbar();
            case "silenced_pistol" -> CWItems.pistol();
            case "ammo_9mm" -> CWItems.ammo();
            case "kevlar_vest" -> CWItems.kevlar();
            case "smoke_grenade" -> CWItems.smoke();
            case "hacking_device" -> CWItems.hacking();
            case "adrenaline_shot" -> CWItems.adrenaline();
            default -> null;
        };
    }

    @EventHandler public void onClick(InventoryClickEvent e){
        if (e.getView().getTitle().equals("Black Market")) {
            e.setCancelled(true);
            if (e.getCurrentItem()==null) return;
            Player p = (Player) e.getWhoClicked();
            String id = displayToId(e.getCurrentItem());
            if (id==null) return;
            int price = plugin.getConfig().getInt("market.items."+id, 9999);
            int cred = getCred(p);
            if (cred < price) {
                p.sendMessage("§cNemaš dovoljno Street Cred ("+cred+"/"+price+").");
                return;
            }
            setCred(p, cred - price);
            p.getInventory().addItem(iconFor(id));
            p.sendMessage("§aKupljeno: "+id+" za "+price+" SC. Preostalo: "+(cred-price));
        }
    }

    private String displayToId(ItemStack it){
        Material m = it.getType();
        if (m == Material.SHEARS) return "lockpick";
        if (m == Material.SPLASH_POTION) return "molotov";
        if (m == Material.ENDER_PEARL) return "black_phone";
        if (m == Material.PAPER) return "fake_id";
        if (m == Material.EMERALD) return "dirty_money";
        if (m == Material.IRON_SHOVEL) return "crowbar";
        if (m == Material.CROSSBOW) return "silenced_pistol";
        if (m == Material.ARROW) return "ammo_9mm";
        if (m == Material.LEATHER_CHESTPLATE) return "kevlar_vest";
        if (m == Material.SNOWBALL) return "smoke_grenade";
        if (m == Material.CLOCK) return "hacking_device";
        if (m == Material.POTION) return "adrenaline_shot";
        return null;
    }

    private int getCred(Player p){
        Integer v = p.getPersistentDataContainer().get(credKey, PersistentDataType.INTEGER);
        if (v==null) v = plugin.getConfig().getInt("currency.start", 0);
        return v;
    }
    private void setCred(Player p, int v){
        p.getPersistentDataContainer().set(credKey, PersistentDataType.INTEGER, v);
    }
}
