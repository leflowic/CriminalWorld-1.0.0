package com.cw.plugin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ResourcePackPrompt implements Listener {
    private final CriminalWorld plugin;
    public ResourcePackPrompt(CriminalWorld plugin){ this.plugin=plugin; }
    @EventHandler public void onJoin(PlayerJoinEvent e){
        String url = plugin.getConfig().getString("resource-pack.url", "");
        String hash = plugin.getConfig().getString("resource-pack.hash", "");
        if (url != null && !url.isEmpty()) {
            if (hash != null && !hash.isEmpty()) e.getPlayer().setResourcePack(url, hash);
            else e.getPlayer().setResourcePack(url);
        }
    }
}
