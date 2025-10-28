package com.cw.plugin;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CriminalCommand implements CommandExecutor {
    private final CriminalWorld plugin;
    private final CriminalWorldManager mgr;
    public CriminalCommand(CriminalWorld plugin, CriminalWorldManager mgr){
        this.plugin=plugin; this.mgr=mgr;
    }
    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("criminalworld.admin")) { sender.sendMessage("§cNemaš permisiju."); return true; }
        if (args.length==0){ sender.sendMessage("§e/criminal <create|tp|setspawn|reload|gen>"); return true; }
        switch (args[0].toLowerCase()){
            case "create" -> { mgr.ensureWorld(); sender.sendMessage("§aCriminal svet spreman."); }
            case "tp" -> {
                if (!(sender instanceof Player p)){ sender.sendMessage("Samo igrači."); break; }
                mgr.ensureWorld();
                if (mgr.getWorld()==null){ sender.sendMessage("§cSvet nije dostupan."); break; }
                p.teleportAsync(mgr.getWorld().getSpawnLocation());
                sender.sendMessage("§aTeleportovan.");
            }
            case "setspawn" -> {
                if (!(sender instanceof Player p)){ sender.sendMessage("Samo igrači."); break; }
                if (p.getWorld()==mgr.getWorld()){ p.getWorld().setSpawnLocation(p.getLocation()); sender.sendMessage("§aSpawn setovan."); }
                else sender.sendMessage("§cMoraš biti u Criminal svetu.");
            }
            case "reload" -> { plugin.reloadConfig(); sender.sendMessage("§aConfig reload."); }
            case "gen" -> {
                if (!(sender instanceof Player p)){ sender.sendMessage("Samo igrači."); break; }
                CriminalWorldManager cm = mgr; cm.ensureWorld();
                if (cm.getWorld()==null){ sender.sendMessage("§cSvet nije spreman."); break; }
                CityGenerator cg = new CityGenerator(plugin);
                cg.generateDistrict(cm.getWorld(), p.getLocation(), 48);
                sender.sendMessage("§aDistrict generisan oko tebe (48×48).");
            }
            default -> {}
        }
        return true;
    }
}
