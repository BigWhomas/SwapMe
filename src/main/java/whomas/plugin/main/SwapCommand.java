package whomas.plugin.main;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SwapCommand implements CommandExecutor {
    private final SwapMe plugin;
    public SwapCommand(SwapMe plugin) {
        this.plugin = plugin;


    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) { sender.sendMessage(Component.text("Usage: /swapme reload ", NamedTextColor.RED)); return true; }
        if (args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("swapme.Reload")) {
                plugin.reloadConfig();
                plugin.applyConfigMode();
                sender.sendMessage(Component.text("Config reloaded"));
            }
            else  {
                sender.sendMessage(Component.text("You do not have permission to use this command",NamedTextColor.RED));
            }

        }
        else {
            sender.sendMessage(Component.text("Usage: /swapme reload", NamedTextColor.RED));
        }
        return true;
    }
}
