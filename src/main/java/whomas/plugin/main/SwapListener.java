package whomas.plugin.main;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SwapListener implements Listener {
   private final SwapMe plugin;
   private final Random rand = new Random();

   public SwapListener(SwapMe plugin) {
      this.plugin = plugin;
      this.plugin.getServer().getPluginManager().registerEvents(this, plugin);

   }

   @EventHandler
   // Checks for a player moving before reaping them for the swap
   public void onStep(PlayerMoveEvent event) {
      if (plugin.getConfig().getBoolean("TimeMode", false)) {return;}
      if (!event.hasChangedBlock()) return;
      Player player = event.getPlayer();
      if (isPlayerRestricted(plugin, player)) {return;}
      // Generates a random number using the value set in SwapChance, or defaults to 10k
      int chance = Math.max(1, plugin.getConfig().getInt("SwapChance", 10000));

      // If the random number is equal to 0, then the plugin populates an array with all players online
      if (rand.nextInt(chance) == 0) {
         ArrayList<Player> players = getEligiblePlayers(plugin);
         // Checks if there's more than 2-players online, if not, the plugin doesn't bother doing anything
         if(players.size() < 2) {return;}
         // Removes the first chosen player from the reaping pool so that they don't get swapped with themselves
         players.remove(player);
         Player playerA;
         if (WardUtils.WardProtection(plugin, player)) {playerA = pickUnprotectedPlayers(plugin, players);}
         else{playerA = player;}
         Player playerB = pickUnprotectedPlayers(plugin, players);
         if (playerA == null || playerB == null) return;
         swapPlayers(playerA, playerB);

      }

   }

   // Grabs the original location of player one, then gives both players Nausea, plays the nether portal sound and swaps them
   public static void swapPlayers (Player first, Player second) {
      Location oldloc = first.getLocation();
      first.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 500, 5));
      second.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 500, 5));
      first.sendMessage(Component.text("You have been chosen.", NamedTextColor.GOLD));
      second.sendMessage(Component.text("You have been chosen.", NamedTextColor.GOLD));
      first.teleport(second.getLocation());
      second.teleport(oldloc);
      first.playSound(first.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.1F, 0.1F);
      second.playSound(second.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.1F, 0.1F);
   }

   // Makes wards craftable in anvils and stops them being mass-produced

   @EventHandler public void onAnvilClick(InventoryClickEvent event) {
      if (event.getInventory().getType() != InventoryType.ANVIL) {return;}
      if (event.getRawSlot() != 2) {return;}
      if (!(event.getWhoClicked() instanceof Player player))  {return;}
      ItemStack item = event.getCurrentItem();
      if (!WardUtils.isWard(plugin, item)) {return;}
      if (item.getAmount() > 1) {event.setCancelled(true); player.sendMessage(Component.text("Only 1 ward craftable at a time.", NamedTextColor.RED)); return;}
      ItemMeta meta = item.getItemMeta();
      Component name = meta.customName();
      if (name == null) {return;}
      NamespacedKey key = new NamespacedKey(plugin, "ward_charges");
      PersistentDataContainer pdc = meta.getPersistentDataContainer();
      if (pdc.has(key, PersistentDataType.INTEGER)) {return;}
      int maxCharges = plugin.getConfig().getConfigurationSection("WardItems").getInt(item.getType().name());
      if (maxCharges <= 0) return;
      pdc.set(key, PersistentDataType.INTEGER, maxCharges);
      meta.lore(List.of(Component.text("Charges: " + maxCharges + " / " + maxCharges, WardUtils.getLoreColor(maxCharges)).decoration(TextDecoration.ITALIC, false)));
      meta.setMaxStackSize(1);
      meta.customName(name.decoration(TextDecoration.ITALIC, false));
      item.setItemMeta(meta);
      player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0F, 1.0F);
      player.sendMessage(Component.text("A new ward has been crafted. It currently has " + maxCharges + " charges.", NamedTextColor.GOLD));

   }

   // This section contains all of the general and protection checks that get called by the sections above, as well as in the main class when using the time-based mode

   public static ArrayList<Player> getEligiblePlayers(SwapMe plugin) {
      ArrayList<Player> eligible = new ArrayList<>();
      for (Player p : Bukkit.getOnlinePlayers()) {
         if (!isPlayerRestricted(plugin, p)) {
            eligible.add(p);
         }
      }
      return eligible;
   }

   public static boolean isWorldDisabled(SwapMe plugin, Player player) {
      List<String> disabledWorlds = plugin.getConfig().getStringList("DisabledWorlds");
      for (String worldName : disabledWorlds) {
         if (worldName.equalsIgnoreCase(player.getWorld().getName())) return true;
      }
      return false;
   }

   public static boolean isInSpawnProtection(SwapMe plugin, Player player) {
      int spawnProtection = plugin.getConfig().getInt("SpawnProtectionRadius", 0);
      if (spawnProtection <= 0) {return false;}
      Location spawnLoc = player.getWorld().getSpawnLocation();
      Location playerLoc = player.getLocation();
      int distance = (int)spawnLoc.distance(playerLoc);
       return distance < spawnProtection;
   }

   public static boolean isPlayerRestricted(SwapMe plugin, Player player) {
      if(isWorldDisabled(plugin, player))  {return true;}
      if(isInSpawnProtection(plugin, player)) {return true;}
      if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
          return WorldGuardHook.isSwapDenied(player);
      }
      return false;
   }

   public static Player pickUnprotectedPlayers (SwapMe plugin, ArrayList<Player> pool) {
      while (!pool.isEmpty()) {
         Player candidate = pool.get(plugin.rand.nextInt(pool.size()));
         pool.remove(candidate);
         if (!WardUtils.WardProtection(plugin, candidate)) {return candidate;}
      }
      return null;
   }

}
