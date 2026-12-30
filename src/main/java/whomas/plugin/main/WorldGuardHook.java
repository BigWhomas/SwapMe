package whomas.plugin.main;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.entity.Player;

public class WorldGuardHook {
    private static StateFlag swapFlag;

    public static void registerFlag () {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
        try {
            StateFlag flag = new StateFlag("swapme-allow", true);
            registry.register(flag);
            swapFlag = flag;
        }
        catch (FlagConflictException e) {
            Flag<?> existing = registry.get("swapme-allow");
            if (existing instanceof StateFlag) {
                swapFlag = (StateFlag) existing;
            }
        }
    }

    public static boolean isSwapDenied(Player player) {
        if (swapFlag == null) {return false;}
        Location loc = BukkitAdapter.adapt(player.getLocation());
        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
        RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        return !query.testState(loc, localPlayer, swapFlag);
    }
}
