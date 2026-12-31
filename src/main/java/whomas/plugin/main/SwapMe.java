package whomas.plugin.main;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Random;



public class SwapMe extends JavaPlugin {
   private BukkitTask swapTask;
   final Random rand = new Random();
   public void onEnable() {
      saveDefaultConfig();
      new SwapListener(this);
      getCommand("swapme").setExecutor(new SwapCommand(this));
      applyConfigMode();

      this.getLogger().info("~~~~~~~~~~~~~~~~~~~~~~~~~~~");
      this.getLogger().info("~~SMPSwapper By BigWhomas~~");
      this.getLogger().info("~~~~~~~~~~~~~~~~~~~~~~~~~~~");
      this.getLogger().info("> A Labour Of Love Across A Whole Day");
      this.getLogger().info("> If You Read this Message Lmao");
      this.getLogger().info("> Also If These Messages Get Printed");
      this.getLogger().info("> Then It's A Safe Sign The Plugin Works");
   }

   @Override public void onLoad() {
      if (getServer().getPluginManager().getPlugin("WorldGuard") == null) {return;}
      WorldGuardHook.registerFlag();
   }

   public void applyConfigMode() {
      if (swapTask != null) {swapTask.cancel(); swapTask = null;}
      // Checks whether set time-based swapping is enabled within the config
      if (getConfig().getBoolean("TimeMode", false)){
         long intervalTicks = Math.max(1, getConfig().getInt("SwapInterval", 300)) * 20L;
         swapTask = new BukkitRunnable() {
            @Override
            public void run() {
               ArrayList<Player> players = SwapListener.getEligiblePlayers(SwapMe.this);
               if (players.size() < 2) return;
               Player playerA = SwapListener.pickUnprotectedPlayers(SwapMe.this, players);
               Player playerB = SwapListener.pickUnprotectedPlayers(SwapMe.this, players);
               if (playerA == null || playerB == null) return;
               SwapListener.swapPlayers(playerA, playerB);
            }
         }.runTaskTimer(this, intervalTicks, intervalTicks);
      }
   }
}
