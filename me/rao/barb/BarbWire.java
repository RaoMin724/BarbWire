package me.rao.barb;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Location;


 public class BarbWire
         extends JavaPlugin
         implements Listener
         {
    private HashMap<UUID, Location> playerLocations = new HashMap<>();
    int flag = 0;


    public void onEnable() {

        Bukkit.getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "BarbWire is here!");

        getServer().getPluginManager().registerEvents(this, (Plugin) this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Location currentLocation = player.getLocation();
                UUID playerId = player.getUniqueId();

                if (playerLocations.containsKey(playerId)) {
                    Location previousLocation = playerLocations.get(playerId);

                    // 如果玩家仍在蜘蛛網中的相同位置
                    if (currentLocation.getBlock().getType().toString().contains("WEB") &&
                            currentLocation.distance(previousLocation) < 0.1) {
                        // 造成傷害
                        if (flag == 0) {
                            player.damage(2.0);
                        }


                    }

                }
                flag = 0;
                playerLocations.put(playerId, currentLocation);
            }
        }, 20L, 20L); // 每20 ticks（1秒

    }


    public void onDisable() {
        Bukkit.getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "BarWire Disable");
    }


    Material web = Material.WEB;
    
    private HashMap<UUID, Long> cooldown = new HashMap<>();


    public ItemStack getShears() {
        ItemStack shears = new ItemStack(Material.SHEARS);

        ItemMeta im = shears.getItemMeta();

        im.setDisplayName(org.bukkit.ChatColor.BLUE + "" + org.bukkit.ChatColor.BOLD + "破壞鉗");
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(org.bukkit.ChatColor.GRAY + "用途: 破壞鐵絲網");
        lore.add(org.bukkit.ChatColor.GRAY + "使用方法: 右鍵鐵絲網");
        im.setLore(lore);

        shears.setItemMeta(im);

        return shears;
    }
    ItemStack shears = getShears();

    public ItemStack Paper() {

        ItemStack Paper = new ItemStack(Material.PAPER);

        ItemMeta Paper_im = Paper.getItemMeta();

        Paper_im.setDisplayName(ChatColor.BLUE + "Paper");

        Paper.setItemMeta(Paper_im);

        return Paper;
    }

    public ItemStack Bone() {

        ItemStack Bone = new ItemStack(Material.BONE);

        ItemMeta Bone_im = Bone.getItemMeta();

        Bone_im.setDisplayName(ChatColor.BLUE + "Bone");

        Bone.setItemMeta(Bone_im);

        return Bone;
    }



    @EventHandler
    public void onAction(PlayerInteractEvent e) {
        Player p = e.getPlayer();


        ItemStack itemInHand = p.getItemInHand();

        // 檢查玩家手持的物品是否為剪刀
        if (e.getItem() != null && e.getItem().getType() == Material.SHEARS) {

            if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getClickedBlock().getType() == Material.WEB) {

                // 取得手持物品的當前耐久度
                short durability = itemInHand.getDurability();
                // 如果目前耐久度小於最大耐久度，則減少耐久度
                if (durability < itemInHand.getType().getMaxDurability()) {
                    itemInHand.setDurability((short) (durability + 2));
                }
                // 移除並播放聲音
                e.getClickedBlock().setType(Material.AIR);
                p.playSound(p.getLocation(), Sound.ITEM_BREAK, 1.0F, 2.0F);
            }
        }
    }

   
    @EventHandler
     public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        UUID playerId = p.getUniqueId();

        flag = 1;
        if (p.getLocation().getBlock().getType().equals(this.web)) {

            if (this.cooldown.containsKey(playerId)) {
                long lastDamageTime = this.cooldown.get(playerId);
                long currentTime = System.currentTimeMillis();
                long damageInterval = 1000; // 1 秒

                if (currentTime - lastDamageTime < damageInterval) {
                    return;
                }
                p.damage(2.0D);
            }


            this.cooldown.put(playerId, System.currentTimeMillis());

        }
        flag = 0;


        ItemMeta shear = getShears().getItemMeta();
        byte a;
        int loop;

        byte g;
        int loop6;

        ItemStack[] arrayOfItemStack;
        for (loop = (arrayOfItemStack = p.getInventory().getContents()).length, a = 0; a < loop; ) {
            ItemStack item = arrayOfItemStack[a];
            if (item != null) {
                if (item.getType().equals(Material.SHEARS)) {
                    item.setItemMeta(shear);
                    break;
                }
            }
            a++;
        }


        this.cooldown.put(p.getUniqueId(), Long.valueOf(System.currentTimeMillis()));
    }
}

