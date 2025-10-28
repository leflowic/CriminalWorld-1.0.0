package com.cw.plugin;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.util.BoundingBox;

import java.util.List;

public class Portal {
    public static BoundingBox findRectFrame(Location loc, int innerW, int innerH, List<String> allowed){
        World w = loc.getWorld();
        for (int ox=-2; ox<=2; ox++){
            for (int oz=-2; oz<=2; oz++){
                Location base = loc.clone().add(ox,0,oz);
                BoundingBox box = BoundingBox.of(base, innerW, innerH, 1);
                if (isFrame(w, box, allowed)) return box;
            }
        }
        return null;
    }
    private static boolean isFrame(World w, BoundingBox b, List<String> allowed){
        int minX=(int)Math.floor(b.getMinX()), maxX=minX+(int)Math.floor(b.getWidthX());
        int minY=(int)Math.floor(b.getMinY()), maxY=minY+(int)Math.floor(b.getHeight());
        int z=(int)Math.floor(b.getMinZ());
        for (int x=minX-1; x<=maxX; x++){
            for (int y=minY-1; y<=maxY; y++){
                boolean border = (x==minX-1 || x==maxX || y==minY-1 || y==maxY);
                Block bl = w.getBlockAt(x,y,z);
                if (border){
                    if (!allowed.contains(bl.getType().name())) return false;
                } else {
                    if (!bl.isEmpty()) return false;
                }
            }
        }
        return true;
    }
    public static void vfxFill(BoundingBox b, World w){
        int minX=(int)Math.floor(b.getMinX()), maxX=minX+(int)Math.floor(b.getWidthX());
        int minY=(int)Math.floor(b.getMinY()), maxY=minY+(int)Math.floor(b.getHeight());
        int z=(int)Math.floor(b.getMinZ());
        for (int x=minX; x<maxX; x++){
            for (int y=minY; y<maxY; y++){
                w.spawnParticle(Particle.WHITE_ASH, new Location(w,x+0.5,y+0.5,z+0.5), 6, 0.15,0.15,0.15, 0.001);
            }
        }
    }
}
