package whomas.plugin.main;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Random;

public class SwapMe extends JavaPlugin {
   public void onEnable() {
      saveDefaultConfig();
      final Random rand = new Random();

      // Checks whether set time-based swapping is enabled within the config
      if (getConfig().getBoolean("TimeMode", false)){
         long intervalTicks = Math.max(1, getConfig().getInt("SwapInterval", 300)) * 20L;
         new BukkitRunnable() {
            @Override
            public void run() {
               ArrayList<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
               if (players.size() < 2) return;
               Player playerA = players.get(rand.nextInt(players.size()));
               players.remove(playerA);
               Player playerB = players.get(rand.nextInt(players.size()));
               SwapListener.swapPlayers(playerA, playerB);
            }
         }.runTaskTimer(this, intervalTicks, intervalTicks);
      }
      // If time-based swapping is disabled, runs through standard odds-based swapping
      else {
         new SwapListener(this);
      }

      this.getLogger().info("~~~~~~~~~~~~~~~~~~~~~~~~~~~");
      this.getLogger().info("~~SMPSwapper By BigWhomas~~");
      this.getLogger().info("~~~~~~~~~~~~~~~~~~~~~~~~~~~");
      this.getLogger().info("> A Labour Of Love Across A Whole Day");
      this.getLogger().info("> If You Read this Message Lmao");
      this.getLogger().info("> Also If These Messages Get Printed");
      this.getLogger().info("> Then It's A Safe Sign The Plugin Works");
   }
}
