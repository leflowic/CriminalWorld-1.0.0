package com.cw.plugin;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CWGiveCommand implements CommandExecutor {
    private final CriminalWorld plugin;
    public CWGiveCommand(CriminalWorld plugin){ this.plugin=plugin; }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("criminalworld.admin")) { sender.sendMessage("§cNemaš permisiju."); return true; }
        if (args.length < 2) { sender.sendMessage("§e/cwgive <player> <item|prop>"); return true; }
        Player p = Bukkit.getPlayer(args[0]);
        if (p == null) { sender.sendMessage("§cIgrač nije online."); return true; }
        String what = args[1].toLowerCase();

        ItemStack it = switch (what) {
            case "lockpick" -> CWItems.lockpick();
            case "molotov" -> CWItems.molotov();
            case "black_phone", "phone" -> CWItems.blackPhone();
            case "fake_id", "id" -> CWItems.fakeId();
            case "dirty_money", "money" -> CWItems.dirtyMoney();
            case "crowbar" -> CWItems.crowbar();
            case "silenced_pistol", "pistol" -> CWItems.pistol();
            case "ammo", "9mm" -> CWItems.ammo();
            case "kevlar", "vest" -> CWItems.kevlar();
            case "smoke", "smoke_grenade" -> CWItems.smoke();
            case "hacking", "hacking_device" -> CWItems.hacking();
            case "adrenaline", "shot" -> CWItems.adrenaline();
            case "street_lamp","crate","graffiti_panel","vendor_stall","cctv_camera" -> CWItems.prop(what);
            default -> null;
        };
        if (it == null) { sender.sendMessage("§cNepoznat item/prop."); return true; }
        p.getInventory().addItem(it);
        sender.sendMessage("§aDato " + p.getName() + ": " + what);
        return true;
    }
}
