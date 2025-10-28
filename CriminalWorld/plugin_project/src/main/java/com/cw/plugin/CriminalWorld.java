package com.cw.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public class CriminalWorld extends JavaPlugin {
    private static CriminalWorld inst;
    @Override public void onEnable() {
        inst = this;
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(new ResourcePackPrompt(this), this);
        getCommand("cwgive").setExecutor(new CWGiveCommand(this));
        getCommand("blackmarket").setExecutor(new MarketCommand(this));
        getCommand("cwplace").setExecutor(new PlacePropCommand(this));
        CriminalWorldManager criminal = new CriminalWorldManager(this);
        getServer().getPluginManager().registerEvents(criminal, this);
        getServer().getPluginManager().registerEvents(new GuardedChests(this), this);
        criminal.ensureWorld();
        getCommand("criminal").setExecutor(new CriminalCommand(this, criminal));
        getLogger().info("CriminalWorld enabled.");
    }
    public static CriminalWorld get(){ return inst; }
}
