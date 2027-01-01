package whomas.plugin.main;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class WardUtils {
    public static boolean WardProtection (SwapMe plugin, Player player) {
        if (!plugin.getConfig().getBoolean("AllowWards", true)) {return false;}
        ConfigurationSection wardSection = plugin.getConfig().getConfigurationSection("WardItems");
        if (wardSection == null) {return false;}
        for (ItemStack item : player.getInventory().getContents()) {

            if (item == null) continue;
            if (!isWard(plugin, item)) continue;
            ItemMeta meta = item.getItemMeta();
            NamespacedKey key = new NamespacedKey(plugin, "ward_charges");
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            int maxCharges = wardSection.getInt(item.getType().name());

            if (maxCharges <= 0) {continue;}

            int currentCharges = pdc.getOrDefault(key, PersistentDataType.INTEGER, maxCharges);
            int remainingCharges = currentCharges-1;

            if (remainingCharges <= 0) {
                item.setAmount(item.getAmount() - 1);
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
                player.sendMessage(Component.text("Your ward has failed you.", NamedTextColor.RED));
                return true;
            }

            if (remainingCharges > 0) {
                pdc.set(key, PersistentDataType.INTEGER, remainingCharges);
                meta.lore(List.of(Component.text("Charges: " + remainingCharges + " / " + maxCharges, getLoreColor(maxCharges)).decoration(TextDecoration.ITALIC, false)));
                item.setItemMeta(meta);
                player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0F, 1.0F);
                player.sendMessage(Component.text("You have been protected by your ward. You have " + remainingCharges + " left.", NamedTextColor.GOLD));
                return true;
            }


        }
        return false;
}

    public static boolean isWard (SwapMe plugin, ItemStack item) {
        if (!plugin.getConfig().getBoolean("AllowWards", true)) {return false;}
        if (item == null || !item.hasItemMeta()) return false;
        ConfigurationSection wardSection = plugin.getConfig().getConfigurationSection("WardItems");
        if (wardSection == null || !wardSection.contains(item.getType().name())) {return false;}
        String wardName =  plugin.getConfig().getString("WardItemName", "Swap Ward");
        ItemMeta meta = item.getItemMeta();
        Component customName = meta.customName();
        if (customName == null) return false;
        String displayName = PlainTextComponentSerializer.plainText().serialize(customName);

        return displayName.equalsIgnoreCase(wardName);
    }

    public static NamedTextColor getLoreColor(int maxCharges) {
        if (maxCharges >= 150) {return NamedTextColor.AQUA;}
        else if (maxCharges >= 50) {return NamedTextColor.YELLOW;}
        else {return NamedTextColor.GRAY;}
            
    }

}
