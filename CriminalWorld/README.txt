CriminalWorld – Full Pack (Paper 1.21.x)
==========================================

This bundle includes:
1) plugin_project/  -> CriminalWorld Paper plugin (source). Build with: mvn clean package
2) resourcepack/    -> CriminalWorld_ResourcePack_Final.zip (3D models + pixel-art textures upgrade)

Quick Start (Server - Paper 1.21.x)
-----------------------------------
1) Build the plugin:
   - Install Java 17+ and Maven
   - Open terminal in: plugin_project/
   - Run: mvn clean package
   - Output JAR: plugin_project/target/CriminalWorld-1.0.0.jar

2) Deploy the plugin:
   - Upload the JAR to your server's /plugins/ folder
   - Restart the server

3) Resource pack:
   - Upload resourcepack/CriminalWorld_ResourcePack_Final.zip to a web host (direct link)
   - Edit /plugins/CriminalWorld/config.yml:
       resource-pack:
         url: "https://your-host/CriminalWorld_ResourcePack_Final.zip"
         hash: ""
   - Restart the server; players will be prompted to accept the RP.

Commands (in-game)
------------------
/blackmarket      -> open the Black Market GUI
/cwgive <player> <item|prop>   -> give items/props
/cwplace <prop>   -> place a prop display

Admin permission: criminalworld.admin

CustomModelData (key items)
---------------------------
3D items:
- Molotov (splash_potion, CMD 21001)
- Crowbar (iron_shovel, CMD 21002)
- CCTV camera (carrot_on_a_stick, CMD 21003)
- Street lamp (carrot_on_a_stick, CMD 21004)
- Vendor stall (carrot_on_a_stick, CMD 21005)

2D items:
- Lockpick (shears, 20001)
- Black Phone (ender_pearl, 20003)
- Fake ID (paper, 20004)
- Dirty Money (emerald, 20005)
- 9mm Ammo (arrow, 20008)
- Kevlar Vest (leather_chestplate, 20009)
- Smoke Grenade (snowball, 20010)
- Hacking Device (clock, 20011)
- Adrenaline Shot (potion, 20012)

Enjoy!
