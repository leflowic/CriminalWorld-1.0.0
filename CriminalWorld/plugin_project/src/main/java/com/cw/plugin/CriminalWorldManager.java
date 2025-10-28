package com.cw.plugin;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.generator.WorldCreator;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.block.Block;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CriminalWorldManager implements Listener {
    private final CriminalWorld plugin;
    private World world;
    private final Set<BoundingBox> activePortals = new HashSet<>();

    public CriminalWorldManager(CriminalWorld plugin){ this.plugin=plugin; }

    public void ensureWorld(){
        if (!plugin.getConfig().getBoolean("criminal-world.enabled", true)) return;
        String name = plugin.getConfig().getString("criminal-world.name", "criminal");
        WorldCreator wc = new WorldCreator(name);
        wc.environment(World.Environment.NORMAL);
        wc.type(WorldType.NORMAL); // vanilla terrain -> villages, hills, etc.
        wc.generateStructures(true);
        world = Bukkit.createWorld(wc);
        if (world != null) {
            if (plugin.getConfig().getBoolean("criminal-world.always-night", true)) {
                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
                world.setTime(18000);
            }
            if (plugin.getConfig().getBoolean("criminal-world.always-storm", true)) {
                world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
                world.setStorm(true);
                world.setThundering(true);
            }
            startAtmosphere();
        }
    }

    private void startAtmosphere(){
        if (world == null) return;
        if (plugin.getConfig().getBoolean("criminal-world.fog-effects", true)) {
            new BukkitRunnable(){
                @Override public void run(){
                    for (Player p : world.getPlayers()) {
                        p.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.DARKNESS, 100, 0, true, false, true));
                        if (Math.random() < 0.25) {
                            p.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS, 60, 0, true, false, true));
                        }
                        p.spawnParticle(Particle.ASH, p.getLocation(), 6, 0.4, 0.6, 0.4, 0.001);
                        p.spawnParticle(Particle.WHITE_SMOKE, p.getLocation(), 2, 0.3, 0.5, 0.3, 0.0005);
                    }
                }
            }.runTaskTimer(plugin, 80L, 120L);
        }
        if (plugin.getConfig().getBoolean("criminal-world.ambient-sounds", true)) {
            new BukkitRunnable(){
                @Override public void run(){
                    for (Player p : world.getPlayers()) {
                        if (Math.random() < 0.5) {
                            p.playSound(p.getLocation(), Sound.WEATHER_RAIN_ABOVE, 0.7f, 1.0f);
                        } else {
                            p.playSound(p.getLocation(), Sound.AMBIENT_CAVE, 0.6f, 0.8f);
                        }
                    }
                }
            }.runTaskTimer(plugin, 120L, 200L);
        }
    }

    public World getWorld(){ return world; }

    // --- Portal activation (Cobbled Deepslate + Polished Andesite; inner 4x5), ignite with Black Phone ---
    @EventHandler public void onIgnite(PlayerInteractEvent e){
        if (e.getAction()!=Action.RIGHT_CLICK_BLOCK || e.getClickedBlock()==null) return;
        Block clicked = e.getClickedBlock();
        List<String> allowed = plugin.getConfig().getStringList("criminal-world.portal.frame-blocks");
        if (!allowed.contains(clicked.getType().name())) return;
        // Check item is Black Phone (CustomModelData item from CWItems.blackPhone())
        if (e.getItem()==null || e.getItem().getType()!=Material.ENDER_PEARL) return;
        // Try to find a portal frame
        BoundingBox box = Portal.findRectFrame(clicked.getLocation().toBlockLocation(),
                plugin.getConfig().getInt("criminal-world.portal.width",4),
                plugin.getConfig().getInt("criminal-world.portal.height",5),
                allowed);
        if (box==null) return;
        activePortals.add(box);
        e.getPlayer().sendMessage("§8[Criminal] §7Portal je aktiviran. Uđi u otvor...");
        clicked.getWorld().spawnParticle(Particle.SMOKE, box.getCenter().toLocation(clicked.getWorld()), 120, box.getWidthX()/2, box.getHeight()/2, box.getWidthZ()/2, 0.01);
        clicked.getWorld().playSound(clicked.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 0.5f);
        Portal.vfxFill(box, clicked.getWorld());
    }

    @EventHandler public void onEnter(PlayerMoveEvent e){
        if (activePortals.isEmpty()) return;
        BoundingBox feet = BoundingBox.of(e.getTo(), 0.3, 1.8, 0.3);
        for (BoundingBox box : new HashSet<>(activePortals)){
            if (box.overlaps(feet)){
                if (world==null) ensureWorld();
                if (world==null) return;
                e.getPlayer().teleportAsync(world.getSpawnLocation().add((Math.random()-0.5)*4,0,(Math.random()-0.5)*4));
                e.getPlayer().sendMessage("§8[Criminal] §7Siva magla te obavija...");
                return;
            }
        }
    }
}
