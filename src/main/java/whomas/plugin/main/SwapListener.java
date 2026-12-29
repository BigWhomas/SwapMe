package whomas.plugin.main;

import java.util.ArrayList;
import java.util.Random;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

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
      if (!event.hasChangedBlock()) return;
      Player player = event.getPlayer();
      // Generates a random number using the value set in SwapChance, or defaults to 10k
      int chance = Math.max(1, plugin.getConfig().getInt("SwapChance", 10000));

      // If the random number is equal to 0, then the plugin populates an array with all players online
      if (rand.nextInt(chance) == 0) {
         ArrayList<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
         // Checks if there's more than 2-players online, if not, the plugin doesn't bother doing anything
         if(players.size() < 2) {return;}
         // Removes the first chosen player from the reaping pool so that they don't get swapped with themselves
         players.remove(player);
         // Picks a second player to be reaped for teleport
         Player randomPlayer = players.get(rand.nextInt(players.size()));
         swapPlayers(player, randomPlayer);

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
}
