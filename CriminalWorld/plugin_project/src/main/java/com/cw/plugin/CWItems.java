package com.cw.plugin;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CWItems {
    // CMD mapping
    public static final int LOCKPICK=20001, MOLOTOV=20002, BLACK_PHONE=20003, FAKE_ID=20004, DIRTY_MONEY=20005,
            CROWBAR=20006, SILENCED_PISTOL=20007, AMMO_9MM=20008, KEVLAR_VEST=20009, SMOKE_GRENADE=20010, HACKING_DEVICE=20011, ADRENALINE_SHOT=20012;

    private static ItemStack named(Material m, String name, Integer cmd) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(name));
        if (cmd != null) meta.setCustomModelData(cmd);
        it.setItemMeta(meta);
        return it;
    }

    public static ItemStack lockpick(){ return named(Material.SHEARS, "<gray>Lockpick", LOCKPICK); }
    public static ItemStack molotov(){ return named(Material.SPLASH_POTION, "<gold>Molotov Cocktail", MOLOTOV); }
    public static ItemStack blackPhone(){ return named(Material.ENDER_PEARL, "<dark_gray>Black Phone", BLACK_PHONE); }
    public static ItemStack fakeId(){ return named(Material.PAPER, "<white>Fake ID", FAKE_ID); }
    public static ItemStack dirtyMoney(){ return named(Material.EMERALD, "<green>Dirty Money", DIRTY_MONEY); }
    public static ItemStack crowbar(){ return named(Material.IRON_SHOVEL, "<red>Crowbar", CROWBAR); }
    public static ItemStack pistol(){ return named(Material.CROSSBOW, "<dark_gray>Silenced 9mm", SILENCED_PISTOL); }
    public static ItemStack ammo(){ return named(Material.ARROW, "<yellow>9mm Ammo", AMMO_9MM); }
    public static ItemStack kevlar(){ return named(Material.LEATHER_CHESTPLATE, "<blue>Keevlar Vest", KEVLAR_VEST); }
    public static ItemStack smoke(){ return named(Material.SNOWBALL, "<gray>Smoke Grenade", SMOKE_GRENADE); }
    public static ItemStack hacking(){ return named(Material.CLOCK, "<aqua>Hacking Device", HACKING_DEVICE); }
    public static ItemStack adrenaline(){ return named(Material.POTION, "<red>Adrenaline Shot", ADRENALINE_SHOT); }

    // Props via carrot_on_a_stick
    public static ItemStack prop(String name){
        int cmd = switch(name.toLowerCase()){
            case "street_lamp" -> 23001;
            case "crate" -> 23002;
            case "graffiti_panel" -> 23003;
            case "vendor_stall" -> 23004;
            case "cctv_camera" -> 23005;
            default -> 0;
        };
        if (cmd==0) return null;
        ItemStack it = named(Material.CARROT_ON_A_STICK, "<gray>Prop: "+name, cmd);
        return it;
    }
}
