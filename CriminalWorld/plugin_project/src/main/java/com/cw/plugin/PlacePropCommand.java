package com.cw.plugin;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PlacePropCommand implements CommandExecutor {
    private final CriminalWorld plugin;
    public PlacePropCommand(CriminalWorld plugin){ this.plugin=plugin; }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Samo igrači."); return true; }
        if (!p.hasPermission("criminalworld.admin")) { p.sendMessage("§cNemaš permisiju."); return true; }
        if (args.length < 1) { p.sendMessage("§e/cwplace <prop>"); return true; }
        String prop = args[0].toLowerCase();
        ItemStack it = CWItems.prop(prop);
        if (it == null) { p.sendMessage("§cNepoznat prop."); return true; }

        Location loc = p.getLocation().getBlock().getLocation().add(0.5, 0, 0.5);
        ItemDisplay d = p.getWorld().spawn(loc.add(0,1,0), ItemDisplay.class);
        d.setItemStack(it);
        d.setBillboard(Display.Billboard.FIXED);
        // Slight scale up
        Transformation t = d.getTransformation();
        d.setTransformation(new Transformation(new Vector3f(0,0,0), new Quaternionf(), new Vector3f(1.6f,1.6f,1.6f), new Quaternionf()));
        p.sendMessage("§aPostavljen prop: " + prop);
        return true;
    }
}
