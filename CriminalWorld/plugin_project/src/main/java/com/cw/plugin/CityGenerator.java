package com.cw.plugin;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.TileState;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.Random;

public class CityGenerator {
    private final CriminalWorld plugin;
    private final NamespacedKey chestKey;

    public CityGenerator(CriminalWorld plugin){
        this.plugin=plugin;
        this.chestKey = new NamespacedKey(plugin, "cw_loot");
    }

    public void generateDistrict(World w, Location center, int size){
        // Simple gray district: roads + 3 "buildings" + lamps + 2 guarded chests
        int half = size/2;
        // Clear surface and lay asphalt road (deepslate tiles), sidewalks (polished andesite)
        for (int x=-half; x<=half; x++){
            for (int z=-half; z<=half; z++){
                Location l = center.clone().add(x,0,z);
                int y = w.getHighestBlockYAt(l);
                l.setY(y-1);
                Block base = w.getBlockAt(l);
                if (Math.abs(x)%8==0 || Math.abs(z)%8==0){
                    base.setType(Material.DEEPSLATE_TILES); // road grid
                } else {
                    base.setType(Material.POLISHED_ANDESITE); // sidewalk
                }
                // remove plants
                Block top = w.getBlockAt(l.clone().add(0,1,0));
                if (!top.isEmpty()) top.setType(Material.AIR);
            }
        }

        Random r = new Random(center.getBlockX()*341873128712L ^ center.getBlockZ()*132897987541L);
        // Place 3 simple "buildings"
        for (int i=0;i<3;i++){
            int bx = r.nextInt(size) - half + center.getBlockX();
            int bz = r.nextInt(size) - half + center.getBlockZ();
            buildBox(w, new Location(w,bx, w.getHighestBlockYAt(bx,bz), bz), 7+r.nextInt(5), 5+r.nextInt(3), Material.STONE_BRICKS, Material.CRACKED_STONE_BRICKS, Material.GRAY_CONCRETE);
        }

        // Lamps on corners
        placeLamp(w, center.clone().add(-half, 0, -half));
        placeLamp(w, center.clone().add(half, 0, -half));
        placeLamp(w, center.clone().add(-half, 0, half));
        placeLamp(w, center.clone().add(half, 0, half));

        // Guarded chests
        for (int i=0;i<2;i++){
            int cx = center.getBlockX() + (r.nextBoolean()? r.nextInt(half-4)+2 : - (r.nextInt(half-4)+2));
            int cz = center.getBlockZ() + (r.nextBoolean()? r.nextInt(half-4)+2 : - (r.nextInt(half-4)+2));
            Location cl = new Location(w, cx, w.getHighestBlockYAt(cx,cz), cz);
            placeGuardedChest(cl);
        }
    }

    private void buildBox(World w, Location base, int wX, int h, Material wallA, Material wallB, Material accent){
        int y = w.getHighestBlockYAt(base);
        base.setY(y);
        for (int x=0; x<wX; x++){
            for (int z=0; z<wX; z++){
                for (int yy=0; yy<h; yy++){
                    Location l = base.clone().add(x, yy, z);
                    if (yy==0){
                        l.getBlock().setType(Material.POLISHED_ANDESITE);
                    } else if (x==0||z==0||x==wX-1||z==wX-1){
                        l.getBlock().setType((x+z+yy)%3==0? wallB : wallA);
                    } else if (yy==h-1){
                        l.getBlock().setType(accent);
                    } else {
                        l.getBlock().setType(Material.AIR);
                    }
                }
            }
        }
    }

    private void placeLamp(World w, Location l){
        int y = w.getHighestBlockYAt(l);
        l.setY(y);
        for (int i=0;i<3;i++){
            w.getBlockAt(l.clone().add(0,i,0)).setType(Material.POLISHED_BLACKSTONE_BRICK_WALL);
        }
        Block head = w.getBlockAt(l.clone().add(0,3,0));
        head.setType(Material.LIGHT);
        head.getState().update(true, false);
    }

    private void placeGuardedChest(Location l){
        World w = l.getWorld();
        int y = w.getHighestBlockYAt(l);
        l.setY(y);
        w.getBlockAt(l).setType(Material.CHEST);
        Block b = w.getBlockAt(l);
        if (b.getState() instanceof Chest chest){
            // Tag chest as CW_LOOT via PDC
            TileState ts = (TileState) chest.getBlock().getState();
            ts.getPersistentDataContainer().set(chestKey, PersistentDataType.INTEGER, 1);
            ts.update(true, false);
            fillLoot(chest.getBlockInventory());
            // place some barricades
            for (Vector v : new Vector[]{ new Vector(1,0,0), new Vector(-1,0,0), new Vector(0,0,1), new Vector(0,0,-1) }){
                w.getBlockAt(l.clone().add(v)).setType(Material.COBBLED_DEEPSLATE_SLAB);
            }
        }
    }

    private void fillLoot(Inventory inv){
        inv.clear();
        inv.addItem(CWItems.dirtyMoney());
        inv.addItem(CWItems.ammo());
        inv.addItem(new ItemStack(Material.IRON_INGOT, 6));
        inv.addItem(CWItems.lockpick());
    }
}
